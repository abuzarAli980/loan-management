package com.teresol.dataaccess.ms.dto.authorize;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

public class VoucherEntryResDto {

    @JsonProperty("tran_code")
    private String tranCode;
    @JsonProperty("voucher_no")
    private String voucherNo;
    @JsonProperty("voucher_year")
    private Integer voucherYear;
    @JsonProperty("tran_no")
    private Integer tranNo;
    @JsonProperty("account_type")
    private String accountType;
    @JsonProperty("customer_no")
    private String customerNo;
    @JsonProperty("run_number")
    private String runNumber;
    @JsonProperty("check_digit")
    private String checkDigit;
    @JsonProperty("account_title")
    private String accountTitle;
    @JsonProperty("gl_iden")
    private String glIden;
    @JsonProperty("gl_main_head")
    private String glMainHead;
    @JsonProperty("gl_sub_head_1")
    private String glSubHead1;
    @JsonProperty("gl_sub_head_2")
    private String glSubHead2;
    @JsonProperty("gl_run_number")
    private String glRunNumber;
    @JsonProperty("gl_check_digit")
    private String glCheckDigit;
    @JsonProperty("gl_title")
    private String glTitle;
    @JsonProperty("currency")
    private String currency;
    @JsonProperty("deal_amount")
    private BigDecimal dealAmount;

    public String getTranCode() {
        return tranCode;
    }

    public void setTranCode(String tranCode) {
        this.tranCode = tranCode;
    }

    public String getVoucherNo() {
        return voucherNo;
    }

    public void setVoucherNo(String voucherNo) {
        this.voucherNo = voucherNo;
    }

    public Integer getVoucherYear() {
        return voucherYear;
    }

    public void setVoucherYear(Integer voucherYear) {
        this.voucherYear = voucherYear;
    }

    public Integer getTranNo() {
        return tranNo;
    }

    public void setTranNo(Integer tranNo) {
        this.tranNo = tranNo;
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

    public String getAccountTitle() {
        return accountTitle;
    }

    public void setAccountTitle(String accountTitle) {
        this.accountTitle = accountTitle;
    }

    public String getGlIden() {
        return glIden;
    }

    public void setGlIden(String glIden) {
        this.glIden = glIden;
    }

    public String getGlMainHead() {
        return glMainHead;
    }

    public void setGlMainHead(String glMainHead) {
        this.glMainHead = glMainHead;
    }

    public String getGlSubHead1() {
        return glSubHead1;
    }

    public void setGlSubHead1(String glSubHead1) {
        this.glSubHead1 = glSubHead1;
    }

    public String getGlSubHead2() {
        return glSubHead2;
    }

    public void setGlSubHead2(String glSubHead2) {
        this.glSubHead2 = glSubHead2;
    }

    public String getGlRunNumber() {
        return glRunNumber;
    }

    public void setGlRunNumber(String glRunNumber) {
        this.glRunNumber = glRunNumber;
    }

    public String getGlCheckDigit() {
        return glCheckDigit;
    }

    public void setGlCheckDigit(String glCheckDigit) {
        this.glCheckDigit = glCheckDigit;
    }

    public String getGlTitle() {
        return glTitle;
    }

    public void setGlTitle(String glTitle) {
        this.glTitle = glTitle;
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
}
