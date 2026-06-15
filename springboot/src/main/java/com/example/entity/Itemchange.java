package com.example.entity;

import java.util.Map;

public class Itemchange {
    private Integer id;
    private String class2;
    private String title2;
    private String description;
    private Integer price;
    private String newold;
    private String location;
    private String phone;
    private Integer sellerId;
    private Integer buyerId;
    private String pickupCode;
    private Integer transactionStatus;
    private Map<String, Object> buyerInfo;

    public Map<String, Object> getBuyerInfo() {
        return buyerInfo;
    }

    public void setBuyerInfo(Map<String, Object> buyerInfo) {
        this.buyerInfo = buyerInfo;
    }

    public Integer getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(Integer transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public String getPickupCode() {
        return pickupCode;
    }

    public void setPickupCode(String pickupCode) {
        this.pickupCode = pickupCode;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    @Override
    public String toString() {
        return "Itemchange{" +
                "id=" + id +
                ", class2='" + class2 + '\'' +
                ", title2='" + title2 + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", newold='" + newold + '\'' +
                ", location='" + location + '\'' +
                ", phone='" + phone + '\'' +
                ", image='" + image + '\'' +
                ", sellerId=" + sellerId +
                ", buyerId=" + buyerId +
                '}';
    }

    private String image;

    public Integer getSellerId() {
        return sellerId;
    }

    public void setSellerId(Integer sellerId) {
        this.sellerId = sellerId;
    }

    public Integer getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Integer buyerId) {
        this.buyerId = buyerId;
    }

    public String getClass2() {
        return class2;
    }
    public void setClass2(String class2) {
        this.class2 = class2;
    }
    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getTitle2() {
        return title2;
    }
    public void setTitle2(String title2) {
        this.title2 = title2;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public Integer getPrice() {
        return price;
    }
    public void setPrice(Integer price) {
        this.price = price;
    }
    public String getNewold() {
        return newold;
    }
    public void setNewold(String newold) {
        this.newold = newold;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
}
