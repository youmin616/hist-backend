package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.SecSection;

import java.util.List;

/** 板块业务服务。 */
public interface SecSectionService extends IService<SecSection> {

    /** 普通用户查询启用板块，管理员查询全部板块。 */
    List<SecSection> listForCurrentUser();

    /** 查询启用板块并按排序号升序排列。 */
    List<SecSection> listEnabled();

    /** 新增板块。 */
    SecSection createSection(SecSection section);

    /** 修改板块，编码不可修改。 */
    void updateSection(Long id, SecSection section);
}
