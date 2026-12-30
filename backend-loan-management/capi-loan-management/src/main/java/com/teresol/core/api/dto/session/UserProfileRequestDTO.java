package com.teresol.core.api.dto.session;

import jakarta.ws.rs.QueryParam;

public class UserProfileRequestDTO {

    @QueryParam("keycloakSub")
    private String keycloakSub;

    public UserProfileRequestDTO() {
    }

    public UserProfileRequestDTO(String keycloakSub) {
        this.keycloakSub = keycloakSub;
    }

    public String getKeycloakSub() {
        return keycloakSub;
    }

    public void setKeycloakSub(String keycloakSub) {
        this.keycloakSub = keycloakSub;
    }
}
