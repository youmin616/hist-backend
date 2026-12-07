package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.dto.OutlineSaveDTO;
import com.nhyz.xsg.entity.dto.OutlineUpdateDTO;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.entity.vo.OutlineListVO;

import java.util.List;

/** 项目大纲文档服务接口: 按 docType 多版本管理展陈大纲 */
public interface PmOutlineDocService extends IService<PmOutlineDoc> {

    /**
     * 版本列表(不含 content, versionNo 倒序)
     *
     * @param projectId 项目ID
     * @param docType 文档类型
     * @return 版本概要列表(含创建人昵称)
     */
    List<OutlineListVO> listVersions(Long projectId, String docType);

    /** 指定项目下待审核的纲要版本。 */
    List<PmOutlineDoc> listReviewing(Long projectId);

    /**
     * 完整单条(含 content)
     *
     * @param id 文档ID
     * @return 文档完整记录
     * @throws BizException 文档不存在时抛出
     */
    PmOutlineDoc getFull(Long id);

    /**
     * 保存为新版本(versionNo 自动+1, DRAFT)
     *
     * @param dto 文档内容(项目ID/类型/标题/正文)
     * @throws BizException 项目ID为空时抛出
     */
    Long saveNewVersion(OutlineSaveDTO dto);

    /**
     * 编辑(仅 DRAFT)
     *
     * @param id 文档ID
     * @param dto 修改内容
     * @throws BizException 文档不存在或非草稿状态时抛出
     */
    void updateDraft(Long id, OutlineUpdateDTO dto);

    /**
     * 状态流转 DRAFT→REVIEWING→FINAL
     *
     * @param id 文档ID
     * @param status 目标状态
     * @throws BizException 文档不存在或流转不合法时抛出
     */
    void updateStatus(Long id, String status);

    /**
     * 删除(仅 DRAFT)
     *
     * @param id 文档ID
     * @throws BizException 文档不存在或非草稿状态时抛出
     */
    void deleteDraft(Long id);
}
