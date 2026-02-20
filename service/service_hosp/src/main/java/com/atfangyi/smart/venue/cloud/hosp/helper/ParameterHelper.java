package com.atfangyi.smart.venue.cloud.hosp.helper;

/*
 * @Author:  方毅
 * @date:  2025/9/14 22:23
 */

import java.util.HashMap;
import java.util.Map;

public class ParameterHelper {

    public static Map<String, Object> getParamMap(Map<String, String[]> paramMap) {
        HashMap<String, Object> map = new HashMap<>();
        paramMap.entrySet().forEach(stringEntry -> {
            map.put(stringEntry.getKey(), stringEntry.getValue()[0]);
        });
        return map;
    }
}
