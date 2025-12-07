package com.haina.mall.dao;

import com.haina.mall.model.IndexConfig;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface IndexConfigMapper {

    @Select("select * from index_config where config_type=#{type} and is_deleted=0 order by create_time limit #{offset}, #{count}")
    List<IndexConfig> selectPageByType(Integer type, Integer offset, Integer count);

    @Select("select * from index_config where config_type=#{type} and is_deleted=0 order by create_time desc limit #{count}")
    List<IndexConfig> selectByType(Integer type, Integer count);

    @Select("select COUNT(*) from index_config where config_type=#{type} and is_deleted=0")
    int selectCountByType(Integer type);

    int deleteByPrimaryKey(Integer id);

    int insert(IndexConfig record);

    int insertSelective(IndexConfig record);

    IndexConfig selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(IndexConfig record);

    int updateByPrimaryKey(IndexConfig record);
}