package com.teresol.dataaccess.ms.dto;

public class UpdateDateResponseDTO {

    private String message;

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
}