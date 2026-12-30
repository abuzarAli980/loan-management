package com.teresol.core.api.dto.loan;

import jakarta.ws.rs.QueryParam;

public class LoanModifyGetRequestDTO {

    @QueryParam("loan_no")
    private String loanNo;

    @QueryParam("loan_year")
    private String loanYear;

    @QueryParam("branch_code")
    private String branchCode;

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

    @Override
    public String toString() {
        return "LoanModifyGetRequestDTO{loanNo='" + loanNo + "', loanYear='" + loanYear
                + "', branchCode='" + branchCode + "'}";
    }
}
