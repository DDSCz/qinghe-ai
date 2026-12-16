package com.qinghe.qingheai.mapper;


import com.qinghe.qingheai.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrderMapper {

    @Select("SELECT user_id,order_id,sport_project,order_time,order_status FROM orders WHERE order_id = #{orderId}")
    Order findByOrderId(@Param("orderId") String orderId);
}
