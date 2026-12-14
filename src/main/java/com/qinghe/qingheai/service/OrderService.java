package com.qinghe.qingheai.service;

import com.qinghe.qingheai.entity.Order;
import com.qinghe.qingheai.exception.OrderAccessDeniedException;
import com.qinghe.qingheai.exception.OrderNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class OrderService {
    //建一个常量模拟当前访问的用户
    private static final String CURRENT_USER_ID = "U1";
    //建一个hash表用来存放模拟数据
    private final Map<String, Order> orderMap = new HashMap<>();
    //建一个构造方法用来初始化数据
    public OrderService(){
        Order order1 = new Order(  "A01",
                "U1",
                "羽毛球",
                LocalDateTime.of(2027, 3, 8, 14, 0),
                "已预约");
        Order order2 = new Order(  "A02",
                "U1",
                "乒乓球",
                LocalDateTime.of(2027, 3, 9, 16, 0),
                "已预约");
        Order order3 = new Order(  "B01",
                "U2",
                "羽毛球",
                LocalDateTime.of(2027, 3, 8, 15, 0),
                "已预约");
        orderMap.put(order1.getOrderId(), order1);
        orderMap.put(order2.getOrderId(), order2);
        orderMap.put(order3.getOrderId(), order3);
    }
    //根据订单号获取订单
    public Order getOrderById(String orderId){
        Order order = orderMap.get(orderId);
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
