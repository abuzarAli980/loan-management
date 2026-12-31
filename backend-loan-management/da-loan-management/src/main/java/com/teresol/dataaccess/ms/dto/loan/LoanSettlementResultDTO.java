package com.teresol.dataaccess.ms.dto.loan;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoanSettlementResultDTO {

    @JsonProperty("loan_no")
    private String loanNo;

    @JsonProperty("loan_year")
    private Short loanYear;

    @JsonProperty("status")
    private String status;

    @JsonProperty("voucher_no")
    private String voucherNo;

    @JsonProperty("voucher_year")
    private Integer voucherYear;

    @JsonProperty("reason")
    private String reason;

    public String getLoanNo() {
        return loanNo;
    }

    public void setLoanNo(String loanNo) {
        this.loanNo = loanNo;
    }

    public Short getLoanYear() {
        return loanYear;
    }

    public void setLoanYear(Short loanYear) {
        this.loanYear = loanYear;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
