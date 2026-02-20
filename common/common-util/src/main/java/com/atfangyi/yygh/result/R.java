package com.atfangyi.smart.venue.cloud.result;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/*
 * @Author:  方毅
 * @date:  2025/9/16 21:26
 */
@Data
public class R {

    private Integer code;

    private Map<String, Object> data;

    private String message;

    public static R ok(String key, Object value) {
        HashMap<String, Object> map = new HashMap<>();
        map.put(key, value);
        R r = new R();
        r.setCode(200);
        r.setData(map);
        return r;
    }

    public R data(String key, Object value) {
        this.data.put(key, value);
        return this;
    }

    public R setMessageResponse(String message) {
        this.setMessage(message);
        return this;
    }

    public static R fail() {
        R r = new R();
        r.setCode(200);
        r.setMessage("错误") ;
        return r;
    }
}
