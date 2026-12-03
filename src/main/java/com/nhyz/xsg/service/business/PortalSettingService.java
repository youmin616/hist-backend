package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.vo.LibMaterialVO;
import com.nhyz.xsg.entity.dto.SettingUpdateDTO;
import com.nhyz.xsg.entity.po.PortalSetting;
import com.nhyz.xsg.entity.vo.PortalOverviewVO;

import java.util.List;
import java.util.Map;

/**
 * 门户设置服务接口: 站点配置维护与门户公开数据聚合
 */
public interface PortalSettingService extends IService<PortalSetting> {

    /**
     * 全部设置项(按 ID 升序)
     *
     * @return 设置项列表
     */
    List<PortalSetting> listAll();

    /**
     * 更新(key 必须已存在)
     *
     * @param dto 设置项 key + 新值
     * @throws BizException 设置项不存在时抛出
     */
    void updateSetting(SettingUpdateDTO dto);

    /**
     * 公开配置: {siteName,motto,slogan,theme}
     *
     * @return 全部设置项的 key→value 映射(供门户前台读取)
     */
    Map<String, String> publicConfig();

    /**
     * 门户总览数据
     *
     * @return 总览 VO(内容数/资料数/访问量/捐赠人数/最新发布6条/置顶5条)
     */
    PortalOverviewVO overview();

    /**
     * 公开资料库分页
     *
     * @param current  页码
     * @param size     每页大小
     * @param category 分类过滤(可空)
     * @param title    标题模糊过滤(可空)
     * @return 资料分页 VO(含附件 URL)
     */
    Page<LibMaterialVO> publicMaterialPage(long current, long size, String category, String title);

    /**
     * 静默记录访问(失败不影响前台)
     *
     * @param page        访问页面路径
     * @param sectionCode 板块编码(可空)
     * @param ip          访客 IP
     * @param userAgent   访客 UA
     */
    void recordVisit(String page, String sectionCode, String ip, String userAgent);

    /**
     * 全站搜索(免登录): 同时检索已发布内容与资料库
     *
     * @param keyword 关键词(标题/正文模糊匹配)
     * @return {contents:[已发布内容简表], materials:[资料简表]}
     */
    Map<String, Object> searchAll(String keyword);
}
