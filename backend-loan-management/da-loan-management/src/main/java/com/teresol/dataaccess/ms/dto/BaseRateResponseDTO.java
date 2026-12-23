package com.teresol.dataaccess.ms.dto;

import java.math.BigDecimal;

public class BaseRateResponseDTO {

    private String baseType;

    private BigDecimal rateValue;

    public String getBaseType() {
        return baseType;
    }

    public void setBaseType(String baseType) {
        this.baseType = baseType;
    }

    public BigDecimal getRateValue() {
        return rateValue;
    }

    public void setRateValue(BigDecimal rateValue) {
        this.rateValue = rateValue;
    }
}