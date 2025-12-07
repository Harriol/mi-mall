package com.haina.mall.vo;

import lombok.Data;

import java.util.List;

@Data
public class PageResult {

    private int currPage;

    private int totalPage;

    private int totalCount;

    private List list;

    public static PageResult ok(int page,int limit, int total, List list){
        PageResult pr = new PageResult();
        pr.currPage = page;
        pr.totalPage = (total+limit-1)/limit;
        pr.totalCount = total;
        pr.list = list;
        return pr;
    }
}
