package com.nhyz.xsg.service.business.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;

import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicReference;

import javax.sql.DataSource;

/** JDBC COPY 导出脚本的结构、数据和事务行为测试。 */
class JdbcBackupExporterTest {

    @TempDir Path tempDir;

    @Test
    void exportsSchemaCopyDataAndIdentitySequence() throws Exception {
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        DatabaseMetaData metaData = mock(DatabaseMetaData.class);
        PGConnection pgConnection = mock(PGConnection.class);
        CopyManager copyManager = mock(CopyManager.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.getMetaData()).thenReturn(metaData);
        when(connection.unwrap(PGConnection.class)).thenReturn(pgConnection);
        when(pgConnection.getCopyAPI()).thenReturn(copyManager);

        Statement schemaStatement = mock(Statement.class);
        Statement tablesStatement = mock(Statement.class);
        Statement sequenceStatement = mock(Statement.class);
        when(connection.createStatement())
                .thenReturn(schemaStatement, tablesStatement, sequenceStatement);
        ResultSet currentSchema = singleValueResult("public");
        ResultSet tables = singleValueResult("demo");
        ResultSet sequences = sequenceResult();
        when(schemaStatement.executeQuery("SELECT current_schema()")).thenReturn(currentSchema);
        when(tablesStatement.executeQuery(
                        "SELECT tablename FROM pg_catalog.pg_tables "
                                + "WHERE schemaname = current_schema() ORDER BY tablename"))
                .thenReturn(tables);
        when(sequenceStatement.executeQuery(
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
                        """))
                .thenReturn(sequences);

        ResultSet columns = mock(ResultSet.class);
        when(columns.next()).thenReturn(true, true, false);
        when(columns.getString("TABLE_NAME")).thenReturn("demo");
        when(columns.getString("COLUMN_NAME")).thenReturn("id", "title");
        when(metaData.getColumns(null, "public", "demo", null)).thenReturn(columns);

        AtomicReference<String> copySql = new AtomicReference<>();
        when(copyManager.copyOut(anyString(), any(Writer.class)))
                .thenAnswer(
                        invocation -> {
                            copySql.set(invocation.getArgument(0));
                            Writer writer = invocation.getArgument(1);
                            writer.write("1,hello\n2,\\N\n");
                            return 2L;
                        });

        Resource schema =
                new ByteArrayResource(
                        "CREATE TABLE IF NOT EXISTS demo (id BIGINT PRIMARY KEY, title TEXT);\n"
                                .getBytes(StandardCharsets.UTF_8));
        JdbcBackupExporter exporter = new JdbcBackupExporter(dataSource, schema);
        Path target = tempDir.resolve("backup.sql");

        exporter.export(target);

        String sql = Files.readString(target);
        assertTrue(sql.contains("SET search_path = \"public\";"));
        assertTrue(sql.contains("CREATE TABLE IF NOT EXISTS demo"));
        assertTrue(
                sql.contains(
                        "COPY \"public\".\"demo\" (\"id\", \"title\") FROM STDIN WITH (FORMAT csv, NULL '\\N');"));
        assertTrue(sql.contains("1,hello\n2,\\N\n\\.\n"));
        assertTrue(
                sql.contains(
                        "SELECT setval('public.demo_id_seq', COALESCE((SELECT MAX(\"id\") FROM \"public\".\"demo\"), 0) + 1, false);"));
        assertEquals(
                "COPY \"public\".\"demo\" (\"id\", \"title\") TO STDOUT WITH (FORMAT csv, NULL '\\N')",
                copySql.get());
        verify(connection).setAutoCommit(false);
        verify(connection).setReadOnly(true);
        verify(connection).setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
        verify(connection).close();
    }

    private ResultSet singleValueResult(String value) throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.next()).thenReturn(true, false);
        when(rs.getString(1)).thenReturn(value);
        return rs;
    }

    private ResultSet sequenceResult() throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.next()).thenReturn(true, false);
        when(rs.getString(1)).thenReturn("demo");
        when(rs.getString(2)).thenReturn("id");
        when(rs.getString(3)).thenReturn("public.demo_id_seq");
        return rs;
    }
}
