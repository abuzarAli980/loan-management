package com.teresol.dataaccess.ms.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LimitAssignResponseDTO {

    private BigDecimal limitAmount;
    private BigDecimal utilizedLimit;
    private BigDecimal outstandingLimit;
    private String message;

    public LimitAssignResponseDTO() {
    }

    public LimitAssignResponseDTO(String message) {
        this.message = message;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public BigDecimal getUtilizedLimit() {
        return utilizedLimit;
    }

    public void setUtilizedLimit(BigDecimal utilizedLimit) {
        this.utilizedLimit = utilizedLimit;
    }

    public BigDecimal getOutstandingLimit() {
        return outstandingLimit;
    }

    public void setOutstandingLimit(BigDecimal outstandingLimit) {
        this.outstandingLimit = outstandingLimit;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}