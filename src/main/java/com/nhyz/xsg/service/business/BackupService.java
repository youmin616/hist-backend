package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.BackupRecord;

import java.io.File;
import java.util.List;

/**
 * 备份服务接口：mysqldump SQL 与 uploads 实体文件组成 ZIP，并记录可选云镜像状态
 */
public interface BackupService extends IService<BackupRecord> {

    /**
     * 执行备份(同步), 返回记录
     *
     * @param type 备份类型(MANUAL 手动 / DAILY 日备份 / MONTHLY 月备份)
     * @return 备份记录(含本地与云端执行状态, 失败也落库)
     * @throws BizException 备份目录创建失败时抛出
     */
    BackupRecord doBackup(String type);

    /**
     * 全部备份记录(按 ID 倒序)
     *
     * @return 备份记录列表
     */
    List<BackupRecord> listAll();

    /**
     * 取记录对应的文件(校验存在)
     *
     * @param id 备份记录ID
     * @return 备份文件
     * @throws BizException 记录不存在或文件已被删除时抛出
     */
    File resolveFile(Long id);

    /**
     * 删记录并删文件
     *
     * @param id 备份记录ID
     * @throws BizException 记录不存在时抛出
     */
    void deleteBackup(Long id);

    /**
     * 清理 retentionDays 天前的指定类型备份(记录+文件)
     *
     * @param type          备份类型
     * @param retentionDays 保留天数
     */
    void cleanup(String type, int retentionDays);
}
