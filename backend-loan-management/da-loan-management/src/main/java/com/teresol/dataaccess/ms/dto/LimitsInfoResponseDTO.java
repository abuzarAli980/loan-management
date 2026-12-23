package com.teresol.dataaccess.ms.dto;

import java.math.BigDecimal;

public class LimitsInfoResponseDTO {

    private BigDecimal limitAmount;

    private BigDecimal outstandingLimit;

    private BigDecimal utilizedLimit;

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
}