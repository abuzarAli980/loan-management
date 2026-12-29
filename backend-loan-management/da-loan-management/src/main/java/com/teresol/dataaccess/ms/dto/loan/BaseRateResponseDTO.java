package com.teresol.dataaccess.ms.dto.loan;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseRateResponseDTO {

    private String baseType;
    private BigDecimal rateValue;
    private String errorMessage;
    private boolean mBoolean;

    public static BaseRateResponseDTO error(String errorMessage) {
        BaseRateResponseDTO dto = new BaseRateResponseDTO();
        dto.setErrorMessage(errorMessage);
        dto.setmBoolean(true);
        return dto;
    }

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