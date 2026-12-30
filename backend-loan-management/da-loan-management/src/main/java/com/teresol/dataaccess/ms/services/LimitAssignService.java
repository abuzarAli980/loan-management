package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.account.LimitAssignRequestDTO;
import com.teresol.dataaccess.ms.dto.account.LimitAssignResponseDTO;
import com.teresol.dataaccess.ms.dto.account.UpdateLimitRequestDTO;
import com.teresol.dataaccess.ms.querystores.LimitAssignQueries;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class LimitAssignService {

    @Inject
    Datasources datasources;

    public LimitAssignResponseDTO getLimit(LimitAssignRequestDTO request) throws SQLException, LimitException {
        validateAccount(request);
        try (Connection connection = datasources.getConnection()) {
            validateAccountCurrency(connection, request.getBranchCode(), request.getAccountType(),
                    request.getCustomerNo(), request.getRunNumber(), request.getCheckDigit());
            try (PreparedStatement statement = connection.prepareStatement(LimitAssignQueries.GET_LIMIT)) {

                setCustomer(statement, 1, request.getBranchCode(), request.getCustomerNo());

                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("Limit query returned no result");
                    }
                    LimitAssignResponseDTO limit = new LimitAssignResponseDTO();
                    limit.setLimitAmount(result.getBigDecimal("LIMIT_AMOUNT"));
                    limit.setUtilizedLimit(result.getBigDecimal("UTILIZED_LIMIT"));
                    limit.setOutstandingLimit(result.getBigDecimal("OUTSTANDING_LIMIT"));
                    limit.setmBoolean(false);
                    return limit;
                }
            }
        }
    }

    public void updateLimit(UpdateLimitRequestDTO request) throws SQLException, LimitException {
        validateUpdate(request);
        BigDecimal newLimit = request.getLimitAmount();

        try (Connection connection = datasources.getConnection()) {
            connection.setAutoCommit(false);
            boolean committed = false;
            try {
                validateAccountCurrency(connection, request.getBranchCode(), request.getAccountType(),
                        request.getCustomerNo(), request.getRunNumber(), request.getCheckDigit());
                BigDecimal utilized = findLimit(connection, request);
                if (utilized == null) {
                    try (PreparedStatement lock = connection.prepareStatement(LimitAssignQueries.LOCK_LIMIT_TABLE)) {
                        lock.execute();
                    }
                    utilized = findLimit(connection, request);
                }
                if (utilized == null) {
                    insertLimit(connection, request, newLimit);
                } else {
                    updateLimit(connection, request, newLimit, utilized);
                }
                connection.commit();
                committed = true;
            } finally {
                if (!committed) {
                    connection.rollback();
                }
                connection.setAutoCommit(true);
            }
        }
    }

    private void updateLimit(Connection connection, UpdateLimitRequestDTO request, BigDecimal newLimit,
            BigDecimal utilized) throws SQLException, LimitException {
        if (newLimit.compareTo(utilized) < 0) {
            throw new LimitException(400, "Limit amount cannot be less than the utilized amount");
        }
        try (PreparedStatement update = connection.prepareStatement(LimitAssignQueries.UPDATE_LIMIT)) {
            update.setBigDecimal(1, newLimit);
            update.setBigDecimal(2, newLimit);
            setCustomer(update, 3, request.getBranchCode(), request.getCustomerNo());
            update.setBigDecimal(5, newLimit);

            if (update.executeUpdate() == 0) {
                throw new LimitException(409, "Limit changed while updating, please try again");
            }
        }
    }

    private BigDecimal findLimit(Connection connection, UpdateLimitRequestDTO request)
            throws SQLException, LimitException {
        try (PreparedStatement find = connection.prepareStatement(LimitAssignQueries.FIND_LIMIT)) {
            setCustomer(find, 1, request.getBranchCode(), request.getCustomerNo());
            try (ResultSet result = find.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                if (!"A".equals(result.getString("status"))) {
                    throw new LimitException(400, "Limit is not active for this account");
                }
                return result.getBigDecimal("utilized_limit");
            }
        }
    }

    private void insertLimit(Connection connection, UpdateLimitRequestDTO request, BigDecimal amount)
            throws SQLException, LimitException {
        short year;
        try (PreparedStatement statement = connection.prepareStatement(LimitAssignQueries.GET_LIMIT_YEAR)) {
            statement.setString(1, request.getBranchCode());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new LimitException(404, "System date is not set for this branch");
                }
                year = result.getShort("limit_year");
            }
        }

        long nextLimitNo;
        try (PreparedStatement statement = connection.prepareStatement(LimitAssignQueries.NEXT_LIMIT_NO)) {
            statement.setShort(1, year);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Limit number query returned no result");
                }
                nextLimitNo = result.getLong("next_limit_no");
            }
        }
        if (nextLimitNo <= 0 || Long.toString(nextLimitNo).length() > 10) {
            throw new LimitException(409, "Limit numbers are used up for this year");
        }

        try (PreparedStatement statement = connection.prepareStatement(LimitAssignQueries.INSERT_LIMIT)) {
            statement.setString(1, Long.toString(nextLimitNo));
            statement.setShort(2, year);
            statement.setString(3, request.getBranchCode());
            statement.setString(4, request.getCustomerNo());
            statement.setBigDecimal(5, amount);
            statement.setBigDecimal(6, amount);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Unable to create the customer limit");
            }
        }
    }

    private void setCustomer(PreparedStatement statement, int start, String branchCode, String customerNo)
            throws SQLException {
        statement.setString(start, branchCode);
        statement.setString(start + 1, customerNo);
    }

    private void setAccount(PreparedStatement statement, int start, UpdateLimitRequestDTO request)
            throws SQLException {
        setAccount(statement, start, request.getBranchCode(), request.getAccountType(),
                request.getCustomerNo(), request.getRunNumber(), request.getCheckDigit());
    }

    private void setAccount(PreparedStatement statement, int start, String branchCode, String accountType,
            String customerNo, String runNumber, String checkDigit) throws SQLException {
        statement.setString(start, branchCode);
        statement.setString(start + 1, accountType);
        statement.setString(start + 2, customerNo);
        statement.setString(start + 3, runNumber);
        statement.setString(start + 4, checkDigit);
    }

    private void validateAccountCurrency(Connection connection, String branchCode, String accountType,
            String customerNo, String runNumber, String checkDigit) throws SQLException, LimitException {
        try (PreparedStatement statement = connection.prepareStatement(LimitAssignQueries.FIND_ACCOUNT)) {
            setAccount(statement, 1, branchCode, accountType, customerNo, runNumber, checkDigit);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new LimitException(404, "Account number does not exist");
                }
                if (!"PKR".equals(result.getString("currency"))) {
                    throw new LimitException(400, "Only PKR accounts are allowed");
                }
            }
        }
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
