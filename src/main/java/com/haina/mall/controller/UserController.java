package com.haina.mall.controller;

import com.haina.mall.constant.MessageConstant;
import com.haina.mall.constant.SessionConstant;
import com.haina.mall.constant.StatusConstant;
import com.haina.mall.constant.UserConstant;
import com.haina.mall.dao.CartItemMapper;
import com.haina.mall.dao.UserMapper;
import com.haina.mall.model.User;
import com.haina.mall.result.R;
import com.haina.mall.util.DateUtil;
import com.haina.mall.util.MD5Util;
import com.wf.captcha.SpecCaptcha;
import com.wf.captcha.base.Captcha;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Date;

@Controller
public class UserController {
    @Resource
    private UserMapper userMapper;
    @Resource
    private CartItemMapper cartItemMapper;

    @GetMapping("personal")
    public String personal() {
        return "mall/personal";
    }

    @PostMapping("/personal/updateInfo")
    @ResponseBody
    public R personalUpdate(){

        return R.ok();
    }

    /**
     * 跳转到注册页面
     *
     * @return
     */
    @GetMapping("register")
    public String registerView() {
        return "mall/register";
    }

    /**
     * 注册验证
     *
     * @param loginName
     * @param password
     * @param verifyCode
     * @param session
     * @return
     */
    @PostMapping("register")
    @ResponseBody
    public R register(String loginName, String password, String verifyCode, HttpSession session) {
        //从session中读取正确的验证码
        String rightVerifyCode = (String) session.getAttribute(SessionConstant.VERIFY_CODE_SESSION);
        //把用户输入的验证码和正确的验证码进行比较，比较时忽略大小写
        if (!verifyCode.equalsIgnoreCase(rightVerifyCode)) {
            return R.fail(MessageConstant.VERIFY_CODE_ERROR);
        }
        User eqUser = userMapper.selectByLoginNameUser(loginName);
        if (eqUser != null) {
            return R.fail(MessageConstant.PHONE_EXIST);
        }
        String passMd5 = MD5Util.MD5Encode(password);
        User user = new User();
        user.setLoginName(loginName);
        user.setPasswordMd5(passMd5);
        user.setNickName(UserConstant.DEFAULT_NICKNAME + System.currentTimeMillis());
        user.setIntroduceSign(UserConstant.DEFAULT_INTRODUCE_SIGN);
        user.setAddress(UserConstant.DEFAULT_ADDRESS);
        user.setIsDeleted(StatusConstant.DISABLE);
        user.setLockedFlag(StatusConstant.DISABLE);
        user.setCreateTime(DateUtil.now());
        userMapper.insert(user);
        return R.ok();
    }

    /**
     * 跳转到登录页面
     *
     * @return
     */
    @GetMapping("loginView")
    public String loginView() {
        return "mall/login";
    }

    /**
     * 登录验证功能
     *
     * @param loginName
     * @param password
     * @param verifyCode
     * @param session
     * @return
     */
    //想要返回json格式的数据，需要ResponseBody注解
    @PostMapping("login")
    @ResponseBody
    public R login(String loginName, String password, String verifyCode, HttpSession session) {
        //从session中读取正确的验证码
        String rightVerifyCode = (String) session.getAttribute(SessionConstant.VERIFY_CODE_SESSION);
        //把用户输入的验证码和正确的验证码进行比较，比较时忽略大小写
        if (!verifyCode.equalsIgnoreCase(rightVerifyCode)) {
            return R.fail(MessageConstant.VERIFY_CODE_ERROR);
        }
        //把用户输入的密码进行加密，然后和数据库中的密文进行比较
        String pwdMd5 = MD5Util.MD5Encode(password);
        User user = userMapper.login(loginName, pwdMd5);
        if (user == null) {
            return R.fail(MessageConstant.USERNAME_OR_PASSWORD_ERROR);
        }
        if (user.getLockedFlag() != StatusConstant.DISABLE) {
            return R.fail(MessageConstant.USER_LOCKED);
        }
        Integer shopCartCount = cartItemMapper.selectCountByUserId(user.getId());
        session.setAttribute(SessionConstant.SHOP_CART_SESSION,shopCartCount);
        session.setAttribute(SessionConstant.USER_SESSION, user);
        session.setMaxInactiveInterval(SessionConstant.USER_SESSION_LIFESPAN);
        return R.ok();
    }

    /**
     * 获取验证码，将验证码存入到session中
     *
     * @param response
     * @param session
     * @throws Exception
     */
    @GetMapping("captcha")
    public void captcha(HttpServletResponse response, HttpSession session) throws Exception {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setContentType("image/png");

        //三个参数分别是宽、高、位数
        SpecCaptcha captcha = new SpecCaptcha(110, 40, 4);
        //设置类型 数字和字母组合
        captcha.setCharType(Captcha.TYPE_DEFAULT);
        //设置字体
        captcha.setCharType(Captcha.FONT_9);
        //验证码存入session
        session.setAttribute("user_captcha", captcha.text().toLowerCase());
        session.setMaxInactiveInterval(SessionConstant.VERIFY_CODE_SESSION_LIFESPAN);
        //输出图片流
        captcha.out(response.getOutputStream());
    }

    /**
     * 退出登录
     *
     * @param session
     * @return
     */
    @GetMapping("logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionConstant.USER_SESSION);
        return "redirect:/index";
    }
}