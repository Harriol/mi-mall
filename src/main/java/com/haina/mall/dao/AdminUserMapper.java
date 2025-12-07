package com.haina.mall.dao;

import com.haina.mall.model.AdminUser;
import org.apache.ibatis.annotations.Select;

public interface AdminUserMapper {

    @Select("select * from admin_user where login_user_name=#{username} and login_password=#{passMd5}")
    AdminUser login(String username, String passMd5);

    int deleteByPrimaryKey(Integer id);

    int insert(AdminUser record);

    int insertSelective(AdminUser record);

    AdminUser selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(AdminUser record);

    int updateByPrimaryKey(AdminUser record);
}