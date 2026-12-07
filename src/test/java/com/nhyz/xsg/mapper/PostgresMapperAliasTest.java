package com.nhyz.xsg.mapper;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** PostgreSQL 下 Map 查询别名的兼容性检查。 */
class PostgresMapperAliasTest {

    private static final Pattern UNQUOTED_CAMEL_ALIAS =
            Pattern.compile("(?i:\\bAS\\s+)(?!\")([a-z][a-z0-9]*[A-Z][A-Za-z0-9]*)");

    @Test
    void camelCaseAliasesMustBeQuoted() throws IOException {
        Path mapperDirectory = Path.of("src/main/resources/mybatis/mapper");
        List<String> violations = new ArrayList<>();
        try (Stream<Path> paths = Files.list(mapperDirectory)) {
            for (Path path : paths.filter(path -> path.toString().endsWith(".xml")).toList()) {
                Matcher matcher = UNQUOTED_CAMEL_ALIAS.matcher(Files.readString(path));
                while (matcher.find()) {
                    violations.add(path.getFileName() + " -> " + matcher.group(1));
                }
            }
        }
        assertTrue(violations.isEmpty(), () -> "PostgreSQL 会将未加双引号的驼峰别名转为小写: " + violations);
    }
}
