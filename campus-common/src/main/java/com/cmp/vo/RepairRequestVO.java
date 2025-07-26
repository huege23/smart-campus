package com.cmp.vo;

import java.util.List;

// 对应前端提交的 JSON 结构
public class RepairRequestVO {
    private Integer campus;
    private String locationDesc;
    private Integer typeId;
    private String description;
    private String contactName;
    private String contactPhone;
    private List<String> imageUrls;
    // 业务层自动填充
    private Integer userId;

    // --- getters & setters ---
    public Integer getCampus() { return campus; }
    public void setCampus(Integer campus) { this.campus = campus; }

    public String getLocationDesc() { return locationDesc; }
    public void setLocationDesc(String locationDesc) { this.locationDesc = locationDesc; }

    public Integer getTypeId() { return typeId; }
    public void setTypeId(Integer typeId) { this.typeId = typeId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
}
