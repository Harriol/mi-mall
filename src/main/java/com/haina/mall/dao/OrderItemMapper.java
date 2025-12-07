package com.haina.mall.dao;

import com.haina.mall.model.OrderItem;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface OrderItemMapper {

    @Select("select * from order_item where order_id=#{orderId}")
    List<OrderItem> selectByOrderId(Integer orderId);

    int deleteByPrimaryKey(Integer id);

    int insert(OrderItem record);

    int insertSelective(OrderItem record);

    OrderItem selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(OrderItem record);

    int updateByPrimaryKey(OrderItem record);
}