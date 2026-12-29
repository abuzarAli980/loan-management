package com.teresol.dataaccess.ms.dto.loan;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.teresol.dataaccess.ms.util.ResponseParam;
import com.teresol.dataaccess.ms.util.Table;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class LoanModifyPostResponseDTO {

    @Table(column = "HISTORY_ID")
    @ResponseParam(name = "history_id")
    @JsonProperty("history_id")
    private Long historyId;

    @Table(column = "LOAN_NO")
    @ResponseParam(name = "loan_no")
    @JsonProperty("loan_no")
    private String loanNo;

    @Table(column = "LOAN_YEAR")
    @ResponseParam(name = "loan_year")
    @JsonProperty("loan_year")
    private Short loanYear;

    @Table(column = "SEQ_NO")
    @ResponseParam(name = "seq_no")
    @JsonProperty("seq_no")
    private Integer seqNo;

    @Table(column = "NO_OF_DAYS")
    @ResponseParam(name = "no_of_days")
    @JsonProperty("no_of_days")
    private Short noOfDays;

    @Table(column = "DOCUMENT_REF_NO")
    @ResponseParam(name = "document_ref_no")
    @JsonProperty("document_ref_no")
    private String documentRefNo;

    @Table(column = "REMARKS")
    @ResponseParam(name = "remarks")
    @JsonProperty("remarks")
    private String remarks;

    @Table(column = "LOAN_OPTION")
    @ResponseParam(name = "loan_option")
    @JsonProperty("loan_option")
    private String loanOption;

    @Table(column = "LOAN_STATUS")
    @ResponseParam(name = "loan_status")
    @JsonProperty("loan_status")
    private String loanStatus;

    @Table(column = "AUTH_STATUS")
    @ResponseParam(name = "auth_status")
    @JsonProperty("auth_status")
    private String authStatus;

    @Table(column = "CREATED_BY")
    @ResponseParam(name = "created_by")
    @JsonProperty("created_by")
    private String createdBy;

    @Table(column = "CREATED_AT")
    @ResponseParam(name = "created_at")
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @Table(column = "AUTH_BY")
    @ResponseParam(name = "auth_by")
    @JsonProperty("auth_by")
    private String authBy;

    @Table(column = "AUTH_AT")
    @ResponseParam(name = "auth_at")
    @JsonProperty("auth_at")
    private LocalDateTime authAt;

    @Table(column = "LOGGED_AT")
    @ResponseParam(name = "logged_at")
    @JsonProperty("logged_at")
    private LocalDateTime loggedAt;

    @ResponseParam(name = "errorMessage")
    @JsonProperty("errorMessage")
    private String errorMessage;

    @ResponseParam(name = "mBoolean")
    @JsonProperty("mBoolean")
    private boolean mBoolean;

    public Long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public String getLoanNo() {
        return loanNo;
    }

    public void setLoanNo(String loanNo) {
        this.loanNo = loanNo;
    }

    public Short getLoanYear() {
        return loanYear;
    }

    public void setLoanYear(Short loanYear) {
        this.loanYear = loanYear;
    }

    public Integer getSeqNo() {
        return seqNo;
    }

    public void setSeqNo(Integer seqNo) {
        this.seqNo = seqNo;
    }

    public Short getNoOfDays() {
        return noOfDays;
    }

    public void setNoOfDays(Short noOfDays) {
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

    public String getLoanOption() {
        return loanOption;
    }

    public void setLoanOption(String loanOption) {
        this.loanOption = loanOption;
    }

    public String getLoanStatus() {
        return loanStatus;
    }

    public void setLoanStatus(String loanStatus) {
        this.loanStatus = loanStatus;
    }

    public String getAuthStatus() {
        return authStatus;
    }

    public void setAuthStatus(String authStatus) {
        this.authStatus = authStatus;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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

    public LocalDateTime getLoggedAt() {
        return loggedAt;
    }

    public void setLoggedAt(LocalDateTime loggedAt) {
        this.loggedAt = loggedAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean ismBoolean() {
        return mBoolean;
    }

    public void setmBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }
}
