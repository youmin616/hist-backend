package com.nhyz.xsg.service.business;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.mapper.SysFileMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

/** 文件摘要与图片标准化测试。 */
class FileStandardizationServiceTest {

    @TempDir Path tempDir;

    @Test
    void sha256MatchesFileContent() throws Exception {
        Path file = tempDir.resolve("material.txt");
        Files.writeString(file, "宁化一中");
        String first = FileStandardizationService.sha256(file);
        assertEquals(64, first.length());
        assertEquals(first, FileStandardizationService.sha256(file));
        Files.writeString(file, "内容已修改");
        assertNotEquals(first, FileStandardizationService.sha256(file));
    }

    @Test
    void convertsLargePngToStandardJpeg() throws Exception {
        Path source = tempDir.resolve("source.png");
        BufferedImage input = new BufferedImage(2500, 1000, BufferedImage.TYPE_INT_RGB);
        ImageIO.write(input, "png", source.toFile());
        SysFile file = new SysFile();
        file.setId(1L);
        file.setFileName("source.png");
        file.setFilePath(source.toString());
        SysFileMapper mapper = mock(SysFileMapper.class);
        when(mapper.selectById(1L)).thenReturn(file);
        CloudStorageService cloud = mock(CloudStorageService.class);
        when(cloud.put(any(), anyString()))
                .thenReturn(CloudStorageService.CloudUploadResult.local("测试"));
        FileStandardizationService service = new FileStandardizationService(mapper, cloud);
        ReflectionTestUtils.setField(service, "uploadDir", tempDir.toString());

        SysFile result = service.standardize(1L, "图片", "1985", 9L);
        assertEquals("IMAGE_1985_9.jpg", result.getFileName());
        assertEquals("image/jpeg", result.getContentType());
        assertEquals("LOCAL", result.getCloudStatus());
        BufferedImage output = ImageIO.read(Path.of(result.getFilePath()).toFile());
        assertEquals(1920, output.getWidth());
        assertEquals(768, output.getHeight());
        assertEquals(Files.size(Path.of(result.getFilePath())), result.getFileSize());
        assertEquals(64, result.getFileHash().length());
        verify(mapper, atLeastOnce()).updateById(file);
    }

    @Test
    void externalMediaKeepsOriginalUrlWithoutLocalStandardization() {
        SysFile file = new SysFile();
        file.setId(2L);
        file.setFileName("index.html");
        file.setFileUrl("https://example.edu/vr/index.html");
        SysFileMapper mapper = mock(SysFileMapper.class);
        when(mapper.selectById(2L)).thenReturn(file);
        FileStandardizationService service =
                new FileStandardizationService(mapper, mock(CloudStorageService.class));

        SysFile result = service.standardize(2L, "案例", null, 10L);

        assertSame(file, result);
        assertEquals("https://example.edu/vr/index.html", result.getFileUrl());
        verify(mapper, never()).updateById(any(SysFile.class));
    }
}
