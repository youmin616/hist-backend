package com.nhyz.xsg.service.business;

import java.util.List;

/**
 * 线索提取服务接口: 从文本中提取人物、事件、时间等结构化线索
 */
public interface NerExtractService {

    /**
     * 提取人物姓名（院士/教授/老师/校长/专家/校友等称谓前的中文姓名）
     *
     * @param text 待分析文本
     * @return 人物姓名列表（去重）
     */
    List<String> extractPersons(String text);

    /**
     * 提取事件类型（校庆/高考/竞赛/授牌/捐赠/落成/培训/宣讲等活动关键词）
     *
     * @param text 待分析文本
     * @return 事件关键词列表（去重）
     */
    List<String> extractEvents(String text);

    /**
     * 提取全部年份（19xx/20xx，去重升序）
     *
     * @param text 待分析文本
     * @return 年份列表（去重升序）
     */
    List<Integer> extractYears(String text);
}
