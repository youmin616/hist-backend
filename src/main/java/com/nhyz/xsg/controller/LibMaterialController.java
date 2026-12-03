package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.entity.LibMaterialService;
import com.nhyz.xsg.entity.vo.CategoryCountVO;
import com.nhyz.xsg.entity.vo.LibMaterialVO;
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
import java.util.Map;

/**
 * 资料库管理
 */
@RestController
@RequestMapping("/lib/material")
@RequiredArgsConstructor
public class LibMaterialController {

    private final LibMaterialService materialService;

    /**
     * 分页查询资料（GET /lib/material/page，需登录）<br>
     * 参数：current/size 分页；category 分类、title 标题模糊、year 年份、sourceType 来源类型可选过滤。
     */
    @GetMapping("/page")
    public R<PageResult<LibMaterialVO>> page(@RequestParam(defaultValue = "1") long current,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String category,
                                             @RequestParam(required = false) String title,
                                             @RequestParam(required = false) String year,
                                             @RequestParam(required = false) String sourceType) {
        Page<LibMaterialVO> page = materialService.pageQuery(current, size, category, title, year, sourceType);
        return R.ok(PageResult.of(page));
    }

    /**
     * 资料分类统计（GET /lib/material/categories，需登录）<br>
     * 返回各分类下的资料数量，供分类筛选栏展示。
     */
    @GetMapping("/categories")
    public R<List<CategoryCountVO>> categories() {
        return R.ok(materialService.categories());
    }

    /**
     * 新增资料（POST /lib/material，需登录）<br>
     * 参数 material：标题、分类、年份、来源、附件文件 id 等。
     */
    @PostMapping
    @OpLog(value = "新增资料", module = "资料库")
    public R<Void> create(@RequestBody LibMaterial material) {
        materialService.createMaterial(material);
        return R.ok();
    }

    /**
     * 修改资料（PUT /lib/material，需登录）<br>
     * 参数 material：必含 id。
     */
    @PutMapping
    @OpLog(value = "修改资料", module = "资料库")
    public R<Void> update(@RequestBody LibMaterial material) {
        materialService.updateMaterial(material);
        return R.ok();
    }

    /**
     * 删除资料（DELETE /lib/material/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除资料", module = "资料库")
    public R<Void> delete(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return R.ok();
    }

    /**
     * 批量改分类（PUT /lib/material/batch-category，需登录）<br>
     * body: {ids:[], category:"新分类"}；用于参考素材等批量归档调整
     */
    @PutMapping("/batch-category")
    @OpLog(value = "批量改分类", module = "资料库")
    public R<Void> batchCategory(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) body.get("ids");
        String category = (String) body.get("category");
        if (ids == null || ids.isEmpty() || category == null || category.isBlank()) {
            throw new BizException("ids 与 category 不能为空");
        }
        List<LibMaterial> list = materialService.listByIds(ids);
        for (LibMaterial m : list) {
            m.setCategory(category);
        }
        materialService.updateBatchById(list);
        return R.ok();
    }
}
