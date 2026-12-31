package com.teresol.dataaccess.ms.dto.loan;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanModifyPostRequestDTO {

    @JsonProperty("current_date")
    private LocalDate currentDate;

    @JsonProperty("loan_no")
    private String loanNo;

    @JsonProperty("loan_year")
    private Short loanYear;

    @JsonProperty("branch_code")
    private String branchCode;

    @JsonProperty("document_ref_no")
    private String documentRefNo;

    @JsonProperty("remarks")
    private String remarks;

    @JsonProperty("no_of_days")
    private Short noOfDays;

    @JsonProperty("modify_created_by")
    private String modifyCreatedBy;

    public LocalDate getCurrentDate() { return currentDate; }
    public void setCurrentDate(LocalDate currentDate) { this.currentDate = currentDate; }
    public String getLoanNo() { return loanNo; }
    public void setLoanNo(String loanNo) { this.loanNo = loanNo; }
    public Short getLoanYear() { return loanYear; }
    public void setLoanYear(Short loanYear) { this.loanYear = loanYear; }
    public String getBranchCode() { return branchCode; }
    public void setBranchCode(String branchCode) { this.branchCode = branchCode; }
    public String getDocumentRefNo() { return documentRefNo; }
    public void setDocumentRefNo(String documentRefNo) { this.documentRefNo = documentRefNo; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Short getNoOfDays() { return noOfDays; }
    public void setNoOfDays(Short noOfDays) { this.noOfDays = noOfDays; }
    public String getModifyCreatedBy() { return modifyCreatedBy; }
    public void setModifyCreatedBy(String modifyCreatedBy) { this.modifyCreatedBy = modifyCreatedBy; }
}