package com.qinghe.qingheai.service;

import com.qinghe.qingheai.entity.Order;
import com.qinghe.qingheai.exception.OrderAccessDeniedException;
import com.qinghe.qingheai.exception.OrderNotFoundException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {
    private final OrderService orderService = new OrderService();

    // 测试正常查询订单
    @Test
    void testGetOrderSuccess() {

        Order order = orderService.getOrderById("A01");

        assertNotNull(order);
        assertEquals("A01", order.getOrderId());
        assertEquals("U1", order.getUserId());
        assertEquals("羽毛球", order.getSportProject());
        assertEquals("已预约", order.getOrderStatus());
    }

    // 测试越权访问
    @Test
    void testAccessDenied() {

        assertThrows(OrderAccessDeniedException.class, () -> {
            orderService.getOrderById("B01");
        });
    }

    // 测试订单不存在
    @Test
    void testOrderNotFound() {

        assertThrows(OrderNotFoundException.class, () -> {
            orderService.getOrderById("A99");
        });
    }
    //测试练习
    @Test
    void testGetSecondOrder(){
        Order order = orderService.getOrderById("A02");
        assertNotNull(order);
        assertEquals("U1", order.getUserId());
        assertEquals("乒乓球", order.getSportProject());
        assertEquals(LocalDateTime.of(2027, 3, 9, 16, 0), order.getOrderTime());
    }
}
