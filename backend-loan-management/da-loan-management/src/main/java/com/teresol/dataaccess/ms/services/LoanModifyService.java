package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.loan.LoanModifyGetRequestDTO;
import com.teresol.dataaccess.ms.dto.loan.LoanModifyGetResponseDTO;
import com.teresol.dataaccess.ms.dto.loan.LoanModifyPostRequestDTO;
import com.teresol.dataaccess.ms.dto.loan.LoanModifyPostResponseDTO;
import com.teresol.dataaccess.ms.querystores.getLoanDetailsQuery;
import com.teresol.dataaccess.ms.querystores.postModifiedLoanDetailsQuery;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@RequestScoped
public class LoanModifyService {

    @Inject
    Datasources datasources;

    @Inject
    Logger logger;

    public List<LoanModifyGetResponseDTO> getLoanModifyInfo(LoanModifyGetRequestDTO request) {
        if (request == null) {
            return getErrorResponse("Request is required");
        }

        String loanNo = request.getLoanNo() == null ? "" : request.getLoanNo().trim();
        String loanYear = request.getLoanYear() == null ? "" : request.getLoanYear().trim();
        String branchCode = request.getBranchCode() == null ? "" : request.getBranchCode().trim();
        if (!loanNo.matches("[0-9]{4}") || !loanYear.matches("[0-9]{4}")) {
            return getErrorResponse("loan_no and loan_year must each contain four digits");
        }
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            return getErrorResponse("branch_code must be 1 to 4 letters or digits");
        }

        short year = Short.parseShort(loanYear);
        logger.infof("Retrieving active loan details for %s/%s", loanNo, loanYear);
        try (Connection connection = datasources.getConnection()) {
            LoanGetRecord loanRecord = findLoan(connection, loanNo, year, branchCode);
            if (loanRecord == null) {
                return getErrorResponse(
                        "Loan " + loanNo + "/" + loanYear + " is not available");
            }

            String validationError = validateLoanModifyGet(
                    loanRecord.response(), loanRecord.authStatus());
            if (validationError != null) {
                return getErrorResponse(validationError);
            }

            LoanModifyGetResponseDTO response = loanRecord.response();
            response.setErrorMessage(null);
            response.setmBoolean(false);
            return List.of(response);
        } catch (SQLException e) {
            logger.errorf(e, "Unable to retrieve loan details for %s/%s", loanNo, loanYear);
            return getErrorResponse("Unable to retrieve loan details");
        }
    }

    private String validateLoanModifyGet(LoanModifyGetResponseDTO loan, String authStatus) {
        if ("PENDING".equalsIgnoreCase(authStatus)) {
            return "A loan with pending authorization cannot be modified.";
        }
        if ("CANCEL".equalsIgnoreCase(loan.getLoanOption())
                || "CANCELLED".equalsIgnoreCase(loan.getStatus())) {
            return "Deal is already Cancelled.";
        }
        if ("NEW".equalsIgnoreCase(loan.getStatus())) {
            return "Deal is not authorized for modification.";
        }
        if (!"ACTIVE".equalsIgnoreCase(loan.getStatus())) {
            return "Loan is not active.";
        }
        return null;
    }

    private LoanGetRecord findLoan(Connection connection, String loanNo, short loanYear, String branchCode)
            throws SQLException {
        Map<String, String> queryMap =
                getLoanDetailsQuery.getLoanModifyDetails(loanNo, loanYear, branchCode);
        try (PreparedStatement statement = connection.prepareStatement(queryMap.get("queryString"))) {
            statement.setString(1, queryMap.get("loanNo"));
            statement.setShort(2, Short.parseShort(queryMap.get("loanYear")));
            statement.setString(3, queryMap.get("branchCode"));

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                var limitAmount = result.getBigDecimal("limit_amount");
                var utilizedLimit = result.getBigDecimal("utilized_limit");
                if (limitAmount == null || utilizedLimit == null) {
                    throw new SQLException("Loan limit information is incomplete");
                }

                LoanModifyGetResponseDTO loan = new LoanModifyGetResponseDTO();
                loan.setLoanNo(result.getString("loan_no"));
                loan.setLoanYear(result.getString("loan_year"));
                loan.setStatus(result.getString("loan_status"));
                loan.setAccountNo(result.getString("account_no"));
                loan.setAccountTitle(result.getString("account_title"));
                loan.setAccountCurrency(result.getString("currency"));
                loan.setTotalLimit(limitAmount);
                loan.setLimitBalance(limitAmount.subtract(utilizedLimit));
                loan.setGrantDate(asLocalDate(result.getDate("grant_date")));
                loan.setDocRef(result.getString("document_ref_no"));
                loan.setRemarks(result.getString("remarks"));
                loan.setDealAmount(result.getBigDecimal("deal_amount"));
                loan.setAccrual(result.getBigDecimal("accrual_markup"));
                loan.setNoOfDays(result.getInt("no_of_days"));
                loan.setMaturityDate(asLocalDate(result.getDate("maturity_date")));
                loan.setLoanOption(result.getString("loan_option"));
                loan.setBaseType(formatBaseType(result.getString("base_type")));
                loan.setBaseRate(result.getBigDecimal("rate_value"));
                loan.setSpreadRate(result.getBigDecimal("spread_rate"));
                loan.setApplicableRate(result.getBigDecimal("applicable_rate"));
                loan.setProfitAmount(result.getBigDecimal("profit_amount"));
                loan.setReceivableAmount(result.getBigDecimal("receivable_amount"));
                return new LoanGetRecord(loan, result.getString("auth_status"));
            }
        } catch (SQLException e) {
            throw new SQLException(queryMap.get("errorMessage"), e);
        }
    }

    public List<LoanModifyPostResponseDTO> postLoanModifyInfo(LoanModifyPostRequestDTO request) {
        String validationError = validatePostRequest(request);
        if (validationError != null) {
            logger.warnf("Rejecting loan modification request: %s", validationError);
            return postErrorResponse(validationError);
        }

        String loanNo = request.getLoanNo().trim();
        short loanYear = request.getLoanYear();
        String modifyCreatedBy = request.getModifyCreatedBy().trim();
        String branchCode = request.getBranchCode().trim();
        logger.infof("Starting loan modification for loan_no: %s, loan_year: %s", loanNo, loanYear);

        try (Connection connection = datasources.getConnection()) {
            connection.setAutoCommit(false);
            try {
                ModifyLoanState loan = findLoanForUpdate(connection, loanNo, loanYear, branchCode);
                if (loan == null) {
                    connection.rollback();
                    logger.warnf("Loan %s/%s was not found for modification", loanNo, loanYear);
                    return postErrorResponse("Loan " + loanNo + "/" + loanYear + " was not found");
                }

                String ruleError = validateModification(loan);
                if (ruleError != null) {
                    connection.rollback();
                    logger.warnf("Loan modification rejected for %s/%s: %s",
                            loanNo, loanYear, ruleError);
                    return postErrorResponse(ruleError);
                }

                LoanFinancialCalculator.Values modifiedValues = LoanFinancialCalculator.calculate(
                        loan.grantDate(), loan.dealAmount(), loan.applicableRate(), request.getNoOfDays());
                updateLoan(connection, request, loan, modifiedValues);
                int nextSequence = getNextHistorySequence(connection, loan);
                insertHistory(connection, request, loan, modifyCreatedBy, nextSequence);

                LoanModifyPostResponseDTO response = getHistoryBySequence(connection, loan, nextSequence);
                if (response == null) {
                    throw new SQLException("Inserted loan modification history could not be retrieved");
                }

                connection.commit();
                response.setErrorMessage(null);
                response.setmBoolean(false);
                return List.of(response);
            } catch (SQLException e) {
                rollback(connection, e);
                logger.errorf(e, "Unable to save loan modification for %s/%s", loanNo, loanYear);
                return postErrorResponse("Unable to save loan modification");
            } catch (RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            logger.errorf(e, "Unable to start loan modification for %s/%s", loanNo, loanYear);
            return postErrorResponse("Unable to save loan modification");
        }
    }

    private String validatePostRequest(LoanModifyPostRequestDTO request) {
        if (request == null) {
            return "Request body is required";
        }

        String loanNo = request.getLoanNo() == null ? "" : request.getLoanNo().trim();
        if (!loanNo.matches("[0-9]{4}") || request.getLoanYear() == null
                || !Short.toString(request.getLoanYear()).matches("[0-9]{4}")) {
            return "loan_no and loan_year must each contain four digits";
        }
        String branchCode = request.getBranchCode() == null ? "" : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            return "branch_code must be 1 to 4 letters or digits";
        }
        if (request.getNoOfDays() == null || request.getNoOfDays() <= 0) {
            return "no_of_days must be greater than zero";
        }
        if (request.getCurrentDate() == null) {
            return "current_date is required";
        }
        // String documentRefNo = request.getDocumentRefNo();
        // if (documentRefNo == null || documentRefNo.length() > 12) {
        //     return "document_ref_no is required and must be at most 12 characters";
        // }
        // String remarks = request.getRemarks();
        // if (remarks == null || remarks.length() > 250) {
        //     return "remarks is required and must be at most 250 characters";
        // }
        String modifyCreatedBy = request.getModifyCreatedBy() == null
                ? "" : request.getModifyCreatedBy().trim();
        if (modifyCreatedBy.isEmpty() || modifyCreatedBy.length() > 30) {
            return "modify_created_by is required and must be at most 30 characters";
        }
        return null;
    }

    private String validateModification(ModifyLoanState loan) {
        if ("CANCEL".equalsIgnoreCase(loan.loanOption())
                || "CANCELLED".equalsIgnoreCase(loan.loanStatus())) {
            return "Deal is already Cancelled.";
        }
        if ("PENDING".equalsIgnoreCase(loan.authStatus())) {
            return "A loan with pending authorization cannot be modified.";
        }
        if ("NEW".equalsIgnoreCase(loan.loanStatus())) {
            return "Deal is not authorized for modification.";
        }
        if (loan.grantDate() == null || loan.dealAmount() == null || loan.applicableRate() == null) {
            return "Loan calculation details are incomplete.";
        }
        return null;
    }

    private ModifyLoanState findLoanForUpdate(Connection connection, String loanNo, short loanYear, String branchCode)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(postModifiedLoanDetailsQuery.LOCK_LOAN)) {
            statement.setString(1, loanNo);
            statement.setShort(2, loanYear);
            statement.setString(3, branchCode);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new ModifyLoanState(
                        result.getString("loan_no"),
                        result.getShort("loan_year"),
                        result.getString("loan_option"),
                        result.getString("loan_status"),
                        result.getString("auth_status"),
                        asLocalDate(result.getDate("grant_date")),
                        result.getBigDecimal("deal_amount"),
                        result.getBigDecimal("applicable_rate"));
            }
        }
    }

    private void updateLoan(
            Connection connection, LoanModifyPostRequestDTO request, ModifyLoanState loan,
            LoanFinancialCalculator.Values modifiedValues)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(postModifiedLoanDetailsQuery.UPDATE_LOAN)) {
            statement.setShort(1, request.getNoOfDays());
            statement.setDate(2, Date.valueOf(modifiedValues.maturityDate()));
            statement.setBigDecimal(3, modifiedValues.profitAmount());
            statement.setBigDecimal(4, modifiedValues.receivableAmount());
            statement.setString(5, request.getDocumentRefNo());
            statement.setString(6, request.getRemarks());
            statement.setString(7, loan.loanNo());
            statement.setShort(8, loan.loanYear());
            statement.setString(9, request.getBranchCode().trim());
            requireOneUpdated(statement.executeUpdate(), "cm_loan update");
        }
    }

    private int getNextHistorySequence(Connection connection, ModifyLoanState loan) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(postModifiedLoanDetailsQuery.NEXT_HISTORY_SEQUENCE)) {
            statement.setString(1, loan.loanNo());
            statement.setShort(2, loan.loanYear());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Next loan history sequence could not be generated");
                }
                return result.getInt("next_seq_no");
            }
        }
    }

    private void insertHistory(
            Connection connection, LoanModifyPostRequestDTO request, ModifyLoanState loan,
            String createdBy, int sequence) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(postModifiedLoanDetailsQuery.INSERT_HISTORY)) {
            statement.setString(1, loan.loanNo());
            statement.setShort(2, loan.loanYear());
            statement.setInt(3, sequence);
            statement.setShort(4, request.getNoOfDays());
            statement.setString(5, request.getDocumentRefNo());
            statement.setString(6, request.getRemarks());
            statement.setString(7, loan.loanStatus());
            statement.setString(8, createdBy);
            Timestamp historyTimestamp = Timestamp.valueOf(
                    LocalDateTime.of(request.getCurrentDate(), LocalTime.now()));
            statement.setTimestamp(9, historyTimestamp);
            statement.setTimestamp(10, historyTimestamp);
            requireOneUpdated(statement.executeUpdate(), "cm_loan_history insert");
        }
    }

    private LoanModifyPostResponseDTO getHistoryBySequence(
            Connection connection, ModifyLoanState loan, int sequence) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(postModifiedLoanDetailsQuery.GET_HISTORY_BY_SEQUENCE)) {
            statement.setString(1, loan.loanNo());
            statement.setShort(2, loan.loanYear());
            statement.setInt(3, sequence);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                LoanModifyPostResponseDTO response = new LoanModifyPostResponseDTO();
                response.setHistoryId(result.getLong("history_id"));
                response.setLoanNo(result.getString("loan_no"));
                response.setLoanYear(result.getShort("loan_year"));
                response.setSeqNo(result.getInt("seq_no"));
                response.setNoOfDays(result.getShort("no_of_days"));
                response.setDocumentRefNo(result.getString("document_ref_no"));
                response.setRemarks(result.getString("remarks"));
                response.setLoanOption(result.getString("loan_option"));
                response.setLoanStatus(result.getString("loan_status"));
                response.setAuthStatus(result.getString("auth_status"));
                response.setCreatedBy(result.getString("created_by"));
                response.setCreatedAt(asLocalDateTime(result.getTimestamp("created_at")));
                response.setAuthBy(result.getString("auth_by"));
                response.setAuthAt(asLocalDateTime(result.getTimestamp("auth_at")));
                response.setLoggedAt(asLocalDateTime(result.getTimestamp("logged_at")));
                return response;
            }
        }
    }

    private void requireOneUpdated(int rowCount, String operation) throws SQLException {
        if (rowCount != 1) {
            throw new SQLException(operation + " affected " + rowCount + " rows; expected one");
        }
    }

    private void rollback(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
            logger.error("Failed to roll back loan modification transaction", rollbackError);
        }
    }

    private List<LoanModifyPostResponseDTO> postErrorResponse(String message) {
        LoanModifyPostResponseDTO response = new LoanModifyPostResponseDTO();
        response.setErrorMessage(message);
        response.setmBoolean(true);
        return List.of(response);
    }

    private List<LoanModifyGetResponseDTO> getErrorResponse(String message) {
        LoanModifyGetResponseDTO response = new LoanModifyGetResponseDTO();
        response.setErrorMessage(message);
        response.setmBoolean(true);
        return List.of(response);
    }

    private String formatBaseType(String baseType) {
        if (baseType == null) {
            return null;
        }
        return switch (baseType) {
            case "FIXED_RATE" -> "FIXED RATE";
            case "1M_KIBOR" -> "1 Month KIBOR";
            case "3M_KIBOR" -> "3 Month KIBOR";
            case "6M_KIBOR" -> "6 Month KIBOR";
            default -> baseType;
        };
    }

    private LocalDate asLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private LocalDateTime asLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private record LoanGetRecord(LoanModifyGetResponseDTO response, String authStatus) {
    }

    private record ModifyLoanState(
            String loanNo, short loanYear, String loanOption, String loanStatus, String authStatus,
            LocalDate grantDate, BigDecimal dealAmount, BigDecimal applicableRate) {
    }

}
