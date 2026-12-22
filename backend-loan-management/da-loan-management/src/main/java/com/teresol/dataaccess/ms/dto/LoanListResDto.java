package com.teresol.dataaccess.ms.dto;

import com.teresol.dataaccess.ms.util.Table;

public class LoanListResDto {
    @Table(column = "loan_no")
    private Integer loanNo;

    @Table(column = "loan_year")
    private Integer loanYear;

    @Table(column = "account_title")
    private String accountTitle;

    @Table(column = "account_type")
    private Integer accountType;

    @Table(column = "customer_no")
    private Integer customerNo;

    @Table(column = "run_number")
    private Integer runNumber;

    @Table(column = "check_digit")
    private Integer checkDigit;

    @Table(column = "currency")
    private String currency;

    @Table(column = "deal_amount")
    private String dealAmount;

    @Table(column = "auth_status")
    private String authStatus;

    private String errorMessage;

    public Integer getLoanNo() {
        return loanNo;
    }

    public void setLoanNo(Integer loanNo) {
        this.loanNo = loanNo;
    }

    public Integer getLoanYear() {
        return loanYear;
    }

    public void setLoanYear(Integer loanYear) {
        this.loanYear = loanYear;
    }

    public String getAccountTitle() {
        return accountTitle;
    }

    public void setAccountTitle(String accountTitle) {
        this.accountTitle = accountTitle;
    }

    public Integer getAccountType() {
        return accountType;
    }

    public void setAccountType(Integer accountType) {
        this.accountType = accountType;
    }

    public Integer getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(Integer customerNo) {
        this.customerNo = customerNo;
    }

    public Integer getRunNumber() {
        return runNumber;
    }

    public void setRunNumber(Integer runNumber) {
        this.runNumber = runNumber;
    }

    public Integer getCheckDigit() {
        return checkDigit;
    }

    public void setCheckDigit(Integer checkDigit) {
        this.checkDigit = checkDigit;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDealAmount() {
        return dealAmount;
    }

    public void setDealAmount(String dealAmount) {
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

}

