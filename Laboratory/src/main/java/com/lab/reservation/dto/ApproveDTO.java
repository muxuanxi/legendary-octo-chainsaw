package com.lab.reservation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 审批DTO
 * 
 * @author System
 */
public class ApproveDTO {

    @NotNull(message = "审批状态不能为空")
    private Integer status; // 1-通过，2-拒绝

    @Size(max = 500, message = "审批备注长度不能超过500个字符")
    private String remark;

    // Getters and Setters
    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}

