package com.haina.mall.dao;

import com.haina.mall.model.Order;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface OrderMapper {

    @Select("select * from `order` order by create_time desc limit #{offset}, #{count}")
    List<Order> selectByPage(Integer offset, Integer count);

    @Select("select COUNT(*) from `order`")
    int selectCount();

    @Select("select * from `order` where is_deleted=0 and user_id=#{userId} order by create_time desc limit #{offset},#{size}")
    List<Order> selectByUserId(Integer userId, Integer offset, Integer size);

    @Select("select COUNT(*) from `order` where is_deleted=0 and user_id=#{userId}")
    int selectCountByUserId(Integer userId);

    @Select("select * from `order` where order_no=#{orderNo}")
    Order selectByOrderNo(String orderNo);

    int deleteByPrimaryKey(Integer id);

    int insert(Order record);

    int insertSelective(Order record);

    Order selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(Order record);

    int updateByPrimaryKey(Order record);
}