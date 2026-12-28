package com.teresol.dataaccess.ms.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LimitAssignResponseDTO {

    private BigDecimal limitAmount;
    private BigDecimal utilizedLimit;
    private BigDecimal outstandingLimit;
    private String message;
    private String errorMessage;
    private boolean mBoolean;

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

    public static LimitAssignResponseDTO error(String errorMessage) {
        LimitAssignResponseDTO dto = new LimitAssignResponseDTO();
        dto.setErrorMessage(errorMessage);
        dto.setmBoolean(true);
        return dto;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean ismBoolean() {
        return mBoolean;
    }

    public void setmBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }
}