package com.nhyz.xsg.service.business;

/**
 * OCR 识别服务接口: 识别老照片/纸质扫描件中的文字
 */
public interface OcrService {

    /**
     * 对图片文件执行 OCR 文字识别
     *
     * @param imagePath 图片绝对路径
     * @return 识别出的文本
     * @throws com.nhyz.xsg.exception.BizException 图片不存在或识别失败时抛出
     */
    String extractText(String imagePath);
}
