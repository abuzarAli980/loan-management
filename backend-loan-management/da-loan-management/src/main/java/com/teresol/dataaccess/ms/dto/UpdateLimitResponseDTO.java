package com.teresol.dataaccess.ms.dto;

public class UpdateLimitResponseDTO {

    private String message;

    public UpdateLimitResponseDTO() {
    }

    public UpdateLimitResponseDTO(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}