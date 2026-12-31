package com.teresol.dataaccess.ms.dto.session;

import jakarta.ws.rs.QueryParam;

public class UserProfileRequestDTO {

    @QueryParam("keycloakSub")
    private String keycloakSub;

    public String getKeycloakSub() {
        return keycloakSub;
    }

    public void setKeycloakSub(String keycloakSub) {
        this.keycloakSub = keycloakSub;
    }
}
