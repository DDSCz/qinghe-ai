package com.qinghe.qingheai.service;

import com.qinghe.qingheai.entity.Order;
import com.qinghe.qingheai.exception.OrderAccessDeniedException;
import com.qinghe.qingheai.exception.OrderNotFoundException;
import com.qinghe.qingheai.mapper.OrderMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    private final OrderMapper orderMapper = mock(OrderMapper.class);
    private final OrderService orderService = new OrderService(orderMapper);

    // 测试正常查询订单
    @Test
    void testGetOrderSuccess() {

        Order orderMock = new Order("A01", "U1", "羽毛球", LocalDateTime.of(2027, 3, 8, 14, 0), "已预约");
        when(orderMapper.findByOrderId("A01")).thenReturn(orderMock);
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
        Order orderMock = new Order("B01", "U2", "羽毛球", LocalDateTime.of(2027, 3, 8, 15, 0), "已预约");
        when(orderMapper.findByOrderId("B01")).thenReturn(orderMock);
        assertThrows(OrderAccessDeniedException.class, () -> {
            orderService.getOrderById("B01");
        });
    }

    // 测试订单不存在
    @Test
    void testOrderNotFound() {
        when(orderMapper.findByOrderId("A99")).thenReturn(null);

        assertThrows(OrderNotFoundException.class, () -> {
            orderService.getOrderById("A99");
        });
    }
    //测试练习
    @Test
    void testGetSecondOrder(){
        Order orderMock = new Order("A02", "U1", "乒乓球", LocalDateTime.of(2027, 3, 9, 16, 0), "已预约");
        when(orderMapper.findByOrderId("A02")).thenReturn(orderMock);

        Order order = orderService.getOrderById("A02");
        assertNotNull(order);
        assertEquals("A02", order.getOrderId());
        assertEquals("U1", order.getUserId());
        assertEquals("乒乓球", order.getSportProject());
        assertEquals(LocalDateTime.of(2027, 3, 9, 16, 0), order.getOrderTime());
        assertEquals("已预约", order.getOrderStatus());

    }
}
