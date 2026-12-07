package com.nhyz.xsg.entity.vo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

/** 公开投稿 DTO 不包含联系方式和内部审核字段。 */
class PublicSubmissionVOTest {

    @Test
    void publicViewDoesNotExposeInternalFields() {
        assertFalse(
                Arrays.stream(PublicSubmissionVO.class.getDeclaredFields())
                        .map(java.lang.reflect.Field::getName)
                        .anyMatch(
                                name ->
                                        name.equals("contact")
                                                || name.equals("auditRemark")
                                                || name.equals("donorInfo")
                                                || name.equals("hitWords")));
    }
}
