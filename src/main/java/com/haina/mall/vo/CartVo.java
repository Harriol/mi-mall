package com.haina.mall.vo;

import lombok.Data;

@Data
public class CartVo {
    private Integer goodsId;
    private String goodsCoverImg;
    private String goodsName;
    private Integer sellingPrice;
    private Integer cartItemId;
    private Integer goodsCount;
}
