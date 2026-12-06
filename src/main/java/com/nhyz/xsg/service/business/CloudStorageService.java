package com.nhyz.xsg.service.business;

import java.nio.file.Path;

/** S3 兼容对象存储镜像；未配置时返回 LOCAL，不让云故障影响本地文件。 */
public interface CloudStorageService {

    /**
     * 上传一个本地文件，可供备份或资料镜像复用。
     *
     * @param file 本地实体文件
     * @param key  云端对象键（使用 / 分隔，不允许 .. 路径段）
     * @return 上传状态、对象键与可读消息
     */
    CloudUploadResult put(Path file, String key);

    record CloudUploadResult(String status, String key, String message) {
        public static CloudUploadResult local(String message) {
            return new CloudUploadResult("LOCAL", null, message);
        }

        public static CloudUploadResult success(String key) {
            return new CloudUploadResult("SUCCESS", key, "云镜像上传成功");
        }

        public static CloudUploadResult fail(String key, String message) {
            return new CloudUploadResult("FAIL", key, message);
        }
    }
}
