package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmCollectItem;
import com.nhyz.xsg.entity.vo.CollectItemVO;
import com.nhyz.xsg.entity.vo.CollectStatsVO;

import java.util.List;

/**
 * 收资清单服务接口(收资项维护与缺项统计)
 */
public interface PmCollectItemService extends IService<PmCollectItem> {

    /**
     * 按项目查询收资清单(可按板块/状态过滤, 回填板块、资料及真实内容状态)
     */
    List<CollectItemVO> listItems(Long projectId, String sectionCode, String status);

    /**
     * 新增收资项(未关联资料时默认 MISSING，关联资料后为 COLLECTED)
     *
     * @throws BizException 项目/名称为空时抛出
     */
    void createItem(PmCollectItem item);

    /**
     * 修改收资项(含状态更新)
     *
     * @throws BizException 记录不存在时抛出
     */
    void updateItem(Long id, PmCollectItem item);

    /**
     * 删除收资项(逻辑删除)
     */
    void deleteItem(Long id);

    /**
     * 按板块聚合缺项统计(total/collected/missing)
     */
    List<CollectStatsVO> stats(Long projectId);
}
