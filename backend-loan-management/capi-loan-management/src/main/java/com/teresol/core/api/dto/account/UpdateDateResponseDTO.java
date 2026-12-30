package com.teresol.core.api.dto.account;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UpdateDateResponseDTO {

    private String errorMessage;
    private boolean mBoolean;

    public static UpdateDateResponseDTO error(String errorMessage) {
        UpdateDateResponseDTO dto = new UpdateDateResponseDTO();
        dto.setErrorMessage(errorMessage);
        dto.setmBoolean(true);
        return dto;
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

}