package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.ColCampaign;
import com.nhyz.xsg.service.entity.ColCampaignService;
import com.nhyz.xsg.entity.vo.CampaignVO;
import com.nhyz.xsg.entity.dto.StatusDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 征集活动管理(后台)
 */
@RestController
@RequestMapping("/col/campaign")
@RequiredArgsConstructor
public class ColCampaignController {

    private final ColCampaignService campaignService;

    /**
     * 分页查询征集活动（GET /col/campaign/page，需登录）<br>
     * 参数：current/size 分页；title 标题模糊、status 状态可选过滤。
     */
    @GetMapping("/page")
    public R<PageResult<CampaignVO>> page(@RequestParam(defaultValue = "1") long current,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String title,
                                          @RequestParam(required = false) String status) {
        Page<CampaignVO> page = campaignService.pageQuery(current, size, title, status);
        return R.ok(PageResult.of(page));
    }

    /**
     * 查询征集活动详情（GET /col/campaign/{id}，需登录）
     */
    @GetMapping("/{id}")
    public R<ColCampaign> getById(@PathVariable Long id) {
        ColCampaign campaign = campaignService.getById(id);
        if (campaign == null) {
            return R.fail("征集活动不存在");
        }
        return R.ok(campaign);
    }

    /**
     * 新增征集活动（POST /col/campaign，需登录）<br>
     * 参数 campaign：标题、说明、起止时间、所需资料类型等。
     */
    @PostMapping
    @OpLog(value = "新增征集活动", module = "征集管理")
    public R<Void> create(@RequestBody ColCampaign campaign) {
        campaignService.createCampaign(campaign);
        return R.ok();
    }

    /**
     * 修改征集活动（PUT /col/campaign，需登录）<br>
     * 参数 campaign：必含 id。
     */
    @PutMapping
    @OpLog(value = "修改征集活动", module = "征集管理")
    public R<Void> update(@RequestBody ColCampaign campaign) {
        campaignService.updateCampaign(campaign);
        return R.ok();
    }

    /**
     * 征集活动状态切换（PUT /col/campaign/{id}/status，需登录）<br>
     * 参数 dto.status：目标状态（草稿/进行中/已结束等）。
     */
    @PutMapping("/{id}/status")
    @OpLog(value = "征集活动状态切换", module = "征集管理")
    public R<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusDTO dto) {
        campaignService.updateStatus(id, dto.getStatus());
        return R.ok();
    }

    /**
     * 删除征集活动（DELETE /col/campaign/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除征集活动", module = "征集管理")
    public R<Void> delete(@PathVariable Long id) {
        campaignService.deleteCampaign(id);
        return R.ok();
    }
}
