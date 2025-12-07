package com.haina.mall.dao;

import com.haina.mall.dto.SearchDTO;
import com.haina.mall.model.GoodsInfo;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface GoodsInfoMapper {

    @Select("select * from goods_info order by create_time desc limit #{offset}, #{count}")
    List<GoodsInfo> selectByPage(Integer offset, Integer count);

    @Select("select COUNT(*) from goods_info")
    int selectCount();

    List<GoodsInfo> search(SearchDTO searchDTO, Integer offset, Integer size);

    @Select("select count(*) from goods_info where goods_name like concat('%',#{keyword},'%') and goods_sell_status=0")
    int selectCountByKeyword(String keyword);

    int deleteByPrimaryKey(Integer id);

    int insert(GoodsInfo record);

    int insertSelective(GoodsInfo record);

    GoodsInfo selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(GoodsInfo record);

    int updateByPrimaryKeyWithBLOBs(GoodsInfo record);

    int updateByPrimaryKey(GoodsInfo record);
}