package com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AuthModifyReqDto {
    @NotBlank
    private String loanNo;

    @NotBlank
    private String loanYear;

    @NotNull
    private Integer noOfDays;

    @NotBlank
    private String documentRefNo;

    @NotBlank
    private String remarks;

    @NotBlank
    private String authBy;

    @NotNull
    private LocalDateTime authAt;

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

    public Integer getNoOfDays() {
        return noOfDays;
    }

    public void setNoOfDays(Integer noOfDays) {
        this.noOfDays = noOfDays;
    }

    public String getDocumentRefNo() {
        return documentRefNo;
    }

    public void setDocumentRefNo(String documentRefNo) {
        this.documentRefNo = documentRefNo;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getAuthBy() {
        return authBy;
    }

    public void setAuthBy(String authBy) {
        this.authBy = authBy;
    }

    public LocalDateTime getAuthAt() {
        return authAt;
    }

    public void setAuthAt(LocalDateTime authAt) {
        this.authAt = authAt;
    }
}
