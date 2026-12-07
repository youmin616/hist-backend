package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.PmOutlineDoc;
import com.nhyz.xsg.entity.po.PmOutlineReview;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.vo.OutlineReviewVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmOutlineDocMapper;
import com.nhyz.xsg.mapper.PmOutlineReviewMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.entity.PmOutlineReviewService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 纲要评审意见实现: 评审留痕, 评审人取当前登录用户 */
@Service
@RequiredArgsConstructor
public class PmOutlineReviewServiceImpl extends ServiceImpl<PmOutlineReviewMapper, PmOutlineReview>
        implements PmOutlineReviewService {

    private final PmOutlineDocMapper outlineDocMapper;
    private final SysUserMapper sysUserMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;
    private final com.nhyz.xsg.service.entity.PmOutlineEventService eventService;

    @Override
    public List<OutlineReviewVO> listByOutline(Long outlineId) {
        PmOutlineDoc doc = outlineDocMapper.selectById(outlineId);
        if (doc == null) {
            throw new BizException("纲要文档不存在");
        }
        accessService.requireMember(doc.getProjectId());
        List<PmOutlineReview> reviews = baseMapper.selectByOutlineId(outlineId);
        if (reviews.isEmpty()) {
            return List.of();
        }
        List<Long> reviewerIds =
                reviews.stream().map(PmOutlineReview::getReviewerId).distinct().toList();
        Map<Long, SysUser> userMap =
                sysUserMapper.selectBatchIds(reviewerIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        return reviews.stream()
                .map(
                        r -> {
                            OutlineReviewVO vo = new OutlineReviewVO();
                            vo.setId(r.getId());
                            vo.setOutlineId(r.getOutlineId());
                            vo.setReviewerId(r.getReviewerId());
                            SysUser reviewer = userMap.get(r.getReviewerId());
                            vo.setReviewerName(reviewer != null ? reviewer.getNickname() : null);
                            vo.setOpinion(r.getOpinion());
                            vo.setResult(r.getResult());
                            vo.setCreateTime(r.getCreateTime());
                            return vo;
                        })
                .toList();
    }

    @Override
    public void addReview(Long outlineId, String opinion, String result) {
        PmOutlineDoc doc = outlineDocMapper.selectById(outlineId);
        if (doc == null) {
            throw new BizException("纲要文档不存在");
        }
        accessService.requirePermission(doc.getProjectId(), "REVIEW");
        if (opinion == null || opinion.isBlank()) {
            throw new BizException("评审意见不能为空");
        }
        if (!List.of(
                        PmOutlineReview.RESULT_APPROVE,
                        PmOutlineReview.RESULT_REJECT,
                        PmOutlineReview.RESULT_COMMENT)
                .contains(result)) {
            throw new BizException("非法评审结论: " + result);
        }
        PmOutlineReview review = new PmOutlineReview();
        review.setOutlineId(outlineId);
        review.setReviewerId(SecurityUtil.getUserId());
        review.setOpinion(opinion);
        review.setResult(result);
        save(review);
        eventService.record(doc, "REVIEW_COMMENT", "记录评审意见 · " + result, opinion);
    }
}
