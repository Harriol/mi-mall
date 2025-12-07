package com.haina.mall.controller.admin;

import com.haina.mall.dao.UserMapper;
import com.haina.mall.model.User;
import com.haina.mall.result.R;
import com.haina.mall.vo.PageResult;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Controller
@RequestMapping("admin")
public class AdminUsersController {

    @Resource
    private UserMapper userMapper;

    @GetMapping("/users")
    public String view() {
        return "admin/mall_user";
    }

    @GetMapping("/users/list")
    @ResponseBody
    public PageResult list(int page, int limit) {
        int offset = (page - 1) * limit;
        List<User> userList = userMapper.selectByPage(offset, limit);
        int count = userMapper.selectCount();
        return PageResult.ok(page, limit, count, userList);
    }

    @PostMapping("/users/lock/{lockStatus}")
    @ResponseBody
    public R lock(@RequestBody List<Integer> ids,
                  @PathVariable("lockStatus") int lockStatus){
        for (Integer id : ids) {
            User user = new User();
            user.setId(id);
            user.setLockedFlag(lockStatus);
            userMapper.updateByPrimaryKeySelective(user);
        }
        return R.ok();
    }
}
