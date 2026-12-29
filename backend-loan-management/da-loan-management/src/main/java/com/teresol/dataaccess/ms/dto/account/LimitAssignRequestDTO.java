package com.teresol.dataaccess.ms.dto.account;

import jakarta.ws.rs.QueryParam;

public class LimitAssignRequestDTO {

    @QueryParam("branchCode")
    private String branchCode;

    @QueryParam("accountType")
    private String accountType;

    @QueryParam("customerNo")
    private String customerNo;

    @QueryParam("runNumber")
    private String runNumber;

    @QueryParam("checkDigit")
    private String checkDigit;

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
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
}
