package com.nhyz.xsg.service.business.impl;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.nhyz.xsg.entity.dto.OutlineSaveDTO;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

/** 纲要草稿与过程事件的事务边界回归测试。 */
class PmOutlineDocServiceImplTest {

    @Test
    void saveNewVersionRunsInTransaction() throws NoSuchMethodException {
        Transactional transactional =
                PmOutlineDocServiceImpl.class
                        .getMethod("saveNewVersion", OutlineSaveDTO.class)
                        .getAnnotation(Transactional.class);

        assertNotNull(transactional, "草稿和 VERSION_CREATE 事件必须在同一事务中提交或回滚");
    }
}
