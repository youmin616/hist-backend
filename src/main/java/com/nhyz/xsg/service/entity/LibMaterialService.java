package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.entity.vo.CategoryCountVO;
import com.nhyz.xsg.entity.vo.LibMaterialVO;

import java.util.List;

/** 资料库素材管理接口 */
public interface LibMaterialService extends IService<LibMaterial> {

    /**
     * 分页查询资料, 返回回填文件URL的 VO
     *
     * @param current 页码, 从 1 开始
     * @param size 每页条数
     * @param category 分类精确匹配, 可空
     * @param title 标题模糊匹配, 可空
     * @param year 年份精确匹配, 可空
     * @param sourceType 来源类型精确匹配(人工上传/AI采集), 可空
     * @param anniversaryType 校庆资料类型，可空
     * @param source 来源/学校模糊匹配，可空
     * @param layoutStyle 案例版式模糊匹配，可空
     * @param highlights 案例亮点模糊匹配，可空
     * @return 资料 VO 分页结果, 按 id 倒序
     */
    Page<LibMaterialVO> pageQuery(
            long current,
            long size,
            String category,
            String title,
            String year,
            String sourceType,
            String anniversaryType,
            String source,
            String layoutStyle,
            String highlights);

    /**
     * 查询资料完整详情并回填附件 URL 与云镜像状态。
     *
     * @param id 资料ID
     * @return 含案例字段与附件信息的完整资料 VO
     * @throws com.nhyz.xsg.exception.BizException 资料不存在时抛出
     */
    LibMaterialVO detail(Long id);

    /**
     * 按分类统计资料数量, 按数量倒序
     *
     * @return 分类-数量列表
     */
    List<CategoryCountVO> categories();

    /**
     * 人工上传入库(来源类型固定为"人工上传", 未传状态默认 ENABLED)
     *
     * @param material 资料信息, 分类和标题必填
     * @throws BizException 分类或标题为空
     */
    void createMaterial(LibMaterial material);

    /**
     * 更新资料(不允许改来源类型)
     *
     * @param material 资料信息, id 必填
     * @throws BizException 资料ID为空 / 资料不存在
     */
    void updateMaterial(LibMaterial material);

    /** 批量修改分类，并同步重新标准化附件名称。 */
    void changeCategory(List<Long> ids, String category);

    /**
     * 删除资料(仅删记录, 不删物理文件)
     *
     * @param id 资料ID
     * @throws BizException 资料不存在
     */
    void deleteMaterial(Long id);
}
