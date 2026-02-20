package com.atfangyi.smart.venue.cloud.user.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.atfangyi.smart.venue.cloud.ServiceCmnFeign;
import com.atfangyi.smart.venue.cloud.constant.RedisConstant;
import com.atfangyi.smart.venue.cloud.exception.ServiceException;
import com.atfangyi.smart.venue.cloud.exception.YyghlException;
import com.atfangyi.smart.venue.cloud.model.acl.UserRole;
import com.atfangyi.smart.venue.cloud.model.user.Patient;
import com.atfangyi.smart.venue.cloud.model.user.UserInfo;
import com.atfangyi.smart.venue.cloud.result.ResultEnum;
import com.atfangyi.smart.venue.cloud.user.config.AuthContextHolder;
import com.atfangyi.smart.venue.cloud.user.config.WxLoginParameters;
import com.atfangyi.smart.venue.cloud.user.mapper.PatientMapper;
import com.atfangyi.smart.venue.cloud.user.mapper.UserInfoMapper;
import com.atfangyi.smart.venue.cloud.user.service.UserInfoService;
import com.atfangyi.smart.venue.cloud.user.utils.HttpClientUtils;
import com.atfangyi.smart.venue.cloud.util.JwtHelper;
import com.atfangyi.smart.venue.cloud.vo.user.LoginVo;
import com.atfangyi.smart.venue.cloud.vo.user.UserAuthVo;
import com.atfangyi.smart.venue.cloud.vo.user.UserInfoQueryVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author 方毅
 * @since 2025-09-22 13:45:32
 */
@Service
@Slf4j
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {

    @Autowired
    private UserInfoMapper userInfoMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private WxLoginParameters wxLoginParameters;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private ServiceCmnFeign serviceCmnFeign;


    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public Map<String, Object> login(LoginVo loginVo) {
        if (loginVo == null) {
            log.error("数据出现异常{}", loginVo);
            throw new YyghlException(500, "数据异常");
        }
        UserInfo userInfo;
        HashMap<String, Object> map = new HashMap<>();
        Object codeObj = redisTemplate.opsForValue().get(RedisConstant.REDIS_CONSTANT + loginVo.getPhone());
        String code = codeObj == null ? null : codeObj.toString();
        if (StringUtils.isEmpty(code)) {
            throw new YyghlException(501, "请先发送验证码");
        }
        if (!code.equals(loginVo.getCode())) {
            log.error("code:{},loginVo.getCode:{}", code, loginVo.getCode());
            throw new YyghlException(502, "验证码不正确");
        }
        UserInfo info = userInfoMapper.selectOne(Wrappers.lambdaQuery(UserInfo.class).eq(UserInfo::getPhone, loginVo.getPhone()));
        if (info != null) {
            if (info.getStatus() == 0) {
                throw new ServiceException(500, "账号被锁定");
            }
        }

        String username = "";
        //判断当前是否为某一微信用户绑定手机号
        if (!StringUtils.isEmpty(loginVo.getOpenid())) {
            /**
             * 查询出该微信用户
             */
            userInfo = userInfoMapper.selectOne(Wrappers.lambdaQuery(UserInfo.class).eq(UserInfo::getOpenid, loginVo.getOpenid()));
            if (info != null) {
                throw new YyghlException(501, "改手机号已被绑定,请更换手机号再次绑定");
            }
            if (StringUtils.isEmpty(userInfo.getPhone())) {
                userInfo.setPhone(loginVo.getPhone());
                userInfoMapper.updateById(userInfo);
            }
        } else {
            LambdaQueryWrapper<UserInfo> userInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
            userInfoLambdaQueryWrapper.eq(UserInfo::getPhone, loginVo.getPhone());
            userInfo = userInfoMapper.selectOne(userInfoLambdaQueryWrapper);
            if (userInfo == null) {
                //自动注册
                userInfo = new UserInfo();
                userInfo.setPhone(loginVo.getPhone());
                username = loginVo.getPhone();
                userInfoMapper.insert(userInfo);
            }
        }
        if (!StringUtils.isEmpty(userInfo.getPhone())) {
            username = userInfo.getPhone();
        }
        if (!StringUtils.isEmpty(userInfo.getName())) {
            username = userInfo.getName();
        }
        if (!StringUtils.isEmpty(userInfo.getNickName())) {
            username = userInfo.getNickName();
        }
        redisTemplate.delete(RedisConstant.REDIS_CONSTANT + loginVo.getPhone());
        map.put("username", username);
        map.put("token", JwtHelper.createToken(userInfo.getId(), username));
        return map;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public Map<String, Object> callback(String code, String state) {
        //通过code获取access_token
        //https://api.weixin.qq.com/sns/oauth2/access_token?appid=APPID&secret=SECRET&code=CODE&grant_type=authorization_code
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("https://api.weixin.qq.com/sns/oauth2/access_token").append("?appid=%s").append("&secret=%s")
                .append("&code=%s").append("&grant_type=%s");
        String format = String.format(stringBuilder.toString(),
                wxLoginParameters.getAppId(), wxLoginParameters.getAppSecret(), code, "authorization_code");
        try {
            JSONObject jsonObject = JSONObject.parseObject(HttpClientUtils.get(format));
            String accessToken = jsonObject.get("access_token").toString();
            String openid = jsonObject.get("openid").toString();
            //http请求方式: GET
            //https://api.weixin.qq.com/sns/userinfo?access_token=ACCESS_TOKEN&openid=OPENID
            StringBuilder builder = new StringBuilder();
            builder.append("https://api.weixin.qq.com/sns/userinfo").append("?access_token=%s").append("&openid=%s").toString();
            JSONObject jsonObject1 = JSONObject.parseObject(HttpClientUtils.get(String.format(builder.toString(), accessToken, openid)));
            String nickname = jsonObject1.get("nickname").toString();
            UserInfo userInfo = userInfoMapper.selectOne(Wrappers.lambdaQuery(UserInfo.class).eq(UserInfo::getOpenid, jsonObject1.get("openid").toString()));
            HashMap<String, Object> map = new HashMap<>();
            if (userInfo == null) {
                userInfo = new UserInfo();
                userInfo.setNickName(nickname);
                userInfo.setOpenid(openid);
                userInfoMapper.insert(userInfo);
            } else {
                if (userInfo.getStatus() == 0) {
                    throw new YyghlException(500, "用户被锁定");
                }
                if (!StringUtils.isEmpty(userInfo.getPhone())) {
                    openid = "";
                }
            }
            String name = "";
            if (!StringUtils.isEmpty(userInfo.getPhone())) {
                name = userInfo.getPhone();
            }
            if (!StringUtils.isEmpty(userInfo.getName())) {
                name = userInfo.getName();
            }
            if (!StringUtils.isEmpty(userInfo.getNickName())) {
                name = userInfo.getNickName();
            }
            map.put("name", name);
            map.put("openid", openid);
            map.put("token", JwtHelper.createToken(userInfo.getId(), name));
            return map;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public UserInfo getUserInfo(String token) {
        UserInfo userInfo = userInfoMapper.selectById(JwtHelper.getUserId(token));
        if (userInfo == null) {
            log.error("数据异常{}", userInfo);
            throw new YyghlException(501, "数据异常");
        }
        userInfo.getParam().put("authStatusString", AuthContextHolder.authContextHolderEnum(userInfo.getAuthStatus()).getStatus());
        return userInfo;

    }

    @Override
    public void saveUserAuth(UserAuthVo userAuthVo, String token) {
        UserInfo userInfo = new UserInfo();
        BeanUtils.copyProperties(userAuthVo, userInfo);
        userInfo.setId(JwtHelper.getUserId(token));
        userInfo.setAuthStatus(1);
        if (userInfoMapper.updateById(userInfo) < 0) {
            log.error("认证失败{Auth failed}");
            throw new YyghlException(501, "认证失败");
        }
    }

    @Override
    public Map<String, Object> queryPageList(Long page, Long limit, UserInfoQueryVo userInfoQueryVo) {
        LambdaQueryWrapper<UserInfo> userInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        HashMap<String, Object> map = new HashMap<>();
        if (userInfoQueryVo != null) {
            userInfoLambdaQueryWrapper.like(StringUtils.isNotBlank(userInfoQueryVo.getKeyword()), UserInfo::getName, userInfoQueryVo.getKeyword())
                    .or().like(StringUtils.isNotBlank(userInfoQueryVo.getKeyword()), UserInfo::getPhone, userInfoQueryVo.getKeyword());
            userInfoLambdaQueryWrapper.ge(StringUtils.isNotBlank(userInfoQueryVo.getCreateTimeBegin()), UserInfo::getCreateTime, userInfoQueryVo.getCreateTimeBegin());
            userInfoLambdaQueryWrapper.le(StringUtils.isNotBlank(userInfoQueryVo.getCreateTimeEnd()), UserInfo::getCreateTime, userInfoQueryVo.getCreateTimeEnd());
        }
        Page<UserInfo> userInfoPage = userInfoMapper.selectPage(new Page<>(page, limit), userInfoLambdaQueryWrapper);
        userInfoPage.getRecords().stream().map(userInfo -> {
            userInfo.getParam().put("statusString", userInfo.getStatus() == 0 ? "锁定" : "正常");
            userInfo.getParam().put("authStatusString", AuthContextHolder.authContextHolderEnum(userInfo.getAuthStatus()).getStatus());
            return userInfo;
        }).collect(Collectors.toList());
        map.put("records", userInfoPage.getRecords());
        map.put("total", userInfoPage.getTotal());
        return map;
    }

    @Override
    public Map<String, Object> showDetail(Long id) {
        /**
         * userInfo
         * patientList
         */
        Map<String, Object> map = new HashMap<>();
        UserInfo userInfo = userInfoMapper.selectById(id);
        if (userInfo == null) {
            log.error("数据出现异常{}", userInfo);
            throw new YyghlException(500, "数据出现异常");
        }

        LambdaQueryWrapper<Patient> patientLambdaQueryWrapper = new LambdaQueryWrapper<>();
        patientLambdaQueryWrapper.eq(Patient::getUserId, userInfo.getId());
        map.put("userInfo", userInfo);
        map.put("patientList", patientMapper.selectList(patientLambdaQueryWrapper).stream().peek(patient -> {
            patient.getParam().put("certificatesTypeString", serviceCmnFeign.queryDictValue(patient.getCertificatesType()));
            patient.getParam().put("fullAddress", serviceCmnFeign.queryDictValue(patient.getProvinceCode()) + serviceCmnFeign.queryDictValue(patient.getCityCode()) + serviceCmnFeign.queryDictValue(patient.getDistrictCode()));
        }));
        return map;
    }

    @Override
    public void approval(Long id, Integer status) {
        UserInfo userInfo = userInfoMapper.selectById(id);
        if (userInfo == null) {
            log.error("数据出现异常{}", userInfo);
            throw new YyghlException(500, "数据出现异常");
        }
        userInfo.setAuthStatus(status);
        userInfoMapper.updateById(userInfo);
    }

    @Override
    public Map<String, Object> getAuthPageList(Long page, Long limit, UserInfoQueryVo userInfoQueryVo) {
        LambdaQueryWrapper<UserInfo> userInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        HashMap<String, Object> map = new HashMap<>();
        userInfoLambdaQueryWrapper.eq(UserInfo::getAuthStatus, 1);
        if (userInfoQueryVo != null) {
            userInfoLambdaQueryWrapper.like(StringUtils.isNotBlank(userInfoQueryVo.getKeyword()), UserInfo::getName, userInfoQueryVo.getKeyword())
                    .or().like(StringUtils.isNotBlank(userInfoQueryVo.getKeyword()), UserInfo::getPhone, userInfoQueryVo.getKeyword());
            userInfoLambdaQueryWrapper.ge(StringUtils.isNotBlank(userInfoQueryVo.getCreateTimeBegin()), UserInfo::getCreateTime, userInfoQueryVo.getCreateTimeBegin());
            userInfoLambdaQueryWrapper.le(StringUtils.isNotBlank(userInfoQueryVo.getCreateTimeEnd()), UserInfo::getCreateTime, userInfoQueryVo.getCreateTimeEnd());
        }
        Page<UserInfo> userInfoPage = userInfoMapper.selectPage(new Page<>(page, limit), userInfoLambdaQueryWrapper);
        userInfoPage.getRecords().stream().map(userInfo -> {
            userInfo.getParam().put("statusString", userInfo.getStatus() == 0 ? "锁定" : "正常");
            userInfo.getParam().put("authStatusString", AuthContextHolder.authContextHolderEnum(userInfo.getAuthStatus()).getStatus());
            return userInfo;
        }).collect(Collectors.toList());
        map.put("records", userInfoPage.getRecords());
        map.put("total", userInfoPage.getTotal());
        return map;
    }

}
