package com.teresol.core.api.dto.loan;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanCancelPostResponseDTO {

    @JsonProperty("history_id")
    private Long historyId;

    @JsonProperty("loan_no")
    private String loanNo;

    @JsonProperty("loan_year")
    private Short loanYear;

    @JsonProperty("seq_no")
    private Integer seqNo;

    @JsonProperty("no_of_days")
    private Short noOfDays;

    @JsonProperty("document_ref_no")
    private String documentRefNo;

    @JsonProperty("remarks")
    private String remarks;

    @JsonProperty("loan_option")
    private String loanOption;

    @JsonProperty("loan_status")
    private String loanStatus;

    @JsonProperty("auth_status")
    private String authStatus;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("auth_by")
    private String authBy;

    @JsonProperty("auth_at")
    private LocalDateTime authAt;

    @JsonProperty("logged_at")
    private LocalDateTime loggedAt;

    @JsonProperty("errorMessage")
    private String errorMessage;

    @JsonProperty("mBoolean")
    private boolean mBoolean;

    public Long getHistoryId() { return historyId; }
    public void setHistoryId(Long historyId) { this.historyId = historyId; }
    public String getLoanNo() { return loanNo; }
    public void setLoanNo(String loanNo) { this.loanNo = loanNo; }
    public Short getLoanYear() { return loanYear; }
    public void setLoanYear(Short loanYear) { this.loanYear = loanYear; }
    public Integer getSeqNo() { return seqNo; }
    public void setSeqNo(Integer seqNo) { this.seqNo = seqNo; }
    public Short getNoOfDays() { return noOfDays; }
    public void setNoOfDays(Short noOfDays) { this.noOfDays = noOfDays; }
    public String getDocumentRefNo() { return documentRefNo; }
    public void setDocumentRefNo(String documentRefNo) { this.documentRefNo = documentRefNo; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getLoanOption() { return loanOption; }
    public void setLoanOption(String loanOption) { this.loanOption = loanOption; }
    public String getLoanStatus() { return loanStatus; }
    public void setLoanStatus(String loanStatus) { this.loanStatus = loanStatus; }
    public String getAuthStatus() { return authStatus; }
    public void setAuthStatus(String authStatus) { this.authStatus = authStatus; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getAuthBy() { return authBy; }
    public void setAuthBy(String authBy) { this.authBy = authBy; }
    public LocalDateTime getAuthAt() { return authAt; }
    public void setAuthAt(LocalDateTime authAt) { this.authAt = authAt; }
    public LocalDateTime getLoggedAt() { return loggedAt; }
    public void setLoggedAt(LocalDateTime loggedAt) { this.loggedAt = loggedAt; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public boolean ismBoolean() { return mBoolean; }
    public void setmBoolean(boolean mBoolean) { this.mBoolean = mBoolean; }
}
