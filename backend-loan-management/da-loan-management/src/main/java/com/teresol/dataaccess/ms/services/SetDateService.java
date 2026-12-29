package com.teresol.dataaccess.ms.services;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.account.SystemDateRequestDTO;
import com.teresol.dataaccess.ms.dto.account.SystemDateResponseDTO;
import com.teresol.dataaccess.ms.dto.account.UpdateDateRequestDTO;
import com.teresol.dataaccess.ms.querystores.SystemDateQueries;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class SetDateService {

    @Inject
    Datasources datasources;

    // Read
    public List<SystemDateResponseDTO> getSystemDate(SystemDateRequestDTO request) throws SQLException {
        if (request == null || request.getBranchCode() == null
                || !request.getBranchCode().trim().matches("[A-Za-z0-9]{1,4}")) {
            return List.of(SystemDateResponseDTO.error("branchCode must be 1 to 4 letters or digits"));
        }
        String branchCode = request.getBranchCode().trim();

        List<SystemDateResponseDTO> list = new ArrayList<>();

        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(SystemDateQueries.GET_SYSTEM_DATE)) {

            statement.setString(1, branchCode);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    SystemDateResponseDTO dto = new SystemDateResponseDTO();
                    dto.setTodayDate(rs.getString("T_DATE"));
                    dto.setNextDate(rs.getString("N_DATE"));
                    dto.setYesterdayDate(rs.getString("Y_DATE"));
                    dto.setUpdatedBy(rs.getString("UPDATED_BY"));
                    dto.setErrorMessage(null);
                    dto.setmBoolean(false);
                    list.add(dto);
                }
            }
        }

        if (list.isEmpty()) {
            list.add(SystemDateResponseDTO.error("No system date found for this branch"));
        }
        return list;
    }

    // Update
    public int updateSystemDate(UpdateDateRequestDTO request) throws SQLException, SetDateException {
        validateUpdate(request);

        try (Connection connection = datasources.getConnection()) {
            try (PreparedStatement pendingLoans =
                    connection.prepareStatement(SystemDateQueries.CHECK_PENDING_LOANS)) {
                pendingLoans.setString(1, request.getBranchCode());
                try (ResultSet rs = pendingLoans.executeQuery()) {
                    if (rs.next()) {
                        throw new SetDateException(400, "Authorize Pending transaction");
                    }
                }
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(SystemDateQueries.UPDATE_SYSTEM_DATE)) {

                statement.setDate(1, Date.valueOf(request.getTodayDate()));
                statement.setDate(2, Date.valueOf(request.getNextDate()));
                statement.setDate(3, Date.valueOf(request.getYesterdayDate()));
                statement.setString(4, request.getUpdatedBy());
                statement.setString(5, request.getBranchCode());

                int updatedRows = statement.executeUpdate();
                if (updatedRows == 0) {
                    throw new SetDateException(404, "No system date found for this branch");
                }
                return updatedRows;
            }
        } catch (SQLException e) {
            // Db2 foreign key violation: updatedBy is not in app_user
            if (e.getErrorCode() == -530) {
                throw new SetDateException(400, "updatedBy is not a known user");
            }
            throw e;
        }
    }

    private void validateUpdate(UpdateDateRequestDTO request) throws SetDateException {
        if (request == null
                || request.getBranchCode() == null
                || !request.getBranchCode().matches("[A-Za-z0-9]{1,4}")
                || request.getUpdatedBy() == null
                || request.getUpdatedBy().isBlank()
                || request.getUpdatedBy().length() > 30
                || request.getTodayDate() == null
                || request.getNextDate() == null
                || request.getYesterdayDate() == null) {
            throw new SetDateException(400,
                    "branchCode, todayDate, nextDate, yesterdayDate and updatedBy are required and must be valid");
        }
        if (!request.getYesterdayDate().isBefore(request.getTodayDate())
                || !request.getNextDate().isAfter(request.getTodayDate())) {
            throw new SetDateException(400,
                    "Dates must be in order: yesterdayDate < todayDate < nextDate");
        }
    }

    public static class SetDateException extends Exception {

        private final int status;

        public SetDateException(int status, String message) {
            super(message);
            this.status = status;
        }

        public int getStatus() {
            return status;
        }
    }
}