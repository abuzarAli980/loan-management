package com.teresol.dataaccess.ms.dto.account;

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

    public static UpdateLimitResponseDTO success() {
        UpdateLimitResponseDTO response = new UpdateLimitResponseDTO();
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

    public static UpdateLimitResponseDTO error(String errorMessage) {
        return new UpdateLimitResponseDTO(errorMessage);
    }
}