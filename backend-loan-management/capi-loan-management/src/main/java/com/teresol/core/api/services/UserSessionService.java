package com.teresol.core.api.services;

import java.util.List;

import com.teresol.core.api.dto.session.SessionStatusRequestDTO;
import com.teresol.core.api.dto.session.SessionStatusResponseDTO;
import com.teresol.core.api.dto.session.UserProfileRequestDTO;
import com.teresol.core.api.dto.session.UserProfileResponseDTO;
import com.teresol.core.api.webclient.UserSessionDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@RequestScoped
public class UserSessionService {

    @Inject
    @RestClient
    UserSessionDataAccessClient dataAccessClient;

    @Inject
    Logger logger;

    public List<UserProfileResponseDTO> getUserProfile(JsonWebToken jwt) {
        String sub = extractSubject(jwt);
        if (sub == null) {
            return List.of(UserProfileResponseDTO.error("Missing subject claim in token"));
        }
        logger.infof("Fetching operational user profile for keycloakSub=%s", sub);
        List<UserProfileResponseDTO> result = dataAccessClient.getUserProfile(new UserProfileRequestDTO(sub));
        if (result == null || result.isEmpty()) {
            return List.of(UserProfileResponseDTO.error("User profile not found"));
        }
        return result;
    }

    /**
     * Reusable centralized active-user guard for protected CAPI endpoints.
     * Enforces DB2 LM1.app_user.status = 'ACTIVE' via verified JWT subject.
     */
    public UserProfileResponseDTO requireActiveUser(JsonWebToken jwt) {
        List<UserProfileResponseDTO> profiles = getUserProfile(jwt);
        UserProfileResponseDTO profile = profiles.get(0);
        if (profile.ismBoolean() || !"ACTIVE".equalsIgnoreCase(profile.getStatus())) {
            String message = profile.getErrorMessage() != null
                    ? profile.getErrorMessage()
                    : "User account is inactive";
            throw new ForbiddenException(message);
        }
        return profile;
    }

    public List<SessionStatusResponseDTO> signOn(JsonWebToken jwt) {
        String sub = extractSubject(jwt);
        if (sub == null) {
            return List.of(SessionStatusResponseDTO.error("Missing subject claim in token"));
        }
        logger.infof("Recording sign-on for keycloakSub=%s", sub);
        List<SessionStatusResponseDTO> result = dataAccessClient.signOn(new SessionStatusRequestDTO(sub));
        if (result == null || result.isEmpty()) {
            return List.of(SessionStatusResponseDTO.error("Unable to record sign-on"));
        }
        return result;
    }

    public List<SessionStatusResponseDTO> signOff(JsonWebToken jwt) {
        String sub = extractSubject(jwt);
        if (sub == null) {
            return List.of(SessionStatusResponseDTO.error("Missing subject claim in token"));
        }
        logger.infof("Recording sign-off for keycloakSub=%s", sub);
        List<SessionStatusResponseDTO> result = dataAccessClient.signOff(new SessionStatusRequestDTO(sub));
        if (result == null || result.isEmpty()) {
            return List.of(SessionStatusResponseDTO.error("Unable to record sign-off"));
        }
        return result;
    }

    private String extractSubject(JsonWebToken jwt) {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            return null;
        }
        return jwt.getSubject().trim();
    }
}
