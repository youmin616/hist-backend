package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.dto.BatchDTO;
import com.nhyz.xsg.entity.dto.ContentAuditDTO;
import com.nhyz.xsg.entity.dto.ContentSaveDTO;
import com.nhyz.xsg.entity.dto.ContentUpdateDTO;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.entity.po.SecContentVersion;
import com.nhyz.xsg.entity.vo.ContentDetailVO;
import com.nhyz.xsg.entity.vo.ContentVO;
import com.nhyz.xsg.entity.vo.ContentVersionVO;

import java.util.List;

/**
 * 板块内容服务接口: 内容三级审核(DRAFT→REVIEW1→REVIEW2→REVIEW3→PUBLISHED)、
 * 上下架与版本快照/还原
 */
public interface SecContentService extends IService<SecContent> {

    /**
     * 后台分页(可组合过滤, 置顶优先)
     *
     * @param current     页码
     * @param size        每页大小
     * @param sectionId   板块ID过滤(可空)
     * @param status      状态过滤(可空)
     * @param contentType 内容类型过滤(可空)
     * @param title       标题模糊过滤(可空)
     * @return 内容分页 VO(含板块名/创建人/审核人/封面URL)
     */
    Page<ContentVO> pageQuery(long current, long size, Long sectionId, String status,
                              String contentType, String title);

    /**
     * 公开分页(仅 PUBLISHED 且到发布时间, 置顶优先)
     *
     * @param sectionCode 板块编码(可空=全部板块; 编码不存在返回空页)
     * @param current     页码
     * @param size        每页大小
     * @return 公开内容分页 VO
     */
    Page<ContentVO> publicPageQuery(String sectionCode, long current, long size);

    /**
     * 后台详情(不限状态)
     *
     * @param id 内容ID
     * @return 内容详情 VO
     * @throws BizException 内容不存在时抛出
     */
    ContentDetailVO detail(Long id);

    /**
     * 公开详情(仅 PUBLISHED)
     *
     * @param id 内容ID
     * @return 内容详情 VO
     * @throws BizException 内容不存在或未发布时抛出
     */
    ContentDetailVO publicDetail(Long id);

    /**
     * 创建 DRAFT + 版本V1
     *
     * @param dto 内容(板块ID/标题/正文/类型/封面/置顶/发布时间)
     * @throws BizException 板块不存在或标题为空时抛出
     */
    void createContent(ContentSaveDTO dto);

    /**
     * 仅 DRAFT/OFFLINE 可编辑, 旧内容快照进版本
     *
     * @param dto 修改内容(须含ID, remark 作为版本备注)
     * @throws BizException 内容不存在或状态不可编辑时抛出
     */
    void updateContent(ContentUpdateDTO dto);

    /**
     * 提交审核 DRAFT→REVIEW1
     *
     * @param id 内容ID
     * @throws BizException 内容不存在或非草稿状态时抛出
     */
    void submit(Long id);

    /** 审核中撤回为草稿，供板块编辑员修改后重新提交。 */
    void withdraw(Long id);

    /**
     * 三级审核: 初审 EDITOR/AUDITOR/ADMIN, 复审 AUDITOR/ADMIN, 终审 ADMIN;
     * 通过则 REVIEW1→REVIEW2→REVIEW3→PUBLISHED, 驳回回到 DRAFT(须填意见)
     *
     * @param id  内容ID
     * @param dto 审核结果(approved + auditRemark)
     * @throws BizException 内容不存在、状态不可审核、角色不符或驳回未填意见时抛出
     */
    void audit(Long id, ContentAuditDTO dto);

    /**
     * 设置置顶
     *
     * @param id    内容ID
     * @param isTop 0 取消置顶 / 1 置顶
     * @throws BizException isTop 取值非法或内容不存在时抛出
     */
    void updateTop(Long id, Integer isTop);

    /**
     * 下架 PUBLISHED→OFFLINE
     *
     * @param id 内容ID
     * @throws BizException 内容不存在或非已发布状态时抛出
     */
    void offline(Long id);

    /**
     * 批量 OFFLINE/ARCHIVE/DELETE
     *
     * @param dto ids + action(OFFLINE 下架 / ARCHIVE 归档 / DELETE 删除)
     * @throws BizException action 非法时抛出
     */
    void batch(BatchDTO dto);

    /**
     * 删除内容
     *
     * @param id 内容ID
     * @throws BizException 内容不存在时抛出
     */
    void deleteContent(Long id);

    /**
     * 版本列表(versionNo 倒序, 含操作人昵称, 不含正文)
     *
     * @param contentId 内容ID
     * @return 版本概要列表
     */
    List<ContentVersionVO> versions(Long contentId);

    /**
     * 版本详情(含正文快照)
     *
     * @param versionId 版本ID
     * @return 版本完整记录
     * @throws BizException 版本不存在时抛出
     */
    SecContentVersion versionDetail(Long versionId);

    /**
     * 还原到指定版本(还原前自动备份当前内容为新版本, 还原后回到 DRAFT)
     *
     * @param id        内容ID
     * @param versionId 目标版本ID
     * @throws BizException 内容不存在或版本不属于该内容时抛出
     */
    void restore(Long id, Long versionId);
}
