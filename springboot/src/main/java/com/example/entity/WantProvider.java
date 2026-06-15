package com.example.entity;

import java.time.LocalDateTime;

public class WantProvider {
    private Integer id;
    private Integer wantId;
    private Integer providerUserId;
    private String description;
    private Integer status; // 0-请求中 1-已接受 2-已拒绝
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 非数据库字段 - 提供者信息
    private String providerName;
    private String providerAvatar;
    private String providerPhone;
    private String providerSchool;

    // 非数据库字段 - 求购方信息
    private String wantUserName;
    private String wantUserAvatar;
    private String wantUserPhone;
    private String wantUserSchool;
    private String wantDescription;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getWantId() {
        return wantId;
    }

    public void setWantId(Integer wantId) {
        this.wantId = wantId;
    }

    public Integer getProviderUserId() {
        return providerUserId;
    }

    public void setProviderUserId(Integer providerUserId) {
        this.providerUserId = providerUserId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getProviderAvatar() {
        return providerAvatar;
    }

    public void setProviderAvatar(String providerAvatar) {
        this.providerAvatar = providerAvatar;
    }

    public String getProviderPhone() {
        return providerPhone;
    }

    public void setProviderPhone(String providerPhone) {
        this.providerPhone = providerPhone;
    }

    public String getProviderSchool() {
        return providerSchool;
    }

    public void setProviderSchool(String providerSchool) {
        this.providerSchool = providerSchool;
    }

    public String getWantUserName() {
        return wantUserName;
    }

    public void setWantUserName(String wantUserName) {
        this.wantUserName = wantUserName;
    }

    public String getWantUserAvatar() {
        return wantUserAvatar;
    }

    public void setWantUserAvatar(String wantUserAvatar) {
        this.wantUserAvatar = wantUserAvatar;
    }

    public String getWantUserPhone() {
        return wantUserPhone;
    }

    public void setWantUserPhone(String wantUserPhone) {
        this.wantUserPhone = wantUserPhone;
    }

    public String getWantUserSchool() {
        return wantUserSchool;
    }

    public void setWantUserSchool(String wantUserSchool) {
        this.wantUserSchool = wantUserSchool;
    }

    public String getWantDescription() {
        return wantDescription;
    }

    public void setWantDescription(String wantDescription) {
        this.wantDescription = wantDescription;
    }
}
