package com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.QueryParam;

public class LoanInfoReqDto {
    @NotNull
    @QueryParam("loan_no")
    private String loanNo;

    @QueryParam("loan_year")
    private String loanYear;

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
}
