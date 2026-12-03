package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmOutlineFile;
import com.nhyz.xsg.entity.vo.OutlineFileVO;

import java.util.List;

/**
 * 纲要附件服务接口(方案文件/效果图/说明文档)
 */
public interface PmOutlineFileService extends IService<PmOutlineFile> {

    /**
     * 按纲要查询附件(联 sys_file 取文件名与URL)
     */
    List<OutlineFileVO> listByOutline(Long outlineId);

    /**
     * 新增附件关联
     *
     * @throws BizException 纲要或文件不存在时抛出
     */
    void addFile(Long outlineId, Long fileId, String fileKind);

    /**
     * 删除附件关联(不删物理文件)
     */
    void deleteFile(Long id);
}
