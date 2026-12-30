package com.teresol.dataaccess.ms.dto.account;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LimitAssignResponseDTO {

    private BigDecimal limitAmount;
    private BigDecimal utilizedLimit;
    private BigDecimal outstandingLimit;
    private String errorMessage;
    private boolean mBoolean;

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

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @JsonProperty("mBoolean")
    public boolean ismBoolean() {
        return mBoolean;
    }

    public void setmBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }

    public static LimitAssignResponseDTO error(String errorMessage) {
        LimitAssignResponseDTO dto = new LimitAssignResponseDTO();
        dto.setErrorMessage(errorMessage);
        dto.setmBoolean(true);
        return dto;
    }
}
