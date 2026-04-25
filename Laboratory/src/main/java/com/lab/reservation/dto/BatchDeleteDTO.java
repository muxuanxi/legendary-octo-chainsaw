package com.lab.reservation.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 批量删除DTO
 * 
 * @author System
 */
public class BatchDeleteDTO {

    @NotEmpty(message = "ID列表不能为空")
    private List<Long> ids;

    public BatchDeleteDTO() {
    }

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }
}

