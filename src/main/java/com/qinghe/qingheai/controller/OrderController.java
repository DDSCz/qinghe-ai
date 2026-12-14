package com.qinghe.qingheai.controller;

import com.qinghe.qingheai.entity.Order;
import com.qinghe.qingheai.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    @Autowired
    private OrderService orderService;
    // 根据订单编号获取订单
    @GetMapping("/{id}")
    public Order getOrderById(@PathVariable("id") String id)
    {
        return orderService.getOrderById(id);
    }
}
