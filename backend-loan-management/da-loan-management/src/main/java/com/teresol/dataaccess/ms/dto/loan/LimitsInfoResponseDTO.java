package com.teresol.dataaccess.ms.dto.loan;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LimitsInfoResponseDTO {

    private BigDecimal limitAmount;
    private BigDecimal outstandingLimit;
    private BigDecimal utilizedLimit;
    private String errorMessage;
    private boolean mBoolean;

    public static LimitsInfoResponseDTO error(String errorMessage) {
        LimitsInfoResponseDTO dto = new LimitsInfoResponseDTO();
        dto.setErrorMessage(errorMessage);
        dto.setmBoolean(true);
        return dto;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public BigDecimal getOutstandingLimit() {
        return outstandingLimit;
    }

    public void setOutstandingLimit(BigDecimal outstandingLimit) {
        this.outstandingLimit = outstandingLimit;
    }

    public BigDecimal getUtilizedLimit() {
        return utilizedLimit;
    }

    public void setUtilizedLimit(BigDecimal utilizedLimit) {
        this.utilizedLimit = utilizedLimit;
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
}
