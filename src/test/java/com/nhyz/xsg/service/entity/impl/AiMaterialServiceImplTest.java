package com.nhyz.xsg.service.entity.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.vo.AiMaterialVO;
import com.nhyz.xsg.mapper.AiMaterialMapper;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecContentVersionMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.service.business.FileStandardizationService;
import com.nhyz.xsg.service.business.SensitiveContentService;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

/** AI 素材列表查询测试。 */
class AiMaterialServiceImplTest {

    @Test
    void pageQueryAllowsUnassignedMaterial() {
        AiMaterialMapper materialMapper = mock(AiMaterialMapper.class);
        AiMaterialServiceImpl service =
                new AiMaterialServiceImpl(
                        mock(LibMaterialMapper.class),
                        mock(SecContentMapper.class),
                        mock(SecContentVersionMapper.class),
                        mock(SysUserMapper.class),
                        mock(SysFileMapper.class),
                        mock(FileStandardizationService.class),
                        mock(SensitiveContentService.class));
        ReflectionTestUtils.setField(service, "baseMapper", materialMapper);

        AiMaterial material = new AiMaterial();
        material.setId(1L);
        material.setSectionCode("HISTORY");
        material.setTitle("未分派素材");
        material.setAssigneeId(null);
        Page<AiMaterial> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(material));
        when(materialMapper.selectPageQuery(any(Page.class), isNull(), isNull(), isNull()))
                .thenReturn(page);

        SecSection section = new SecSection();
        section.setCode("HISTORY");
        section.setName("历史沿革");
        when(materialMapper.selectSectionsByCodes(anyList())).thenReturn(List.of(section));

        Page<AiMaterialVO> result = service.pageQuery(1, 10, null, null, null);

        assertEquals(1, result.getRecords().size());
        assertEquals("历史沿革", result.getRecords().get(0).getSectionName());
        assertNull(result.getRecords().get(0).getAssigneeNickname());
    }
}
