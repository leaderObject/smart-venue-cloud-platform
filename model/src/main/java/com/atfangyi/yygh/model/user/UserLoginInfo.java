package com.atfangyi.smart.venue.cloud.model.user;

/*
 * @Author:  方毅
 * @date:  2025/11/14 22:16
 */

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@ApiModel(description = "用户登录信息")
@TableName("user_login_info")
public class UserLoginInfo {

    @ApiModelProperty(value = "用户ID")
    @TableId(value = "user_id")
    private Integer userId;

    @TableField(value = "username")
    @ApiModelProperty(value = "用户名")
    private String username;


    @TableField(value = "password")
    @ApiModelProperty(value = "用户密码")
    private String password;


    @ApiModelProperty(value = "邮箱地址")
    @TableField(value = "email")
    private String email;

    @ApiModelProperty(value = "手机号码")
    @TableField(value = "phone")
    private String phone;

    @ApiModelProperty(value = "用户全名")
    @TableField(value = "full_name")
    private String fullName;

    @ApiModelProperty(value = "最后登录时间")
    @TableField(value = "last_login")
    private Date lastLogin;

    @ApiModelProperty(value = "登录次数")
    @TableField(value = "login_count")
    private Integer loginCount;

    @ApiModelProperty(value = "账户状态")
    @TableField(value = "account_status")
    private String accountStatus;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "created_at")
    private Date createdAt;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "updated_at")
    private Date updatedAt;

    @ApiModelProperty(value = "连续登录失败次数")
    @TableField(value = "failed_login_attempts")
    private Integer failedLoginAttempts;

    @ApiModelProperty(value = "最后登录失败时间")
    @TableField(value = "last_failed_login")
    private Date lastFailedLogin;

    @ApiModelProperty(value = "密码最后修改时间")
    @TableField(value = "password_changed_at")
    private Date passwordChangedAt;

    @ApiModelProperty(value = "是否启用双因素认证")
    @TableField(value = "two_factor_enabled")
    private Boolean twoFactorEnabled;

    @ApiModelProperty(value = "最后登录IP地址")
    @TableField(value = "ip_address")
    private String ipAddress;

    @ApiModelProperty(value = "最后登录设备信息")
    @TableField(value = "user_agent")
    private String userAgent;

}
