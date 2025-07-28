package com.cmp.entity;

import java.math.BigDecimal;
import java.util.Date;
public class Goods {
    private Integer id;
    private String title;
    private String description;
    private BigDecimal price;
    private String images;
    private Integer categoryId;
    private Integer sellerId;
    private Integer status;
    private Integer viewCount;
    private Date createdAt;
    private Date updatedAt;

    // 构造方法
    public Goods() {
    }

    public Goods(String title, String description, BigDecimal price, String images,
                 Integer categoryId, Integer sellerId, Integer status, Integer viewCount) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.images = images;
        this.categoryId = categoryId;
        this.sellerId = sellerId;
        this.status = status;
        this.viewCount = viewCount;
    }

    // Getter和Setter方法
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getSellerId() {
        return sellerId;
    }

    public void setSellerId(Integer sellerId) {
        this.sellerId = sellerId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}