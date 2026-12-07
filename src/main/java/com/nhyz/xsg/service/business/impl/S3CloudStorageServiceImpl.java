package com.nhyz.xsg.service.business.impl;

import com.nhyz.xsg.service.business.CloudStorageService;

import jakarta.annotation.PreDestroy;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

/** AWS SDK v2 实现的 S3 兼容云镜像，启用 path-style 以兼容常见私有对象存储。 */
@Slf4j
@Service
public class S3CloudStorageServiceImpl implements CloudStorageService {

    @Value("${xsg.cloud.endpoint:}")
    private String endpoint;

    @Value("${xsg.cloud.bucket:}")
    private String bucket;

    @Value("${xsg.cloud.region:}")
    private String region;

    @Value("${xsg.cloud.access-key:}")
    private String accessKey;

    @Value("${xsg.cloud.secret-key:}")
    private String secretKey;

    private volatile S3Client client;

    @Override
    public CloudUploadResult put(Path file, String key) {
        if (!configured()) {
            return CloudUploadResult.local("未完整配置 xsg.cloud.*，仅保留本地文件");
        }
        String normalizedKey = null;
        try {
            normalizedKey = normalizeKey(key);
            if (file == null || !Files.isRegularFile(file)) {
                return CloudUploadResult.fail(normalizedKey, "云镜像失败：本地文件不存在");
            }
            PutObjectRequest request =
                    PutObjectRequest.builder().bucket(bucket).key(normalizedKey).build();
            client().putObject(request, RequestBody.fromFile(file));
            return CloudUploadResult.success(normalizedKey);
        } catch (Exception e) {
            String reason =
                    summarize(
                            e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            log.error("S3 云镜像上传失败: key={}, reason={}", normalizedKey, reason);
            return CloudUploadResult.fail(normalizedKey, "云镜像失败：" + reason);
        }
    }

    private boolean configured() {
        return StringUtils.hasText(endpoint)
                && StringUtils.hasText(bucket)
                && StringUtils.hasText(region)
                && StringUtils.hasText(accessKey)
                && StringUtils.hasText(secretKey);
    }

    private S3Client client() {
        S3Client current = client;
        if (current == null) {
            synchronized (this) {
                current = client;
                if (current == null) {
                    S3ClientBuilder builder =
                            S3Client.builder()
                                    .endpointOverride(URI.create(endpoint.trim()))
                                    .region(Region.of(region.trim()))
                                    .credentialsProvider(
                                            StaticCredentialsProvider.create(
                                                    AwsBasicCredentials.create(
                                                            accessKey.trim(), secretKey.trim())))
                                    .httpClientBuilder(UrlConnectionHttpClient.builder())
                                    .forcePathStyle(true);
                    current = builder.build();
                    client = current;
                }
            }
        }
        return current;
    }

    private String normalizeKey(String key) {
        if (!StringUtils.hasText(key)) {
            throw new IllegalArgumentException("云对象键不能为空");
        }
        String normalized = key.trim().replace('\\', '/');
        if (normalized.startsWith("/") || normalized.endsWith("/")) {
            throw new IllegalArgumentException("云对象键不能以 / 开头或结尾");
        }
        for (String segment : normalized.split("/")) {
            if (!StringUtils.hasText(segment) || ".".equals(segment) || "..".equals(segment)) {
                throw new IllegalArgumentException("云对象键包含非法路径段");
            }
        }
        return normalized;
    }

    private String summarize(String message) {
        String oneLine = message.replaceAll("\\s+", " ").trim();
        return oneLine.length() <= 300 ? oneLine : oneLine.substring(0, 300);
    }

    @PreDestroy
    void closeClient() {
        S3Client current = client;
        if (current != null) {
            current.close();
        }
    }
}
