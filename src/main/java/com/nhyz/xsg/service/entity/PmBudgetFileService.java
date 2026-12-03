package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmBudgetFile;
import com.nhyz.xsg.entity.vo.BudgetFileVO;

import java.util.List;

/**
 * 项目预算归档文件接口
 */
public interface PmBudgetFileService extends IService<PmBudgetFile> {

    /**
     * 查询项目下的预算归档文件, 返回回填文件名/URL/上传时间的 VO
     *
     * @param projectId 项目ID
     * @param itemId    预算项ID过滤, 可空(空表示整个项目)
     * @return 归档文件 VO 列表, 按 id 倒序
     */
    List<BudgetFileVO> listByProject(Long projectId, Long itemId);

    /**
     * 新增预算归档记录(关联已上传的 sys_file)
     *
     * @param budgetFile 归档记录, projectId/fileId 必填
     * @throws BizException 项目ID或文件ID为空 / 文件不存在
     */
    void createBudgetFile(PmBudgetFile budgetFile);

    /**
     * 删除归档记录(仅删关联, 不删物理文件)
     *
     * @param id 归档记录ID
     * @throws BizException 归档记录不存在
     */
    void deleteBudgetFile(Long id);
}
