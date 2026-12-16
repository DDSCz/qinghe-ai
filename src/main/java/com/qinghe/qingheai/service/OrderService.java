package com.qinghe.qingheai.service;

import com.qinghe.qingheai.entity.Order;
import com.qinghe.qingheai.exception.OrderAccessDeniedException;
import com.qinghe.qingheai.exception.OrderNotFoundException;
import com.qinghe.qingheai.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
@RequiredArgsConstructor
@Service
public class OrderService {
    //建一个常量模拟当前访问的用户
    private static final String CURRENT_USER_ID = "U1";

    private final OrderMapper orderMapper;

    //根据订单号获取订单
    public Order getOrderById(String orderId){
        Order order = orderMapper.findByOrderId(orderId);
        //判断是否存在该订单
        if (order == null){
            throw new OrderNotFoundException("Order not found");
        }
        //判断订单是否属于该用户
        if(!CURRENT_USER_ID.equals(order.getUserId())){
            throw new OrderAccessDeniedException("Access denied");
        }
        //返回订单
        return order;
    }
}
