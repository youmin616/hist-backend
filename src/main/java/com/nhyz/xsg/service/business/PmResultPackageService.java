package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.PmResultPackage;
import com.nhyz.xsg.entity.vo.ResultPackageVO;

import java.util.List;

/**
 * 成果归档包服务接口: 项目过程资料、实体附件与门户页面 JSON 的 ZIP 归档
 */
public interface PmResultPackageService extends IService<PmResultPackage> {

    /**
     * 生成项目成果 ZIP 并归档(锁定不可修改)
     *
     * @param projectId 项目ID
     * @param title     成果包标题
     * @param remark    归档说明
     * @return 归档记录(含文件大小)
     */
    ResultPackageVO createPackage(Long projectId, String title, String remark);

    /**
     * 按项目查询归档包列表
     *
     * @param projectId 项目ID
     * @return 归档包列表(按时间倒序)
     */
    List<ResultPackageVO> listByProject(Long projectId);
}
