package com.teresol.dataaccess.ms.dto.loan;

import jakarta.ws.rs.QueryParam;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanCancelGetRequestDTO {

    @QueryParam("loan_no")
    private String loanNo;

    @QueryParam("loan_year")
    private String loanYear;

    @QueryParam("branch_code")
    private String branchCode;

    @QueryParam("current_date")
    private String currentDate;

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

    public String getCurrentDate() {
        return currentDate;
    }

    public void setCurrentDate(String currentDate) {
        this.currentDate = currentDate;
    }

    @Override
    public String toString() {
        return "LoanModifyGetRequestDTO{loanNo='" + loanNo + "', loanYear='" + loanYear + "'}";
    }
}
