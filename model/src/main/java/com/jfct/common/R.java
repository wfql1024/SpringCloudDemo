package com.jfct.common;

import lombok.Data;

@Data
public class R {
    private int code;
    private String msg;
    private Object data;

    public static R ok() {
        R r  = new R();
        r.setCode(200);
        return r;
    }

    public static R ok(String msg, Object data) {
        R r  = new R();
        r.setCode(200);
        r.setMsg(msg);
        r.setData(data);
        return r;
    }

    public static R Error() {
        R r  = new R();
        r.setCode(500);
        return r;
    }

    public static R Error(int code, String msg) {
        R r  = new R();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }
}
