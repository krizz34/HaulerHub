package com.haulerhub.booking.dto;

import jakarta.validation.constraints.Size;

public class StatusUpdateRequest {

    @Size(max = 500)
    private String remarks;

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
