package com.haina.mall.dao;

import com.haina.mall.model.Category;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CategoryMapper {
    @Select("select * from goods_category where is_deleted=0 and category_level=#{level} and parent_id=#{parentId} limit #{offset}, #{count}")
    List<Category> selectPageByLevelAndPid(Integer level, Integer parentId, Integer offset, Integer count);

    @Select("select count(*) from goods_category where is_deleted=0 and category_level=#{level} and parent_id=#{parentId}")
    int selectCountByLevelAndPid(Integer level, Integer parentId);

    @Select("select * from goods_category where parent_id=#{pid} and is_deleted=0 order by category_rank desc limit #{count}")
    List<Category> selectByParentId(Integer pid,Integer count);

    @Select("select * from goods_category where category_level=#{level}")
    List<Category> selectByCategoryLevel(Integer level);

    int deleteByPrimaryKey(Integer id);

    int insert(Category record);

    int insertSelective(Category record);

    Category selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(Category record);

    int updateByPrimaryKey(Category record);
}