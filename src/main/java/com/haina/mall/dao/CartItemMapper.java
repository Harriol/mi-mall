package com.haina.mall.dao;

import com.haina.mall.model.CartItem;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CartItemMapper {

    @Select("select * from shopping_cart_item where user_id=#{uid} and is_deleted=0")
    List<CartItem> selectByUserId(Integer uid);

    @Select("select * from shopping_cart_item where user_id=#{uid} and goods_id=#{gid} and is_deleted=0")
    CartItem selectByUidAndGid(int uid, int gid);

    @Select("select count(*) from shopping_cart_item where user_id=#{uid} and is_deleted=0")
    Integer selectCountByUserId(int uid);

    int deleteByPrimaryKey(Integer id);

    int insert(CartItem record);

    int insertSelective(CartItem record);

    CartItem selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(CartItem record);

    int updateByPrimaryKey(CartItem record);
}