package com.teresol.dataaccess.ms.dto.account;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UpdateDateResponseDTO {
    private String errorMessage;
    private boolean mBoolean;

    public UpdateDateResponseDTO() {
    }

    public UpdateDateResponseDTO(String errorMessage) {
        this.errorMessage = errorMessage;
        this.mBoolean = true;
    }

    public static UpdateDateResponseDTO success() {
        UpdateDateResponseDTO response = new UpdateDateResponseDTO();
        response.errorMessage = null;
        response.mBoolean = false;
        return response;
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

    public void setmBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }

    public static UpdateDateResponseDTO error(String errorMessage) {
        return new UpdateDateResponseDTO(errorMessage);
    }
}