package com.teresol.dataaccess.ms.dto.session;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SessionStatusResponseDTO {

    private String userId;
    private String signOnStatus;
    private String lastSignOnDate;
    private String message;
    private String errorMessage;
    private boolean mBoolean;

    public static SessionStatusResponseDTO error(String message) {
        SessionStatusResponseDTO dto = new SessionStatusResponseDTO();
        dto.setErrorMessage(message);
        dto.setmBoolean(true);
        return dto;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSignOnStatus() {
        return signOnStatus;
    }

    public void setSignOnStatus(String signOnStatus) {
        this.signOnStatus = signOnStatus;
    }

    public String getLastSignOnDate() {
        return lastSignOnDate;
    }

    public void setLastSignOnDate(String lastSignOnDate) {
        this.lastSignOnDate = lastSignOnDate;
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
    public boolean ismBoolean() {
        return mBoolean;
    }

    @JsonProperty("mBoolean")
    public void setmBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }
}
