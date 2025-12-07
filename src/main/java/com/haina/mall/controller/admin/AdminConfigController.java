package com.haina.mall.controller.admin;

import com.haina.mall.constant.StatusConstant;
import com.haina.mall.dao.IndexConfigMapper;
import com.haina.mall.model.AdminUser;
import com.haina.mall.model.IndexConfig;
import com.haina.mall.model.User;
import com.haina.mall.result.R;
import com.haina.mall.util.DateUtil;
import com.haina.mall.util.SessionUtil;
import com.haina.mall.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/admin")
@Slf4j
public class AdminConfigController {

    @Resource
    private IndexConfigMapper indexConfigMapper;

    @GetMapping("indexConfigs")
    public String view(Integer configType, Model model){
        model.addAttribute("configType",configType);
        return "admin/mall_index_config";
    }

    @GetMapping("indexConfigs/list")
    @ResponseBody
    public PageResult list(int configType, int page,int limit){
        log.info("首页配置列表，种类为{}", configType);
        int offset = (page-1) * limit;
        List<IndexConfig> indexConfigs = indexConfigMapper.selectPageByType(configType, offset, limit);
        int count = indexConfigMapper.selectCountByType(configType);
        return PageResult.ok(page, limit, count, indexConfigs);
    }

    @PostMapping("indexConfigs/save")
    @ResponseBody
    public R save(@RequestBody IndexConfig indexConfig, HttpSession session){
        AdminUser adminUser = SessionUtil.getAdminUserSession(session);
        indexConfig.setIsDeleted(StatusConstant.DISABLE);
        indexConfig.setCreateTime(DateUtil.now());
        indexConfig.setCreateUser(adminUser.getId());
        indexConfig.setUpdateTime(DateUtil.now());
        indexConfig.setUpdateUser(adminUser.getId());
        indexConfigMapper.insert(indexConfig);
        return R.ok();
    }

    @PostMapping("indexConfigs/update")
    @ResponseBody
    public R update(@RequestBody IndexConfig indexConfig, HttpSession session){
        log.info("修改一个首页配置{}", indexConfig);
        AdminUser adminUser = SessionUtil.getAdminUserSession(session);
        indexConfig.setUpdateTime(DateUtil.now());
        indexConfig.setUpdateUser(adminUser.getId());
        indexConfigMapper.updateByPrimaryKeySelective(indexConfig);
        return R.ok();
    }

    @PostMapping("indexConfigs/delete")
    @ResponseBody
    public R delete(@RequestBody List<Integer> ids){
        for (Integer id : ids) {
            IndexConfig indexConfig = new IndexConfig();
            indexConfig.setId(id);
            indexConfig.setIsDeleted(StatusConstant.ENABLE);
            indexConfigMapper.updateByPrimaryKeySelective(indexConfig);
            log.info("删除一个首页配置{}", indexConfig);
        }
        return R.ok();
    }
}
