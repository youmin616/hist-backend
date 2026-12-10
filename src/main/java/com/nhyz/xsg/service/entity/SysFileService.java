package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.SysFile;

import org.springframework.web.multipart.MultipartFile;

/** 文件上传与查询接口 */
public interface SysFileService extends IService<SysFile> {

    /**
     * 上传文件, 返回入库后的文件记录; 磁盘按 "上传根目录/yyyyMM/UUID.后缀" 分目录存储, URL 形如 /files/yyyyMM/UUID.后缀
     *
     * @param file 上传的文件, 不能为空
     * @param bizType 业务类型标识(如 avatar/cover 等), 仅作记录用途
     * @return 入库后的文件记录(含 fileUrl)
     * @throws BizException 文件为空 / 创建目录失败 / 文件保存失败
     */
    SysFile upload(MultipartFile file, String bizType);

    /**
     * 登记 HTTP/HTTPS 外链附件，不下载第三方资源。
     *
     * @param url 外链地址
     * @param bizType 业务类型标识
     * @return 入库后的外链文件记录
     */
    SysFile registerExternal(String url, String bizType);

    /**
     * 分页查询文件记录, 按 id 倒序(最新在前)
     *
     * @param current 页码, 从 1 开始
     * @param size 每页条数
     * @return 文件分页结果
     */
    Page<SysFile> pageQuery(long current, long size);
}
