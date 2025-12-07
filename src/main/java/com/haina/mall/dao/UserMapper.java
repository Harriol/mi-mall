package com.haina.mall.dao;

import com.haina.mall.model.User;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UserMapper {

    @Select("select * from user order by create_time limit #{offset}, #{count}")
    List<User> selectByPage(Integer offset, Integer count);

    @Select("select count(*) from user")
    int selectCount();

    @Select("select * from user where login_name=#{loginName} and is_deleted=0 and locked_flag=0")
    User selectByLoginNameUser(String loginName);

    @Select("select * from user where login_name=#{userName} and password_md5=#{pwd} and is_deleted=0 and locked_flag=0")
    User login(String userName,String pwd);

    int deleteByPrimaryKey(Integer id);

    int insert(User record);

    int insertSelective(User record);

    User selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(User record);

    int updateByPrimaryKey(User record);
}