package com.teresol.dataaccess.ms.dto.authorize;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.teresol.dataaccess.ms.util.Table;
import com.teresol.dataaccess.ms.util.ResponseParam;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LoanInfoResDto {
    
    @Table(column = "loan_no")
    private String loanNo;

    @Table(column = "loan_year")
    private String loanYear;

    @Table(column = "limit_amount")
    private BigDecimal limitAmount;

    @Table(column = "outstanding_amount")
    private BigDecimal outstandingAmount;

    @Table(column = "grant_date")
    private LocalDate grantDate;

    @Table(column = "deal_amount")
    private BigDecimal dealAmount;

    @Table(column = "document_ref_no")
    private String documentRefNo;

    @Table(column = "remarks")
    private String remarks;

    @Table(column = "accrual_markup")
    private BigDecimal accrualMarkup;

    @Table(column = "no_of_days")
    private Integer noOfDays;

    @Table(column = "maturity_date")
    private LocalDate maturityDate;
    
    @Table(column = "base_type")
    private String baseType;
    
    @Table(column = "rate_value")
    private BigDecimal rateValue;

    @Table(column = "spread_rate")
    private BigDecimal spreadRate;
    
    @Table(column = "applicable_rate")
    private BigDecimal applicableRate;

    @Table(column = "profit_amount")
    private BigDecimal profitAmount;
    
    @Table(column = "receivable_amount")
    private BigDecimal receivableAmount;

    private String errorMessage;

    @ResponseParam(name = "mBoolean")
    private boolean mBoolean;

    public String getLoanNo() {
        return loanNo;
    }

    public void setLoanNo(String loanNo) {
        this.loanNo = loanNo;
    }

    public String getLoanYear() {
        return loanYear;
    }

    public void setLoanYear(String loanYear) {
        this.loanYear = loanYear;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public BigDecimal getOutstandingAmount() {
        return outstandingAmount;
    }

    public void setOutstandingAmount(BigDecimal outstandingAmount) {
        this.outstandingAmount = outstandingAmount;
    }

    public LocalDate getGrantDate() {
        return grantDate;
    }

    public void setGrantDate(LocalDate grantDate) {
        this.grantDate = grantDate;
    }

    public BigDecimal getDealAmount() {
        return dealAmount;
    }

    public void setDealAmount(BigDecimal dealAmount) {
        this.dealAmount = dealAmount;
    }

    public String getDocumentRefNo() {
        return documentRefNo;
    }

    public void setDocumentRefNo(String documentRefNo) {
        this.documentRefNo = documentRefNo;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public BigDecimal getAccrualMarkup() {
        return accrualMarkup;
    }

    public void setAccrualMarkup(BigDecimal accrualMarkup) {
        this.accrualMarkup = accrualMarkup;
    }

    public Integer getNoOfDays() {
        return noOfDays;
    }

    public void setNoOfDays(Integer noOfDays) {
        this.noOfDays = noOfDays;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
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

    public BigDecimal getSpreadRate() {
        return spreadRate;
    }

    public void setSpreadRate(BigDecimal spreadRate) {
        this.spreadRate = spreadRate;
    }

    public BigDecimal getApplicableRate() {
        return applicableRate;
    }

    public void setApplicableRate(BigDecimal applicableRate) {
        this.applicableRate = applicableRate;
    }

    public BigDecimal getProfitAmount() {
        return profitAmount;
    }

    public void setProfitAmount(BigDecimal profitAmount) {
        this.profitAmount = profitAmount;
    }

    public BigDecimal getReceivableAmount() {
        return receivableAmount;
    }

    public void setReceivableAmount(BigDecimal receivableAmount) {
        this.receivableAmount = receivableAmount;
    }
    
    public String getErrorMessage() { 
        return errorMessage; 
    }

    public void setErrorMessage(String errorMessage) { 
        this.errorMessage = errorMessage; 
    }

    @JsonProperty("mBoolean")
    public boolean isMBoolean() {
        return mBoolean;
    }

    public void setMBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }

}

