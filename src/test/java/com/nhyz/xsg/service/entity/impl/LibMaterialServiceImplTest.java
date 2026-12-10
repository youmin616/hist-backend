package com.nhyz.xsg.service.entity.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.vo.LibMaterialVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.service.business.FileStandardizationService;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** 资料完整详情查询测试。 */
class LibMaterialServiceImplTest {

    @Test
    void detailReturnsCompleteMaterialWithoutAttachment() {
        LibMaterialMapper materialMapper = mock(LibMaterialMapper.class);
        SysFileMapper fileMapper = mock(SysFileMapper.class);
        LibMaterialServiceImpl service = service(materialMapper, fileMapper);
        LibMaterial material = new LibMaterial();
        material.setId(1L);
        material.setCategory("案例");
        material.setTitle("数字校史馆方案");
        material.setDescription("完整方案说明");
        material.setLayoutStyle("杂志分栏");
        material.setStructureDesc("首页-板块-详情");
        material.setHighlights("时间轴与人物关联");
        material.setSource("示例学校");
        material.setStatus("ENABLED");
        when(materialMapper.selectById(1L)).thenReturn(material);

        LibMaterialVO result = service.detail(1L);

        assertEquals(1L, result.getId());
        assertEquals("完整方案说明", result.getDescription());
        assertEquals("杂志分栏", result.getLayoutStyle());
        assertEquals("首页-板块-详情", result.getStructureDesc());
        assertEquals("时间轴与人物关联", result.getHighlights());
        assertEquals("示例学校", result.getSource());
        assertEquals("ENABLED", result.getStatus());
        assertNull(result.getFileUrl());
        assertNull(result.getCloudStatus());
        verifyNoInteractions(fileMapper);
    }

    @Test
    void detailReturnsExternalMediaUrlAndCloudStatus() {
        LibMaterialMapper materialMapper = mock(LibMaterialMapper.class);
        SysFileMapper fileMapper = mock(SysFileMapper.class);
        LibMaterialServiceImpl service = service(materialMapper, fileMapper);
        LibMaterial material = new LibMaterial();
        material.setId(2L);
        material.setCategory("案例");
        material.setTitle("VR 校史馆");
        material.setFileId(20L);
        SysFile file = new SysFile();
        file.setId(20L);
        file.setFileUrl("https://example.edu/vr/index.html");
        file.setCloudStatus("LOCAL");
        when(materialMapper.selectById(2L)).thenReturn(material);
        when(fileMapper.selectById(20L)).thenReturn(file);

        LibMaterialVO result = service.detail(2L);

        assertEquals(20L, result.getFileId());
        assertEquals("https://example.edu/vr/index.html", result.getFileUrl());
        assertEquals("LOCAL", result.getCloudStatus());
    }

    @Test
    void detailRejectsMissingMaterial() {
        LibMaterialMapper materialMapper = mock(LibMaterialMapper.class);
        SysFileMapper fileMapper = mock(SysFileMapper.class);
        LibMaterialServiceImpl service = service(materialMapper, fileMapper);
        when(materialMapper.selectById(99L)).thenReturn(null);

        assertThrows(BizException.class, () -> service.detail(99L));
        verifyNoInteractions(fileMapper);
    }

    private LibMaterialServiceImpl service(
            LibMaterialMapper materialMapper, SysFileMapper fileMapper) {
        LibMaterialServiceImpl service =
                new LibMaterialServiceImpl(fileMapper, mock(FileStandardizationService.class));
        ReflectionTestUtils.setField(service, "baseMapper", materialMapper);
        return service;
    }
}
