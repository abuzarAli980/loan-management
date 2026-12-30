package com.teresol.dataaccess.ms.dto.session;

public class SessionStatusRequestDTO {

    private String keycloakSub;

    public SessionStatusRequestDTO() {
    }

    public SessionStatusRequestDTO(String keycloakSub) {
        this.keycloakSub = keycloakSub;
    }

    public String getKeycloakSub() {
        return keycloakSub;
    }

    public void setKeycloakSub(String keycloakSub) {
        this.keycloakSub = keycloakSub;
    }
}
