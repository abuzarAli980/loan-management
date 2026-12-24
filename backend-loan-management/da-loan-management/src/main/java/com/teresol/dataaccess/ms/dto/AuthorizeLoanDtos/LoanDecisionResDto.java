package com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.teresol.dataaccess.ms.util.ResponseParam;

public class LoanDecisionResDto {
    private String loanStatus;
    private String authStatus;
    private String status;
    private boolean success;
    private String message;
    private String errorMessage;

    @ResponseParam(name = "mBoolean")
    private boolean mBoolean;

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @JsonProperty("mBoolean")
    public boolean isMBoolean() {
        return mBoolean;
    }

    public void setMBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }
}
