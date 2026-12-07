package com.nhyz.xsg.service.business.impl;

import static org.junit.jupiter.api.Assertions.*;

import com.nhyz.xsg.entity.po.OpsTicket;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

/** SLA 截止时间与超时判定测试。 */
class OpsTicketServiceImplTest {

    private final OpsTicketServiceImpl service = new OpsTicketServiceImpl(null, null);

    @Test
    void appliesLevelOneDeadlines() {
        LocalDateTime created = LocalDateTime.of(2026, 12, 2, 10, 0);
        OpsTicket ticket = ticket(1);
        ReflectionTestUtils.invokeMethod(service, "applyDeadlines", ticket, created);
        assertEquals(created.plusHours(1), ticket.getResponseDeadline());
        assertEquals(created.plusHours(8), ticket.getRepairDeadline());
        assertNull(ticket.getSolutionDeadline());
    }

    @Test
    void appliesLevelTwoAndThreeDeadlines() {
        LocalDateTime created = LocalDateTime.of(2026, 12, 2, 10, 0);
        OpsTicket level2 = ticket(2);
        ReflectionTestUtils.invokeMethod(service, "applyDeadlines", level2, created);
        assertEquals(created.plusHours(2), level2.getResponseDeadline());
        assertEquals(created.plusHours(12), level2.getRepairDeadline());

        OpsTicket level3 = ticket(3);
        ReflectionTestUtils.invokeMethod(service, "applyDeadlines", level3, created);
        assertEquals(created.plusHours(4), level3.getResponseDeadline());
        assertEquals(created.plusHours(24), level3.getSolutionDeadline());
        // 周四、周五和下周一为三个工作日。
        assertEquals(created.plusDays(5), level3.getRepairDeadline());
    }

    @Test
    void levelThreeRepairUsesWorkingDays() {
        LocalDateTime friday = LocalDateTime.of(2026, 12, 4, 16, 0);
        OpsTicket ticket = ticket(3);
        ReflectionTestUtils.invokeMethod(service, "applyDeadlines", ticket, friday);
        assertEquals(DayOfWeek.WEDNESDAY, ticket.getRepairDeadline().getDayOfWeek());
        assertEquals(friday.plusDays(5), ticket.getRepairDeadline());
    }

    @Test
    void completedLateResponseRemainsOverdue() {
        LocalDateTime deadline = LocalDateTime.of(2026, 12, 2, 11, 0);
        assertTrue(
                Boolean.TRUE.equals(
                        ReflectionTestUtils.invokeMethod(
                                service,
                                "isOverdue",
                                deadline,
                                deadline.plusMinutes(1),
                                deadline.plusDays(1))));
        assertFalse(
                Boolean.TRUE.equals(
                        ReflectionTestUtils.invokeMethod(
                                service,
                                "isOverdue",
                                deadline,
                                deadline.minusMinutes(1),
                                deadline.plusDays(1))));
    }

    private OpsTicket ticket(int level) {
        OpsTicket ticket = new OpsTicket();
        ticket.setTicketLevel(level);
        return ticket;
    }
}
