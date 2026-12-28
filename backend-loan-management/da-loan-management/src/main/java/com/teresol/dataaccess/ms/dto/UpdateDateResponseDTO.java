package com.teresol.dataaccess.ms.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class UpdateDateResponseDTO {

    private String message;
    private String errorMessage;
    private boolean mBoolean;

    public UpdateDateResponseDTO() {
    }

    public UpdateDateResponseDTO(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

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

    public boolean ismBoolean() {
        return mBoolean;
    }

    public void setmBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }
}