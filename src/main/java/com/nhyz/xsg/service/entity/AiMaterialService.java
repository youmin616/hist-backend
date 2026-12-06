package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.dto.MaterialAuditDTO;
import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.entity.vo.AiMaterialVO;
import com.nhyz.xsg.entity.vo.AiStatsVO;
import com.nhyz.xsg.entity.vo.PmProjectMemberVO;

import java.util.List;

/**
 * AI 采集素材管理接口
 */
public interface AiMaterialService extends IService<AiMaterial> {

    /**
     * 分页查询采集素材, 返回回填板块名称与负责人昵称的 VO
     *
     * @param current     页码, 从 1 开始
     * @param size        每页条数
     * @param sectionCode 板块编码精确匹配, 可空
     * @param status      状态精确匹配: PENDING/ADOPTED/DISCARDED, 可空
     * @param title       标题模糊匹配, 可空
     * @return 素材 VO 分页结果, 按 id 倒序
     */
    Page<AiMaterialVO> pageQuery(long current, long size, String sectionCode, String status, String title);

    /**
     * 查询素材详情
     *
     * @param id 素材ID
     * @return 素材详情
     * @throws BizException 素材不存在
     */
    AiMaterial detail(Long id);

    /**
     * 审核素材(仅 PENDING 状态可审核; ADOPT 时同步写入资料库 lib_material)
     *
     * @param id  素材ID
     * @param dto 审核动作(ADOPT/DISCARD)与审核备注
     * @throws BizException 素材不存在 / 非待审核状态 / action 非法
     */
    void audit(Long id, MaterialAuditDTO dto);

    /**
     * 素材转为板块内容草稿(正文为空时用摘要兜底, 同时生成版本 V1;
     * PENDING 状态的素材顺带置为 ADOPTED)
     *
     * @param id 素材ID
     * @return 新建内容ID
     * @throws BizException 素材不存在 / 素材所属板块不存在
     */
    Long toContent(Long id);

    /**
     * 采集素材统计(今日/近7天/近30天采集量、各状态数量、按板块分布)
     *
     * @return 统计结果
     */
    AiStatsVO stats();

    /**
     * 新素材入库前按默认项目岗位自动确定负责人；无匹配成员时保持未分派。
     */
    void autoAssign(AiMaterial material);

    /**
     * 将素材改派给默认校史馆项目的指定成员。
     */
    void assign(Long id, Long assigneeId);

    /**
     * 默认校史馆项目成员选项，供素材改派使用。
     */
    List<PmProjectMemberVO> assigneeOptions();
}
