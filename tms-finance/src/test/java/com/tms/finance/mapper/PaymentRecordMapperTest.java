package com.tms.finance.mapper;

import com.tms.finance.TestTmsFinanceApplication;
import com.tms.finance.entity.PaymentRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = TestTmsFinanceApplication.class)
@ActiveProfiles("test")
@ContextConfiguration(classes = TestTmsFinanceApplication.class)
@Transactional
class PaymentRecordMapperTest {

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Test
    void testInsertAndSelect() {
        PaymentRecord record = new PaymentRecord();
        record.setPayNo("PAY20240101001");
        record.setOrderId(100L);
        record.setOrderType(1);
        record.setAmount(new BigDecimal("500.00"));
        record.setPayChannel(1);
        record.setStatus(0);
        record.setCreateTime(LocalDateTime.now());

        int rows = paymentRecordMapper.insert(record);
        assertEquals(1, rows);
        assertNotNull(record.getId());

        PaymentRecord selectedRecord = paymentRecordMapper.selectById(record.getId());
        assertNotNull(selectedRecord);
        assertEquals("PAY20240101001", selectedRecord.getPayNo());
    }
}
