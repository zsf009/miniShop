package com.example.demo.model.dto;

/**
 * 保存摊位信息的入参，对应 PUT /api/owners/{ownerId}/stall 的请求体。
 * 两项都必填，长度限制按去首尾空格后的字符数计算，校验在 Service 层。
 */
public class StallSaveRequest {

    private String stallName;
    private String mainBusiness;

    public StallSaveRequest() {
    }

    public String getStallName() {
        return stallName;
    }

    public void setStallName(String stallName) {
        this.stallName = stallName;
    }

    public String getMainBusiness() {
        return mainBusiness;
    }

    public void setMainBusiness(String mainBusiness) {
        this.mainBusiness = mainBusiness;
    }
}
