package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.entity.po.PmOutlineFile;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.vo.OutlineFileVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmOutlineDocMapper;
import com.nhyz.xsg.mapper.PmOutlineFileMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.service.entity.PmOutlineFileService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 纲要附件实现: 附件关联管理, 删除仅解除关联不删物理文件 */
@Service
@RequiredArgsConstructor
public class PmOutlineFileServiceImpl extends ServiceImpl<PmOutlineFileMapper, PmOutlineFile>
        implements PmOutlineFileService {

    private final PmOutlineDocMapper outlineDocMapper;
    private final SysFileMapper sysFileMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;
    private final com.nhyz.xsg.service.entity.PmOutlineEventService eventService;

    @Override
    public List<OutlineFileVO> listByOutline(Long outlineId) {
        PmOutlineDoc doc = outlineDocMapper.selectById(outlineId);
        if (doc == null) {
            throw new BizException("纲要文档不存在");
        }
        accessService.requireMember(doc.getProjectId());
        List<PmOutlineFile> files = baseMapper.selectByOutlineId(outlineId);
        if (files.isEmpty()) {
            return List.of();
        }
        List<Long> fileIds = files.stream().map(PmOutlineFile::getFileId).distinct().toList();
        Map<Long, SysFile> fileMap =
                sysFileMapper.selectBatchIds(fileIds).stream()
                        .collect(Collectors.toMap(SysFile::getId, Function.identity()));
        return files.stream()
                .map(
                        f -> {
                            OutlineFileVO vo = new OutlineFileVO();
                            vo.setId(f.getId());
                            vo.setOutlineId(f.getOutlineId());
                            vo.setFileId(f.getFileId());
                            vo.setFileKind(f.getFileKind());
                            SysFile sysFile = fileMap.get(f.getFileId());
                            if (sysFile != null) {
                                vo.setFileName(sysFile.getOriginalName());
                                vo.setFileUrl(sysFile.getFileUrl());
                            }
                            vo.setCreateTime(f.getCreateTime());
                            return vo;
                        })
                .toList();
    }

    @Override
    public void addFile(Long outlineId, Long fileId, String fileKind) {
        PmOutlineDoc doc = outlineDocMapper.selectById(outlineId);
        if (doc == null) {
            throw new BizException("纲要文档不存在");
        }
        accessService.requirePermission(doc.getProjectId(), "OUTLINE");
        if (!List.of("PLAN", "EFFECT", "DESC", "CONSTRUCTION").contains(fileKind)) {
            throw new BizException("附件类型仅支持 PLAN/EFFECT/DESC/CONSTRUCTION");
        }
        if (sysFileMapper.selectById(fileId) == null) {
            throw new BizException("文件不存在");
        }
        PmOutlineFile file = new PmOutlineFile();
        file.setOutlineId(outlineId);
        file.setFileId(fileId);
        file.setFileKind(fileKind);
        save(file);
        eventService.record(doc, "FILE_ADD", "上传方案附件", "类型：" + fileKind + "，文件ID：" + fileId);
    }

    @Override
    public void deleteFile(Long id) {
        PmOutlineFile file = getById(id);
        if (file == null) {
            throw new BizException("附件记录不存在");
        }
        PmOutlineDoc doc = outlineDocMapper.selectById(file.getOutlineId());
        if (doc == null) {
            throw new BizException("纲要文档不存在");
        }
        accessService.requirePermission(doc.getProjectId(), "OUTLINE");
        eventService.record(
                doc, "FILE_DELETE", "删除方案附件关联", "附件关联ID：" + id + "，文件ID：" + file.getFileId());
        removeById(id);
    }
}
