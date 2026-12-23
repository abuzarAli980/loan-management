package com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.QueryParam;

public class LoanListReqDto {
    @NotNull
    @QueryParam("loan_option")
    private String loanOption;

    @QueryParam("auth_status")
    private String authStatus;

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

