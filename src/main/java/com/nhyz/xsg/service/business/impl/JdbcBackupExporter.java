package com.nhyz.xsg.service.business.impl;

import com.nhyz.xsg.exception.BizException;

import lombok.extern.slf4j.Slf4j;

import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

/**
 * 通过现有 JDBC 连接生成 PostgreSQL 恢复脚本。 表结构来自项目维护的 schema.sql，表数据使用驱动 COPY 协议导出，避免手工拼接 INSERT 造成的类型与转义问题。
 */
@Slf4j
@Component
public class JdbcBackupExporter {

    private static final String CSV_OPTIONS = "FORMAT csv, NULL '\\N'";

    private final DataSource dataSource;
    private final Resource schemaResource;

    public JdbcBackupExporter(
            DataSource dataSource, @Value("classpath:sql/schema.sql") Resource schemaResource) {
        this.dataSource = dataSource;
        this.schemaResource = schemaResource;
    }

    /**
     * 在只读、可重复读事务中导出一致快照。恢复时应导入空的 PostgreSQL 数据库。
     *
     * @param sqlFile 目标 SQL 文件
     * @throws Exception 数据库读取、COPY 导出或文件写入失败
     */
    public void export(Path sqlFile) throws Exception {
        try (Connection connection = dataSource.getConnection();
                BufferedWriter writer = Files.newBufferedWriter(sqlFile, StandardCharsets.UTF_8)) {
            connection.setAutoCommit(false);
            connection.setReadOnly(true);
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);

            String schema = currentSchema(connection);
            writeHeader(writer, schema);
            writeSchema(writer);
            List<String> tables = listTables(connection);
            long totalRows = 0;
            for (String table : tables) {
                totalRows += writeTable(connection, writer, schema, table);
            }
            writeSequences(connection, writer, schema);
            writer.write("-- XSG JDBC backup finished.\n");
            writer.flush();
            log.info(
                    "JDBC 数据库导出完成: schema={} tables={} rows={} file={}",
                    schema,
                    tables.size(),
                    totalRows,
                    sqlFile);
        }
    }

    private String currentSchema(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery("SELECT current_schema()")) {
            if (!rs.next() || rs.getString(1) == null) {
                throw new BizException("JDBC 备份无法确定当前数据库 schema");
            }
            return rs.getString(1);
        }
    }

    private void writeHeader(Writer writer, String schema) throws Exception {
        writer.write("-- XSG JDBC fallback backup (PostgreSQL)\n");
        writer.write(
                "-- Restore into an EMPTY database, for example: psql -d xsg_restore -f xsg.sql\n");
        writer.write("-- The schema comes from schema.sql; table data uses PostgreSQL COPY CSV.\n");
        writer.write("SET client_encoding = 'UTF8';\n");
        writer.write("SET standard_conforming_strings = on;\n");
        writer.write("SET search_path = " + quoteIdentifier(schema) + ";\n\n");
    }

    private void writeSchema(Writer writer) throws Exception {
        writer.write("-- ------------------------------------------------------------\n");
        writer.write("-- Schema: tables, constraints, indexes and comments\n");
        writer.write("-- ------------------------------------------------------------\n");
        try (InputStream input = schemaResource.getInputStream()) {
            writer.write(StreamUtils.copyToString(input, StandardCharsets.UTF_8));
        }
        writer.write("\n\n");
    }

    private List<String> listTables(Connection connection) throws Exception {
        List<String> tables = new ArrayList<>();
        try (Statement statement = connection.createStatement();
                ResultSet rs =
                        statement.executeQuery(
                                "SELECT tablename FROM pg_catalog.pg_tables "
                                        + "WHERE schemaname = current_schema() ORDER BY tablename")) {
            while (rs.next()) {
                tables.add(rs.getString(1));
            }
        }
        return tables;
    }

    private long writeTable(Connection connection, Writer writer, String schema, String table)
            throws Exception {
        List<String> columns = tableColumns(connection, schema, table);
        if (columns.isEmpty()) {
            throw new BizException("JDBC 备份无法读取表字段: " + schema + "." + table);
        }
        String qualifiedTable = qualifiedTable(schema, table);
        String columnList =
                columns.stream()
                        .map(this::quoteIdentifier)
                        .reduce((a, b) -> a + ", " + b)
                        .orElseThrow();
        String copyDataSql =
                "COPY "
                        + qualifiedTable
                        + " ("
                        + columnList
                        + ") TO STDOUT WITH ("
                        + CSV_OPTIONS
                        + ")";
        writer.write("-- Table: " + qualifiedTable + "\n");
        writer.write(
                "COPY "
                        + qualifiedTable
                        + " ("
                        + columnList
                        + ") FROM STDIN WITH ("
                        + CSV_OPTIONS
                        + ");\n");

        CopyManager copyManager = connection.unwrap(PGConnection.class).getCopyAPI();
        long rows = copyManager.copyOut(copyDataSql, writer);
        // COPY 文本协议的每条记录均以换行结束；空表时上一条 COPY 语句已经换行。
        writer.write("\\.\n\n");
        log.debug("JDBC 导出表: {} rows={}", qualifiedTable, rows);
        return rows;
    }

    private List<String> tableColumns(Connection connection, String schema, String table)
            throws Exception {
        DatabaseMetaData metaData = connection.getMetaData();
        List<String> columns = new ArrayList<>();
        try (ResultSet rs = metaData.getColumns(null, schema, table, null)) {
            while (rs.next()) {
                // JDBC 元数据参数具有模式匹配语义，表名含下划线时仍需精确过滤。
                if (table.equals(rs.getString("TABLE_NAME"))) {
                    columns.add(rs.getString("COLUMN_NAME"));
                }
            }
        }
        return columns;
    }

    /** 身份列按当前最大 ID 的下一个值恢复，避免恢复后新增数据发生主键冲突。 */
    private void writeSequences(Connection connection, Writer writer, String schema)
            throws Exception {
        String sql =
                """
                SELECT table_name,
                       column_name,
                       pg_get_serial_sequence(
                           quote_ident(current_schema()) || '.' || quote_ident(table_name),
                           column_name)
                  FROM information_schema.columns
                 WHERE table_schema = current_schema()
                   AND (is_identity = 'YES' OR column_default LIKE 'nextval%')
                 ORDER BY table_name, ordinal_position
                """;
        writer.write("-- Reset identity / serial sequences.\n");
        try (Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                String table = rs.getString(1);
                String column = rs.getString(2);
                String sequence = rs.getString(3);
                if (sequence == null) {
                    continue;
                }
                writer.write(
                        "SELECT setval("
                                + quoteLiteral(sequence)
                                + ", COALESCE((SELECT MAX("
                                + quoteIdentifier(column)
                                + ") FROM "
                                + qualifiedTable(schema, table)
                                + "), 0) + 1, false);\n");
            }
        }
        writer.write("\n");
    }

    private String qualifiedTable(String schema, String table) {
        return quoteIdentifier(schema) + "." + quoteIdentifier(table);
    }

    private String quoteIdentifier(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private String quoteLiteral(String value) {
        return "'" + value.replace("'", "''") + "'";
    }
}
