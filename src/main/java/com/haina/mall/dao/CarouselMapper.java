package com.haina.mall.dao;

import com.haina.mall.model.Carousel;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CarouselMapper {

    @Select("select * from carousel where is_deleted=0 order by create_time desc limit #{offset}, #{size}")
    List<Carousel> selectByPage(Integer offset,Integer size);

    @Select("select COUNT(*) from carousel where is_deleted=0")
    int selectCount();

    @Select("select * from carousel where is_deleted=0 order by carousel_rank desc limit 5")
    List<Carousel> selectCarousel();

    int deleteByPrimaryKey(Integer id);

    int insert(Carousel record);

    int insertSelective(Carousel record);

    Carousel selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(Carousel record);

    int updateByPrimaryKey(Carousel record);
}