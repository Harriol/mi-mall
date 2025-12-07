package com.haina.mall.dto;

import lombok.Data;

@Data
public class SearchDTO {
    private String keyword;

    private Integer goodsCategoryId;

    private String orderBy;

    private int page = 1;

}
