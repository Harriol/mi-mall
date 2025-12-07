package com.haina.mall.controller.admin;

import com.haina.mall.constant.CategoryConstant;
import com.haina.mall.constant.SessionConstant;
import com.haina.mall.dao.CategoryMapper;
import com.haina.mall.dao.GoodsInfoMapper;
import com.haina.mall.model.AdminUser;
import com.haina.mall.model.Category;
import com.haina.mall.model.GoodsInfo;
import com.haina.mall.result.R;
import com.haina.mall.util.DateUtil;
import com.haina.mall.util.SessionUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminGoodsEditController {

    @Resource
    private CategoryMapper categoryMapper;

    @Resource
    private GoodsInfoMapper goodsInfoMapper;

    @GetMapping("/goods/edit")
    public String editGoods(Integer goodsId, Model model){
        int firstPid = 0;
        int secondPid = 0;
        int thirdPid = 0;
        List<Category> firstLevel;
        List<Category> secondLevel;
        List<Category> thirdLevel;
        if(goodsId != null){
            GoodsInfo info = goodsInfoMapper.selectByPrimaryKey(goodsId);
            Category infoThirdLevel = categoryMapper.selectByPrimaryKey(info.getGoodsCategoryId());
            Category infoSecondLevel = categoryMapper.selectByPrimaryKey(infoThirdLevel.getParentId());
            Category infoFirstLevel = categoryMapper.selectByPrimaryKey(infoSecondLevel.getParentId());

            model.addAttribute("goods", info);
            model.addAttribute("firstLevelCategoryId", infoFirstLevel.getId());
            model.addAttribute("secondLevelCategoryId", infoSecondLevel.getId());
            model.addAttribute("thirdLevelCategoryId", infoThirdLevel.getId());

            secondPid = infoFirstLevel.getId();
            thirdPid = infoSecondLevel.getId();
        }
            firstLevel = categoryMapper.selectByParentId(firstPid, 100);
            secondLevel = categoryMapper.selectByParentId(secondPid!=0? secondPid:firstLevel.get(0).getId(), 100);
            thirdLevel = categoryMapper.selectByParentId(thirdPid!=0? thirdPid:secondLevel.get(0).getId(), 100);

        model.addAttribute("firstLevelCategories", firstLevel);
        model.addAttribute("secondLevelCategories", secondLevel);
        model.addAttribute("thirdLevelCategories", thirdLevel);
        return "/admin/mall_goods_edit";
    }

    @GetMapping("/categories/listForSelect")
    @ResponseBody
    public R listForSelect(int categoryId){
        Map<String, List<Category>> map = new HashMap<>();
        //根据categoryId查询它的下一级分类
        List<Category> listA = categoryMapper.selectByParentId(categoryId, 100);
        //如果listA集合是二级分类集合，那么还要继续去查询它的第一个二级分类的三级分类列表
        if(!listA.isEmpty() && listA.get(0).getCategoryLevel() == CategoryConstant.SECOND_CATEGORY_LEVEL){
            int catId = listA.get(0).getId();
            List<Category> listB = categoryMapper.selectByParentId(catId, 100);
            map.put("secondLevelCategories", listA);
            if(listB != null){
                map.put("thirdLevelCategories", listB);
            }
        } else if (!listA.isEmpty() && listA.get(0).getCategoryLevel() == CategoryConstant.THIRD_CATEGORY_LEVEL) {
            map.put("secondLevelCategories", listA);
        }
        return R.ok(map);
    }

    @PostMapping("/goods/save")
    @ResponseBody
    public R save(@RequestBody GoodsInfo info, HttpSession session){
        AdminUser adminUser = SessionUtil.getAdminUserSession(session);

        info.setCreateUser(adminUser.getId());
        info.setCreateTime(DateUtil.now());
        info.setUpdateUser(adminUser.getId());
        info.setUpdateTime(DateUtil.now());
        goodsInfoMapper.insert(info);
        return R.ok();
    }
    
    @PostMapping("/goods/update")
    @ResponseBody
    public R update(@RequestBody GoodsInfo info, HttpSession session){
        AdminUser adminUser = SessionUtil.getAdminUserSession(session);
        info.setUpdateUser(adminUser.getId());
        info.setUpdateTime(DateUtil.now());
        goodsInfoMapper.updateByPrimaryKeySelective(info);
        return R.ok();
    }
}
