package com.teresol.dataaccess.ms.dto.loan;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoanSettlementRequestDTO {

    @JsonProperty("branch_code")
    private String branchCode;

    @JsonProperty("current_date")
    private LocalDate currentDate;

    @JsonProperty("post_by")
    private String postBy;

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public LocalDate getCurrentDate() {
        return currentDate;
    }

    public void setCurrentDate(LocalDate currentDate) {
        this.currentDate = currentDate;
    }

    public String getPostBy() {
        return postBy;
    }

    public void setPostBy(String postBy) {
        this.postBy = postBy;
    }
}
