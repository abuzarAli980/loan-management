package com.teresol.dataaccess.ms.dto.authorize;

import java.math.BigDecimal;

import com.teresol.dataaccess.ms.util.Table;
import com.teresol.dataaccess.ms.util.ResponseParam;
import com.fasterxml.jackson.annotation.JsonProperty;

public class LoanListResDto {
    @Table(column = "loan_no")
    private String loanNo;

    @Table(column = "loan_year")
    private String loanYear;

    @Table(column = "branch_code")
    private String branchCode;

    @Table(column = "account_title")
    private String accountTitle;

    @Table(column = "account_type")
    private String accountType;

    @Table(column = "customer_no")
    private String customerNo;

    @Table(column = "run_number")
    private String runNumber;

    @Table(column = "check_digit")
    private String checkDigit;

    @Table(column = "currency")
    private String currency;

    @Table(column = "deal_amount")
    private BigDecimal dealAmount;

    @Table(column = "auth_status")
    private String authStatus;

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

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public String getAccountTitle() {
        return accountTitle;
    }

    public void setAccountTitle(String accountTitle) {
        this.accountTitle = accountTitle;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }

    public String getRunNumber() {
        return runNumber;
    }

    public void setRunNumber(String runNumber) {
        this.runNumber = runNumber;
    }

    public String getCheckDigit() {
        return checkDigit;
    }

    public void setCheckDigit(String checkDigit) {
        this.checkDigit = checkDigit;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getDealAmount() {
        return dealAmount;
    }

    public void setDealAmount(BigDecimal dealAmount) {
        this.dealAmount = dealAmount;
    }

    public String getAuthStatus() {
        return authStatus;
    }

    public void setAuthStatus(String authStatus) {
        this.authStatus = authStatus;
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

