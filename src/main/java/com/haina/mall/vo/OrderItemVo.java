package com.haina.mall.vo;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
public class OrderItemVo {
    private Integer goodsId;

    private String goodsName;

    private String goodsCoverImg;

    private Integer sellingPrice;

    private Integer goodsCount;

    private Date createTime;
}
