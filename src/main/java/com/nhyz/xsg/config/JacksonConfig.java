package com.nhyz.xsg.config;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;

import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;

/**
 * Jackson 全局配置: LocalDateTime 反序列化同时兼容 ISO(yyyy-MM-ddTHH:mm:ss) 与前端常用的空格分隔格式(yyyy-MM-dd HH:mm:ss)
 */
@Configuration
public class JacksonConfig {

    /**
     * 自定义 ObjectMapper 构建: 注册 JavaTimeModule, 让 LocalDateTime 反序列化同时接受 ISO 格式(yyyy-MM-ddTHH:mm:ss)
     * 与空格分隔格式(yyyy-MM-dd HH:mm:ss), 兼容前端两种传参习惯
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        DateTimeFormatter formatter =
                new DateTimeFormatterBuilder()
                        .appendPattern("yyyy-MM-dd['T'][' ']HH:mm:ss")
                        .toFormatter();
        JavaTimeModule module = new JavaTimeModule();
        module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(formatter));
        return builder -> builder.modules(module);
    }
}
