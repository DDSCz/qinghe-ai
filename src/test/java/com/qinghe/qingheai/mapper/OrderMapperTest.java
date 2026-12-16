package com.qinghe.qingheai.mapper;


import com.qinghe.qingheai.entity.Order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.ai.deepseek.api-key=test-only")
public class OrderMapperTest {
    @Autowired
    private OrderMapper orderMapper;
    @Test
    void testFindOrderById() {
        Order order = orderMapper.findByOrderId("A01");
        assertNotNull(order);
        assertEquals("A01",order.getOrderId());
        assertEquals("U1",order.getUserId());
        assertEquals("羽毛球",order.getSportProject());
        assertEquals("已预约",order.getOrderStatus());
        assertEquals(LocalDateTime.of(2027,3,8,14,0),order.getOrderTime());

    }
    @Test
    void testOrderNotFound() {
        assertNull(orderMapper.findByOrderId("A99"));
    }

}
