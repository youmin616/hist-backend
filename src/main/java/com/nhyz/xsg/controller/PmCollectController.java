package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PmCollectItem;
import com.nhyz.xsg.entity.vo.CollectItemVO;
import com.nhyz.xsg.entity.vo.CollectStatsVO;
import com.nhyz.xsg.service.entity.PmCollectItemService;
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

import java.util.List;

/**
 * 收资清单接口(收资项维护与缺项统计)
 */
@RestController
@RequestMapping("/pm/collect")
@RequiredArgsConstructor
public class PmCollectController {

    private final PmCollectItemService collectItemService;

    /**
     * 收资清单列表（GET /pm/collect/list，需登录）<br>
     * 参数 projectId 必填，sectionCode/status 可空；返回板块名称已回填的清单。
     */
    @GetMapping("/list")
    public R<List<CollectItemVO>> list(@RequestParam Long projectId,
                                       @RequestParam(required = false) String sectionCode,
                                       @RequestParam(required = false) String status) {
        return R.ok(collectItemService.listItems(projectId, sectionCode, status));
    }

    /**
     * 新增收资项（POST /pm/collect，需登录）<br>
     * 默认 MISSING 缺失状态，required 默认 1 必收。
     */
    @PostMapping
    @OpLog(value = "新增收资项", module = "收资管理")
    public R<Void> create(@RequestBody PmCollectItem item) {
        collectItemService.createItem(item);
        return R.ok();
    }

    /**
     * 修改收资项（PUT /pm/collect/{id}，需登录）<br>
     * 可更新名称/必收/状态/备注等字段。
     */
    @PutMapping("/{id}")
    @OpLog(value = "修改收资项", module = "收资管理")
    public R<Void> update(@PathVariable Long id, @RequestBody PmCollectItem item) {
        collectItemService.updateItem(id, item);
        return R.ok();
    }

    /**
     * 删除收资项（DELETE /pm/collect/{id}，需登录，逻辑删除）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除收资项", module = "收资管理")
    public R<Void> delete(@PathVariable Long id) {
        collectItemService.deleteItem(id);
        return R.ok();
    }

    /**
     * 缺项统计（GET /pm/collect/stats?projectId=，需登录）<br>
     * 按板块聚合 total/collected/missing。
     */
    @GetMapping("/stats")
    public R<List<CollectStatsVO>> stats(@RequestParam Long projectId) {
        return R.ok(collectItemService.stats(projectId));
    }
}
