package com.haina.mall.controller.admin;

import com.haina.mall.constant.StatusConstant;
import com.haina.mall.dao.CarouselMapper;
import com.haina.mall.model.AdminUser;
import com.haina.mall.model.Carousel;
import com.haina.mall.model.User;
import com.haina.mall.result.R;
import com.haina.mall.util.DateUtil;
import com.haina.mall.util.SessionUtil;
import com.haina.mall.vo.PageResult;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminCarouselController {
    @Resource
    private CarouselMapper carouselMapper;

    @GetMapping("carousels")
    public String view(){

        return "admin/mall_carousel";
    }

    @GetMapping("carousels/list")
    @ResponseBody
    public PageResult list(Integer page, Integer limit){
        int offset = (page-1)*limit;
        List<Carousel> list = carouselMapper.selectByPage(offset,limit);
        int count = carouselMapper.selectCount();
        return PageResult.ok(page,limit,count,list);
    }

    @PostMapping("carousels/delete")
    @ResponseBody
    public R delete(@RequestBody List<Integer> ids){
        for (Integer id : ids) {
            Carousel carousel = new Carousel();
            carousel.setId(id);
            carousel.setIsDeleted(StatusConstant.ENABLE);
            carouselMapper.updateByPrimaryKeySelective(carousel);
        }
        return R.ok();
    }

    @PostMapping("carousels/save")
    @ResponseBody
    public R save(@RequestBody Carousel c, HttpSession session){
        AdminUser adminUser = SessionUtil.getAdminUserSession(session);
        c.setIsDeleted(StatusConstant.DISABLE);
        c.setCreateTime(DateUtil.now());
        c.setCreateUser(adminUser.getId());
        c.setUpdateTime(DateUtil.now());
        c.setUpdateUser(adminUser.getId());
        carouselMapper.insert(c);
        return R.ok();
    }

    @GetMapping("carousels/info/{id}")
    @ResponseBody
    public R info(@PathVariable("id") int id){
        Carousel carousel = carouselMapper.selectByPrimaryKey(id);

        return R.ok(carousel);
    }

    @PostMapping("carousels/update")
    @ResponseBody
    public R update(@RequestBody Carousel c, HttpSession session){
        AdminUser adminUser = SessionUtil.getAdminUserSession(session);
        c.setUpdateTime(DateUtil.now());
        c.setUpdateUser(adminUser.getId());
        carouselMapper.updateByPrimaryKeySelective(c);
        return R.ok();
    }
}
