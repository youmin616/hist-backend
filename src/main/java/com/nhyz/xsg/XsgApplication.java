package com.nhyz.xsg;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * 宁化一中数字化校史馆平台后端启动类。
 * @MapperScan 扫描 com.nhyz.xsg.mapper 包下的 MyBatis-Plus Mapper 接口。
 */
@SpringBootApplication
@MapperScan("com.nhyz.xsg.mapper")
public class XsgApplication {

    public static void main(String[] args) {
        // 统一应用时区, 避免 JVM 默认时区与数据库不一致导致定时发布/时间过滤异常
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        SpringApplication.run(XsgApplication.class, args);
    }
}
