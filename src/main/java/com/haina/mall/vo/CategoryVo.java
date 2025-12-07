package com.haina.mall.vo;

import lombok.Data;

import java.util.List;

@Data
public class CategoryVo {
    private Integer categoryId;
    private String categoryName;
    //这个属性用来表示当前分类的下级分类列表，它的名字虽然有second，但不代表它就只能是二级分类
    private List<CategoryVo> secondCategory;
}
