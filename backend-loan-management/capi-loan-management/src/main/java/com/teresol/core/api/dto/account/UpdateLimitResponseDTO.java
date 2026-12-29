package com.teresol.core.api.dto.account;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UpdateLimitResponseDTO {
    private String errorMessage;
    private boolean mBoolean;

    public UpdateLimitResponseDTO() {
    }

    public UpdateLimitResponseDTO(String errorMessage) {
        this.errorMessage = errorMessage;
        this.mBoolean = true;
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

    public static UpdateLimitResponseDTO error(String errorMessage) {
        UpdateLimitResponseDTO dto = new UpdateLimitResponseDTO();
        dto.setErrorMessage(errorMessage);
        dto.setmBoolean(true);
        return dto;
    }
}