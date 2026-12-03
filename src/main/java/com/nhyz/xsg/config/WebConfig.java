package com.nhyz.xsg.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * Web MVC 配置: CORS 与静态资源映射
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** 上传文件根目录, 对应配置项 xsg.upload-dir */
    @Value("${xsg.upload-dir}")
    private String uploadDir;

    /**
     * 跨域配置: 开发环境前后端分离调试, 暂时放开全部来源/方法/请求头,
     * 允许携带凭证, 预检缓存 1 小时; 生产环境应收紧 allowedOriginPatterns
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 开发环境全开
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 静态资源映射: 将 /files/** 映射到本地上传目录,
     * 使上传的图片/附件可直接通过 URL 访问(配合 SecurityConfig 的 /files/** 放行)
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = "file:" + new File(uploadDir).getAbsolutePath() + File.separator;
        registry.addResourceHandler("/files/**")
                .addResourceLocations(location);
    }
}
