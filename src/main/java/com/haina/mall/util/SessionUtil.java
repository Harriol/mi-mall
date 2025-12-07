package com.haina.mall.util;

import com.haina.mall.constant.SessionConstant;
import com.haina.mall.model.AdminUser;
import com.haina.mall.model.User;

import javax.servlet.http.HttpSession;

public class SessionUtil {
    public static User getUserSession(HttpSession session){
        return (User) session.getAttribute(SessionConstant.USER_SESSION);
    }

    public static AdminUser getAdminUserSession(HttpSession session){
        return (AdminUser) session.getAttribute(SessionConstant.ADMIN_USER_SESSION);
    }

    public static Integer getShopCartCountSession(HttpSession session){
        return (Integer) session.getAttribute(SessionConstant.SHOP_CART_SESSION);
    }
}
