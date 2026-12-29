package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.LimitAssignRequestDTO;
import com.teresol.dataaccess.ms.dto.LimitAssignResponseDTO;
import com.teresol.dataaccess.ms.dto.UpdateLimitRequestDTO;
import com.teresol.dataaccess.ms.querystores.LimitAssignQueries;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class LimitAssignService {

    @Inject
    Datasources datasources;

    // Read
    public LimitAssignResponseDTO getLimit(LimitAssignRequestDTO request) throws SQLException, LimitException {
        validateAccount(request);
        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(LimitAssignQueries.GET_LIMIT)) {

            statement.setString(1, request.getBranchCode());
            statement.setString(2, request.getAccountType());
            statement.setString(3, request.getCustomerNo());
            statement.setString(4, request.getRunNumber());
            statement.setString(5, request.getCheckDigit());

            try (ResultSet result = statement.executeQuery()) {
                // MAX with COALESCE always returns exactly one row
                result.next();
                LimitAssignResponseDTO limit = new LimitAssignResponseDTO();
                limit.setLimitAmount(result.getBigDecimal("LIMIT_AMOUNT"));
                limit.setUtilizedLimit(result.getBigDecimal("UTILIZED_LIMIT"));
                limit.setOutstandingLimit(result.getBigDecimal("OUTSTANDING_LIMIT"));
                limit.setErrorMessage(null);
                limit.setmBoolean(false);
                return limit;
            }
        }
    }

    // Update
    public void updateLimit(UpdateLimitRequestDTO request) throws SQLException, LimitException {
        validateUpdate(request);
        BigDecimal newLimit = request.getLimitAmount();

        try (Connection connection = datasources.getConnection()) {
            try (PreparedStatement find = connection.prepareStatement(LimitAssignQueries.FIND_LIMIT)) {
                setAccount(find, 1, request);

                try (ResultSet result = find.executeQuery()) {
                    if (!result.next()) {
                        throw new LimitException(404, "Account number does not exist");
                    }
                    if (!"A".equals(result.getString("status"))) {
                        throw new LimitException(400, "Limit is not active for this account");
                    }
                    if (newLimit.compareTo(result.getBigDecimal("utilized_limit")) < 0) {
                        throw new LimitException(400, "Limit amount cannot be less than the utilized amount");
                    }
                }
            }

            try (PreparedStatement update = connection.prepareStatement(LimitAssignQueries.UPDATE_LIMIT)) {
                update.setBigDecimal(1, newLimit);
                update.setBigDecimal(2, newLimit);
                setAccount(update, 3, request);
                update.setBigDecimal(8, newLimit);

                if (update.executeUpdate() == 0) {
                    throw new LimitException(409, "Limit changed while updating, please try again");
                }
            }
        }
    }

    private void setAccount(PreparedStatement statement, int start, UpdateLimitRequestDTO request)
            throws SQLException {
        statement.setString(start, request.getBranchCode());
        statement.setString(start + 1, request.getAccountType());
        statement.setString(start + 2, request.getCustomerNo());
        statement.setString(start + 3, request.getRunNumber());
        statement.setString(start + 4, request.getCheckDigit());
    }

    private void validateUpdate(UpdateLimitRequestDTO request) throws LimitException {
        validateAccount(request);
        BigDecimal amount = request.getLimitAmount();
        if (amount == null
                || amount.signum() <= 0
                || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(new BigDecimal("999999999999.99")) > 0) {
            throw new LimitException(400,
                    "limitAmount must be above 0, with at most 12 digits and 2 decimals");
        }
    }

    private void validateAccount(LimitAssignRequestDTO request) throws LimitException {
        if (request == null
                || !isDigits(request.getBranchCode())
                || !isDigits(request.getAccountType())
                || !isDigits(request.getCustomerNo())
                || !isDigits(request.getRunNumber())
                || !isDigits(request.getCheckDigit())) {
            throw new LimitException(400,
                    "branchCode, accountType, customerNo, runNumber and checkDigit are required digits");
        }
    }

    private void validateAccount(UpdateLimitRequestDTO request) throws LimitException {
        if (request == null
                || !isDigits(request.getBranchCode())
                || !isDigits(request.getAccountType())
                || !isDigits(request.getCustomerNo())
                || !isDigits(request.getRunNumber())
                || !isDigits(request.getCheckDigit())) {
            throw new LimitException(400,
                    "branchCode, accountType, customerNo, runNumber and checkDigit are required digits");
        }
    }

    private static boolean isDigits(String value) {
        return value != null && value.matches("[0-9]{1,10}");
    }

    public static class LimitException extends Exception {

        private final int status;

        public LimitException(int status, String message) {
            super(message);
            this.status = status;
        }

        public int getStatus() {
            return status;
        }
    }
}