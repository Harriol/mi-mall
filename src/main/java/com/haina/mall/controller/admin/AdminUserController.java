package com.haina.mall.controller.admin;

import com.haina.mall.constant.MessageConstant;
import com.haina.mall.constant.SessionConstant;
import com.haina.mall.constant.StatusConstant;
import com.haina.mall.dao.AdminUserMapper;
import com.haina.mall.model.AdminUser;
import com.haina.mall.util.MD5Util;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminUserController {

    @Resource
    private AdminUserMapper adminUserMapper;

    @GetMapping("loginView")
    public String loginView(){
        return "admin/login";
    }

    @PostMapping("/login")
    public String login(String username, String password, String verifyCode,
                        HttpSession session,
                        RedirectAttributes ra){
        String right = (String)session.getAttribute(SessionConstant.VERIFY_CODE_SESSION);
        //如果验证码不对，则跳转回登录页面
        if(!verifyCode.equalsIgnoreCase(right)){
            ra.addFlashAttribute("errorMsg", MessageConstant.VERIFY_CODE_ERROR);
            return "redirect:/admin/loginView";
        }
        String passMd5 = MD5Util.MD5Encode(password);
        AdminUser adminUser = adminUserMapper.login(username, passMd5);
        if(adminUser == null){
            ra.addFlashAttribute("errorMsg",MessageConstant.USERNAME_OR_PASSWORD_ERROR);
            return "redirect:/admin/loginView";
        }
        if(adminUser.getLocked() == StatusConstant.ENABLE){
            ra.addFlashAttribute("errorMsg", MessageConstant.USER_LOCKED);
            return "redirect:/admin/loginView";
        }
        session.setAttribute(SessionConstant.ADMIN_USER_SESSION,adminUser);
        session.setMaxInactiveInterval(SessionConstant.USER_SESSION_LIFESPAN);
        return "redirect:/admin/index";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session){
        session.removeAttribute(SessionConstant.ADMIN_USER_SESSION);
        return "redirect:/admin/loginView";
    }

    @GetMapping("/index")
    public String index(){
        return "admin/index";
    }
}
