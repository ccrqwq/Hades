package com.example.entity;

import java.time.LocalDateTime;
import java.util.List;

public class Want {
    private Integer id;
    private Integer userId;
    private String description;
    private Integer status; // 0-发布中 1-已完成
    private Integer acceptedProviderId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 非数据库字段
    private String userName;
    private String userAvatar;
    private String userPhone;
    private String userSchool;
    private Integer providerCount;
    private List<WantProvider> providers;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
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

    public Integer getAcceptedProviderId() {
        return acceptedProviderId;
    }

    public void setAcceptedProviderId(Integer acceptedProviderId) {
        this.acceptedProviderId = acceptedProviderId;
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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public String getUserSchool() {
        return userSchool;
    }

    public void setUserSchool(String userSchool) {
        this.userSchool = userSchool;
    }

    public Integer getProviderCount() {
        return providerCount;
    }

    public void setProviderCount(Integer providerCount) {
        this.providerCount = providerCount;
    }

    public List<WantProvider> getProviders() {
        return providers;
    }

    public void setProviders(List<WantProvider> providers) {
        this.providers = providers;
    }
}
