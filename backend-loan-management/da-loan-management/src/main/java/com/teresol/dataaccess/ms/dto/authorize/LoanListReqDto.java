package com.teresol.dataaccess.ms.dto.authorize;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.QueryParam;

public class LoanListReqDto {
    @QueryParam("branch_code")
    private String branchCode;

    @NotNull
    @QueryParam("loan_option")
    private String loanOption;

    @QueryParam("auth_status")
    private String authStatus;

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public String getLoanOption() {
        return loanOption;
    }

    public void setLoanOption(String loanOption) {
        this.loanOption = loanOption;
    }

    public String getAuthStatus() {
        return authStatus;
    }

    public void setAuthStatus(String authStatus) {
        this.authStatus = authStatus;
    }
}

