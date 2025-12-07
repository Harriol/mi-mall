package com.haina.mall.controller.admin;

import com.haina.mall.dao.CategoryMapper;
import com.haina.mall.dao.GoodsInfoMapper;
import com.haina.mall.model.Category;
import com.haina.mall.model.GoodsInfo;
import com.haina.mall.result.R;
import com.haina.mall.vo.PageResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminGoodsController {

    @Resource
    private GoodsInfoMapper goodsInfoMapper;

    @Resource
    private CategoryMapper categoryMapper;

    @GetMapping("goods")
    public String goods(){
        return "admin/mall_goods";
    }

    @GetMapping("goods/list")
    @ResponseBody
    public PageResult goodsList(int page, int limit){
        int offset = (page - 1) * limit;
        List<GoodsInfo> infoList = goodsInfoMapper.selectByPage(offset, limit);
        int count = goodsInfoMapper.selectCount();
        return PageResult.ok(page, limit, count, infoList);
    }

    @PutMapping("/goods/status/{status}")
    @ResponseBody
    public R putUpOrDown(@PathVariable("status") int status,
                              @RequestBody List<Integer> ids){
        for (Integer id : ids) {
            GoodsInfo info = new GoodsInfo();
            info.setId(id);
            info.setGoodsSellStatus(status);
            goodsInfoMapper.updateByPrimaryKeySelective(info);
        }
        return R.ok();
    }


}
