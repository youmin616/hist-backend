package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.dto.AuditDTO;
import com.nhyz.xsg.entity.dto.SubmissionSaveDTO;
import com.nhyz.xsg.entity.po.ColSubmission;
import com.nhyz.xsg.entity.vo.DonorVO;
import com.nhyz.xsg.entity.vo.PublicSubmissionVO;
import com.nhyz.xsg.entity.vo.SubmissionDetailVO;
import com.nhyz.xsg.entity.vo.SubmissionVO;

import java.util.List;

/**
 * 征集投稿服务接口: 公众投稿、后台审核、公开征集记录与捐赠人公示
 */
public interface ColSubmissionService extends IService<ColSubmission> {

    /**
     * 后台分页(含活动标题/附件数)
     *
     * @param current      页码
     * @param size         每页大小
     * @param campaignId   征集活动ID(可空)
     * @param status       状态过滤(可空)
     * @param materialType 资料类型过滤(可空)
     * @return 投稿分页 VO
     */
    Page<SubmissionVO> pageQuery(long current, long size, Long campaignId, String status, String materialType);

    /**
     * 公开征集记录分页，仅查询审核通过的投稿并返回脱敏字段。
     *
     * @param current    页码
     * @param size       每页大小
     * @param campaignId 征集活动ID(可空)
     * @return 公开征集记录分页
     */
    Page<PublicSubmissionVO> publicPageQuery(long current, long size, Long campaignId);

    /**
     * 详情(含附件)
     *
     * @param id 投稿ID
     * @return 投稿详情 VO(含附件文件列表)
     * @throws BizException 投稿不存在时抛出
     */
    SubmissionDetailVO detail(Long id);

    /**
     * 公开投稿(状态置为 PENDING 待审核)
     *
     * @param dto 投稿内容(活动ID/类型/标题/捐赠人/附件ID列表等)
     * @throws BizException 活动不存在、活动不在征集中或资料类型非法时抛出
     */
    void submit(SubmissionSaveDTO dto);

    /**
     * 审核(仅 PENDING; APPROVED 自动入库 lib_material)
     *
     * @param id  投稿ID
     * @param dto 审核结果(APPROVED/REJECTED + 审核意见)
     * @throws BizException 状态非法、投稿不存在或非待审核状态时抛出
     */
    void audit(Long id, AuditDTO dto);

    /**
     * 删除投稿及其附件关联
     *
     * @param id 投稿ID
     * @throws BizException 投稿不存在时抛出
     */
    void deleteSubmission(Long id);

    /**
     * 捐赠人公示(APPROVED 且非匿名, 按姓名分组)
     *
     * @return 捐赠人列表(姓名+捐赠次数, 按次数倒序)
     */
    List<DonorVO> donorList();
}
