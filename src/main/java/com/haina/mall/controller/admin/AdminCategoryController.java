package com.haina.mall.controller.admin;

import com.haina.mall.constant.StatusConstant;
import com.haina.mall.dao.CategoryMapper;
import com.haina.mall.model.AdminUser;
import com.haina.mall.model.Category;
import com.haina.mall.result.R;
import com.haina.mall.util.DateUtil;
import com.haina.mall.util.SessionUtil;
import com.haina.mall.vo.PageResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminCategoryController {

    @Resource
    private CategoryMapper categoryMapper;

    //http://127.0.0.1:9000/admin/categories?parentId=0&categoryLevel=1&backParentId=0
    @GetMapping("/categories")
    public String view(int parentId, int categoryLevel, int backParentId,
                       Model model){
        model.addAttribute("categoryLevel", categoryLevel);
        model.addAttribute("parentId", parentId);
        model.addAttribute("backParentId", backParentId);
        return "/admin/mall_category";
    }

    @GetMapping("/categories/list")
    @ResponseBody
    public PageResult list(int categoryLevel, int parentId,
                           int page, int limit){
        int offset = (page - 1) * limit;
        List<Category> list = categoryMapper.selectPageByLevelAndPid(categoryLevel, parentId, offset, limit);
        int count = categoryMapper.selectCountByLevelAndPid(categoryLevel, parentId);
        return PageResult.ok(page, limit, count, list);
    }

    @PostMapping("/categories/save")
    @ResponseBody
    public R save(@RequestBody Category category, HttpSession session){
        AdminUser adminUser = SessionUtil.getAdminUserSession(session);
        category.setIsDeleted(StatusConstant.DISABLE);
        category.setCreateUser(adminUser.getId());
        category.setCreateTime(DateUtil.now());
        category.setUpdateUser(adminUser.getId());
        category.setUpdateTime(DateUtil.now());
        categoryMapper.insert(category);
        return R.ok();
    }

    @PostMapping("/categories/update")
    @ResponseBody
    public R update(@RequestBody Category category, HttpSession session){
        AdminUser adminUser = SessionUtil.getAdminUserSession(session);
        category.setUpdateTime(DateUtil.now());
        category.setUpdateUser(adminUser.getId());
        categoryMapper.updateByPrimaryKeySelective(category);
        return R.ok();
    }

    @PostMapping("/categories/delete")
    @ResponseBody
    public R delete(@RequestBody List<Integer> ids){
        for (Integer id : ids) {
            Category category = new Category();
            category.setId(id);
            category.setIsDeleted(StatusConstant.ENABLE);
            categoryMapper.updateByPrimaryKeySelective(category);
        }
        return R.ok();
    }

}
