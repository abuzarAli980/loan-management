package com.teresol.dataaccess.ms.services;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.session.SessionStatusRequestDTO;
import com.teresol.dataaccess.ms.dto.session.SessionStatusResponseDTO;
import com.teresol.dataaccess.ms.dto.session.UserProfileRequestDTO;
import com.teresol.dataaccess.ms.dto.session.UserProfileResponseDTO;
import com.teresol.dataaccess.ms.querystores.UserSessionQueries;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@RequestScoped
public class UserSessionService {

    private static final DateTimeFormatter LOGIN_TS_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Inject
    Datasources datasources;

    @Inject
    Logger logger;

    public List<UserProfileResponseDTO> getUserProfile(UserProfileRequestDTO request) throws SQLException {
        String keycloakSub = request == null || request.getKeycloakSub() == null
                ? "" : request.getKeycloakSub().trim();
        if (keycloakSub.isEmpty()) {
            return List.of(UserProfileResponseDTO.error("keycloakSub is required"));
        }

        try (Connection connection = datasources.getConnection()) {
            UserProfileResponseDTO profile = null;

            try (PreparedStatement statement =
                    connection.prepareStatement(UserSessionQueries.FIND_USER_BY_KEYCLOAK_SUB)) {
                statement.setString(1, keycloakSub);
                try (ResultSet rs = statement.executeQuery()) {
                    if (!rs.next()) {
                        return List.of(UserProfileResponseDTO.error("User profile not found"));
                    }

                    String status = rs.getString("status");
                    if (!"ACTIVE".equalsIgnoreCase(status)) {
                        return List.of(UserProfileResponseDTO.error("User account is inactive"));
                    }

                    profile = new UserProfileResponseDTO();
                    profile.setUserId(rs.getString("user_id"));
                    profile.setUserName(rs.getString("user_name"));
                    profile.setUserGroup(rs.getString("user_group"));
                    profile.setBranchCode(rs.getString("branch_code"));
                    profile.setBranchName(rs.getString("branch_name"));
                    profile.setStatus(status);
                    profile.setSignOnStatus(rs.getString("sign_on_status"));

                    Date tDate = rs.getDate("t_date");
                    profile.setBranchDate(tDate == null ? null : tDate.toLocalDate().toString());

                    Timestamp lastLogin = rs.getTimestamp("last_login_date");
                    profile.setLastSignOnDate(lastLogin == null
                            ? null : lastLogin.toLocalDateTime().format(LOGIN_TS_FORMAT));
                }
            }

            List<String> rights = new ArrayList<>();
            try (PreparedStatement rightsStmt =
                    connection.prepareStatement(UserSessionQueries.GET_USER_RIGHTS)) {
                rightsStmt.setString(1, profile.getUserId());
                rightsStmt.setString(2, profile.getBranchCode());
                try (ResultSet rs = rightsStmt.executeQuery()) {
                    while (rs.next()) {
                        String rightCode = rs.getString("right_code");
                        if (rightCode != null && !rightCode.isBlank()) {
                            rights.add(rightCode);
                        }
                    }
                }
            }

            profile.setAllActivities(rights);
            profile.setErrorMessage(null);
            profile.setmBoolean(false);
            return List.of(profile);
        }
    }

    public List<SessionStatusResponseDTO> signOn(SessionStatusRequestDTO request) throws SQLException {
        String keycloakSub = request == null || request.getKeycloakSub() == null
                ? "" : request.getKeycloakSub().trim();
        if (keycloakSub.isEmpty()) {
            return List.of(SessionStatusResponseDTO.error("keycloakSub is required"));
        }

        try (Connection connection = datasources.getConnection()) {
            LocalDate businessDate = findBusinessDate(connection, keycloakSub);
            Timestamp loginTimestamp = Timestamp.valueOf(
                    LocalDateTime.of(businessDate != null ? businessDate : LocalDate.now(), LocalTime.now()));

            int updated;
            try (PreparedStatement statement =
                    connection.prepareStatement(UserSessionQueries.UPDATE_SIGN_ON)) {
                statement.setTimestamp(1, loginTimestamp);
                statement.setString(2, keycloakSub);
                updated = statement.executeUpdate();
            }

            if (updated == 0) {
                return List.of(resolveMissingOrInactiveError(connection, keycloakSub));
            }

            logger.infof("Updated sign_on_status=LOGGED_IN for keycloakSub=%s", keycloakSub);
            return List.of(readSessionSummary(connection, keycloakSub, "Sign-on recorded successfully"));
        }
    }

    public List<SessionStatusResponseDTO> signOff(SessionStatusRequestDTO request) throws SQLException {
        String keycloakSub = request == null || request.getKeycloakSub() == null
                ? "" : request.getKeycloakSub().trim();
        if (keycloakSub.isEmpty()) {
            return List.of(SessionStatusResponseDTO.error("keycloakSub is required"));
        }

        try (Connection connection = datasources.getConnection()) {
            int updated;
            try (PreparedStatement statement =
                    connection.prepareStatement(UserSessionQueries.UPDATE_SIGN_OFF)) {
                statement.setString(1, keycloakSub);
                updated = statement.executeUpdate();
            }

            if (updated == 0) {
                return List.of(SessionStatusResponseDTO.error("User profile not found"));
            }

            logger.infof("Updated sign_on_status=LOGGED_OUT for keycloakSub=%s", keycloakSub);
            return List.of(readSessionSummary(connection, keycloakSub, "Sign-off recorded successfully"));
        }
    }

    private LocalDate findBusinessDate(Connection connection, String keycloakSub) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(UserSessionQueries.FIND_BUSINESS_DATE_BY_KEYCLOAK_SUB)) {
            statement.setString(1, keycloakSub);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    Date tDate = rs.getDate("t_date");
                    return tDate == null ? null : tDate.toLocalDate();
                }
                return null;
            }
        }
    }

    private SessionStatusResponseDTO resolveMissingOrInactiveError(Connection connection, String keycloakSub)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(UserSessionQueries.FIND_SESSION_SUMMARY)) {
            statement.setString(1, keycloakSub);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return SessionStatusResponseDTO.error("User profile not found");
                }
                if (!"ACTIVE".equalsIgnoreCase(rs.getString("status"))) {
                    return SessionStatusResponseDTO.error("User account is inactive");
                }
                return SessionStatusResponseDTO.error("Unable to update user sign-on status");
            }
        }
    }

    private SessionStatusResponseDTO readSessionSummary(Connection connection, String keycloakSub, String message)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(UserSessionQueries.FIND_SESSION_SUMMARY)) {
            statement.setString(1, keycloakSub);
            try (ResultSet rs = statement.executeQuery()) {
                SessionStatusResponseDTO dto = new SessionStatusResponseDTO();
                if (rs.next()) {
                    dto.setUserId(rs.getString("user_id"));
                    dto.setSignOnStatus(rs.getString("sign_on_status"));
                    Timestamp lastLogin = rs.getTimestamp("last_login_date");
                    dto.setLastSignOnDate(lastLogin == null
                            ? null : lastLogin.toLocalDateTime().format(LOGIN_TS_FORMAT));
                }
                dto.setMessage(message);
                dto.setErrorMessage(null);
                dto.setmBoolean(false);
                return dto;
            }
        }
    }
}
