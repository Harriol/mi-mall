package com.haina.mall.result;

import lombok.Data;

@Data
public class R {
    private int code;
    private String msg;
    private Object data;

    public static R ok(Object data){
        R r = new R();
        r.code = 0;
        r.msg = "success";
        r.data = data;
        return r;
    }

    public static R ok(){
        return ok(null);
    }

    public static R fail(String msg){
        R r = new R();
        r.code = 1;
        r.msg = msg;
        return r;
    }
}
