package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.PmBudgetFile;
import com.nhyz.xsg.entity.po.PmBudgetItem;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.entity.vo.BudgetFileVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmBudgetFileMapper;
import com.nhyz.xsg.mapper.PmBudgetItemMapper;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.service.entity.PmBudgetFileService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 项目预算归档文件实现: 维护项目/预算项与 sys_file 的归档关联, 查询时回填文件名/URL/上传时间; 删除仅解除关联, 不动物理文件。 */
@Service
@RequiredArgsConstructor
public class PmBudgetFileServiceImpl extends ServiceImpl<PmBudgetFileMapper, PmBudgetFile>
        implements PmBudgetFileService {

    private final SysFileMapper sysFileMapper;
    private final PmBudgetItemMapper budgetItemMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    @Override
    public List<BudgetFileVO> listByProject(Long projectId, Long itemId) {
        accessService.requireMember(projectId);
        if (itemId != null) {
            PmBudgetItem item = budgetItemMapper.selectById(itemId);
            if (item == null || !projectId.equals(item.getProjectId())) {
                throw new BizException("预算科目不存在或不属于当前项目");
            }
        }
        List<PmBudgetFile> records = baseMapper.selectByProjectAndItem(projectId, itemId);
        if (records.isEmpty()) {
            return List.of();
        }
        List<Long> fileIds = records.stream().map(PmBudgetFile::getFileId).distinct().toList();
        // 批量查文件记录再按 id 建索引, 避免 N+1
        Map<Long, SysFile> fileMap =
                sysFileMapper.selectBatchIds(fileIds).stream()
                        .collect(Collectors.toMap(SysFile::getId, Function.identity()));
        return records.stream()
                .map(
                        record -> {
                            BudgetFileVO vo = new BudgetFileVO();
                            vo.setId(record.getId());
                            vo.setProjectId(record.getProjectId());
                            vo.setItemId(record.getItemId());
                            vo.setFileId(record.getFileId());
                            vo.setFileKind(record.getFileKind());
                            SysFile sysFile = fileMap.get(record.getFileId());
                            if (sysFile != null) {
                                vo.setFileName(sysFile.getOriginalName());
                                vo.setFileUrl(sysFile.getFileUrl());
                                vo.setCreateTime(sysFile.getCreateTime());
                            }
                            return vo;
                        })
                .toList();
    }

    @Override
    public void createBudgetFile(PmBudgetFile budgetFile) {
        if (budgetFile.getProjectId() == null || budgetFile.getFileId() == null) {
            throw new BizException("项目ID和文件ID不能为空");
        }
        accessService.requirePermission(budgetFile.getProjectId(), "BUDGET");
        if (budgetFile.getItemId() != null) {
            PmBudgetItem item = budgetItemMapper.selectById(budgetFile.getItemId());
            if (item == null || !budgetFile.getProjectId().equals(item.getProjectId())) {
                throw new BizException("预算科目不存在或不属于当前项目");
            }
        }
        SysFile sysFile = sysFileMapper.selectById(budgetFile.getFileId());
        if (sysFile == null) {
            throw new BizException("文件不存在");
        }
        budgetFile.setId(null);
        save(budgetFile);
    }

    @Override
    public void deleteBudgetFile(Long id) {
        PmBudgetFile record = getById(id);
        if (record == null) {
            throw new BizException("归档记录不存在");
        }
        accessService.requirePermission(record.getProjectId(), "BUDGET");
        removeById(id);
    }
}
