package com.nhyz.xsg.service.business;

import java.util.List;
import java.util.Map;

/** 智慧终端数据服务。 */
public interface IotService {

    /** 启用板块的终端导览索引。 */
    List<Map<String, Object>> sectionMaps();

    /** 最新已发布内容的终端索引。 */
    List<Map<String, Object>> latestContents(int limit);

    /** 门户设置键值映射。 */
    Map<String, String> settings();
}
