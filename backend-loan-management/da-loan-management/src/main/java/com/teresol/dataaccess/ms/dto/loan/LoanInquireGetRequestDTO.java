package com.teresol.dataaccess.ms.dto.loan;

import jakarta.ws.rs.QueryParam;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanInquireGetRequestDTO {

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

    @Override
    public String toString() {
        return "LoanModifyGetRequestDTO{loanNo='" + loanNo + "', loanYear='" + loanYear + "'}";
    }
}
