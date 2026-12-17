package com.qinghe.qingheai.service;


import com.qinghe.qingheai.entity.Order;
import com.qinghe.qingheai.exception.OrderAccessDeniedException;
import com.qinghe.qingheai.mapper.OrderMapper;
import org.junit.jupiter.api.Test;


import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class OrderServicePracticeTest {


    private final OrderMapper orderMapper = mock(OrderMapper.class);
    private final OrderService orderService = new OrderService(orderMapper);


    @Test
    void testAccessDeiend() {
        Order orderMock = new Order("D04", "U2", "游泳", LocalDateTime.of(2027, 3, 11, 10, 0), "已预约");
        when(orderMapper.findByOrderId("D04")).thenReturn(orderMock);
        assertThrows(OrderAccessDeniedException.class, () -> orderService.getOrderById("D04"));
        verify(orderMapper,times(1)).findByOrderId("D04");

    }
}
