package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.loan.LoanCancelGetRequestDTO;
import com.teresol.dataaccess.ms.dto.loan.LoanCancelGetResponseDTO;
import com.teresol.dataaccess.ms.dto.loan.LoanCancelPostRequestDTO;
import com.teresol.dataaccess.ms.dto.loan.LoanCancelPostResponseDTO;
import com.teresol.dataaccess.ms.querystores.getLoanDetailsQuery;
import com.teresol.dataaccess.ms.querystores.LoanCancelPostQuery;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@RequestScoped
public class LoanCancelService {

    @Inject
    Datasources datasources;

    @Inject
    Logger logger;

    public List<LoanCancelGetResponseDTO> getLoanCancelInfo(LoanCancelGetRequestDTO request) throws SQLException {
        if (request == null) {
            return errorResponse("Request is required");
        }

        String loanNo = request.getLoanNo() == null ? "" : request.getLoanNo().trim();
        String loanYearValue = request.getLoanYear() == null ? "" : request.getLoanYear().trim();
        String branchCode = request.getBranchCode() == null ? "" : request.getBranchCode().trim();
        if (!loanNo.matches("[0-9]{4}") || !loanYearValue.matches("[0-9]{4}")) {
            return errorResponse("loan_no and loan_year must each contain four digits");
        }
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            return errorResponse("branch_code must be 1 to 4 letters or digits");
        }
        short loanYear = Short.parseShort(loanYearValue);
        logger.infof("Fetching loan details for loan_no: %s, loan_year: %s", loanNo, loanYearValue);

        try (Connection connection = datasources.getConnection()) {
            Map<String, String> loanQuery = getLoanDetailsQuery.getLoanDetails(loanNo, loanYear, branchCode);
            LoanCancelGetResponseDTO loan;
            String loanBranchCode;

            try (PreparedStatement statement = connection.prepareStatement(loanQuery.get("queryString"))) {
                statement.setString(1, loanNo);
                statement.setShort(2, loanYear);
                statement.setString(3, branchCode);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        return errorResponse("Loan " + loanNo + "/" + loanYearValue + " was not found");
                    }

                    String loanStatus = result.getString("loan_status");
                    String loanOption = result.getString("loan_option");
                    if ("CANCELLED".equalsIgnoreCase(loanStatus) || "CANCEL".equalsIgnoreCase(loanOption)) {
                        return errorResponse("Deal is already Cancelled");
                    }

                    if (!"NEW".equalsIgnoreCase(loanStatus)
                            || !"PENDING".equalsIgnoreCase(result.getString("auth_status"))) {
                        return errorResponse("Deal is unauthorized");
                    }

                    loanBranchCode = result.getString("branch_code");
                    loan = mapLoan(result);
                    if (loan.ismBoolean()) {
                        return List.of(loan);
                    }
                }
            }

            LocalDate currentDate = getBusinessDate(connection, loanBranchCode);
            if (loan.getGrantDate() == null || !loan.getGrantDate().equals(currentDate)) {
                return errorResponse("Deal is not booked today.\nDeal cannot be Cancelled");
            }

            loan.setErrorMessage(null);
            loan.setmBoolean(false);
            return List.of(loan);
        } catch (SQLException e) {
            logger.errorf(e, "Unable to retrieve loan inquiry details for %s/%s", loanNo, loanYearValue);
            return errorResponse("Unable to retrieve loan details");
        }
    }

    public List<LoanCancelPostResponseDTO> postLoanCancelInfo(LoanCancelPostRequestDTO request) {
        String validationError = validatePostRequest(request);
        if (validationError != null) {
            logger.warnf("Rejecting loan cancellation request: %s", validationError);
            return postErrorResponse(validationError);
        }

        String loanNo = request.getLoanNo().trim();
        short loanYear = request.getLoanYear();
        String postBy = request.getPostBy().trim();
        String branchCode = request.getBranchCode().trim();
        logger.infof("Starting loan cancellation for loan_no: %s, loan_year: %s", loanNo, loanYear);

        try (Connection connection = datasources.getConnection()) {
            connection.setAutoCommit(false);
            try {
                LoanRecord loan = findLoanForUpdate(connection, loanNo, loanYear, branchCode);
                if (loan == null) {
                    connection.rollback();
                    logger.warnf("Loan %s/%s was not found for cancellation", loanNo, loanYear);
                    return postErrorResponse("Loan " + loanNo + "/" + loanYear + " was not found");
                }

                LocalDate currentDate = getBusinessDate(connection, loan.branchCode());
                String ruleError = validateCancellation(loan, currentDate);
                if (ruleError != null) {
                    connection.rollback();
                    logger.warnf("Loan cancellation rejected for %s/%s: %s",
                            loanNo, loanYear, ruleError);
                    return postErrorResponse(ruleError);
                }

                BigDecimal dealAmount = loan.dealAmount();
                if (dealAmount == null || dealAmount.signum() <= 0) {
                    throw new SQLException("Loan deal amount must be greater than zero");
                }

                logger.debugf("Applying cancellation updates for loan %s/%s", loanNo, loanYear);
                String currency = getAccountCurrency(connection, loan);
                AssetGl assetGl = getAssetGl(connection, loan.branchCode());

                updateAccountShadowDebit(connection, loan, dealAmount);
                updateCreditLimit(connection, loan, dealAmount);
                updateAssetGlShadowCredit(connection, loan, assetGl, dealAmount);
                updateLoanForCancellation(connection, loan);

                lockTransactionTable(connection);
                String voucherNo = getNextVoucherNo(connection);
                int nextSequence = getNextHistorySequence(connection, loan);

                insertHistory(connection, loan, postBy, nextSequence, currentDate);
                insertCancellationTransactions(
                        connection, loan, assetGl, dealAmount, currency,
                        currentDate, postBy, voucherNo);

                LoanCancelPostResponseDTO response =
                        getHistoryBySequence(connection, loan, nextSequence);
                if (response == null) {
                    throw new SQLException("Inserted loan cancellation history could not be retrieved");
                }

                connection.commit();
                response.setErrorMessage(null);
                response.setmBoolean(false);
                logger.infof("Loan cancellation completed for %s/%s with voucher %s",
                        loanNo, loanYear, voucherNo);
                return List.of(response);
            } catch (SQLException e) {
                rollback(connection, e);
                logger.errorf(e, "Unable to cancel loan %s/%s", loanNo, loanYear);
                return postErrorResponse("Unable to cancel loan");
            } catch (RuntimeException e) {
                rollback(connection, e);
                logger.errorf(e, "Unexpected error while cancelling loan %s/%s", loanNo, loanYear);
                throw e;
            }
        } catch (SQLException e) {
            logger.errorf(e, "Unable to start cancellation for loan %s/%s", loanNo, loanYear);
            return postErrorResponse("Unable to cancel loan");
        }
    }

    private String validatePostRequest(LoanCancelPostRequestDTO request) {
        if (request == null) {
            return "Request is required";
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
        String postBy = request.getPostBy() == null ? "" : request.getPostBy().trim();
        if (postBy.isEmpty() || postBy.length() > 30) {
            return "post_by is required and must be at most 30 characters";
        }
        return null;
    }

    private LocalDate getBusinessDate(Connection connection, String branchCode) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanCancelPostQuery.GET_BUSINESS_DATE)) {
            statement.setString(1, branchCode);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("System date was not found for branch " + branchCode);
                }
                Date businessDate = result.getDate("t_date");
                if (businessDate == null) {
                    throw new SQLException("System date is missing for branch " + branchCode);
                }
                if (result.next()) {
                    throw new SQLException("Multiple system dates found for branch " + branchCode);
                }
                return businessDate.toLocalDate();
            }
        }
    }

    private String validateCancellation(LoanRecord loan, LocalDate currentDate) {
        if ("CANCELLED".equalsIgnoreCase(loan.loanStatus())
                || "CANCEL".equalsIgnoreCase(loan.loanOption())) {
            return "Deal is already Cancelled";
        }

        if (loan.grantDate() == null || !loan.grantDate().equals(currentDate)) {
            return "Deal not booked today.\nDeal cannot be Cancelled.";
        }

        if (!"NEW".equalsIgnoreCase(loan.loanStatus())
                || !"PENDING".equalsIgnoreCase(loan.authStatus())) {
            return "Deal is already Authorized.\nDeal cannot be Cancelled.";
        }
        return null;
    }

    private LoanRecord findLoanForUpdate(Connection connection, String loanNo, short loanYear, String branchCode)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanCancelPostQuery.LOCK_LOAN)) {
            statement.setString(1, loanNo);
            statement.setShort(2, loanYear);
            statement.setString(3, branchCode);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new LoanRecord(
                        result.getString("loan_no"),
                        result.getShort("loan_year"),
                        result.getString("branch_code"),
                        result.getString("account_type"),
                        result.getString("customer_no"),
                        result.getString("run_number"),
                        result.getString("check_digit"),
                        result.getString("limit_no"),
                        result.getShort("limit_year"),
                        result.getString("document_ref_no"),
                        result.getString("remarks"),
                        result.getBigDecimal("deal_amount"),
                        result.getShort("no_of_days"),
                        result.getString("loan_option"),
                        result.getString("loan_status"),
                        result.getString("auth_status"),
                        asLocalDate(result.getDate("grant_date")));
            }
        }
    }

    private String getAccountCurrency(Connection connection, LoanRecord loan) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanCancelPostQuery.GET_ACCOUNT_CURRENCY)) {
            statement.setString(1, loan.branchCode());
            statement.setString(2, loan.accountType());
            statement.setString(3, loan.customerNo());
            statement.setString(4, loan.runNumber());
            statement.setString(5, loan.checkDigit());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Loan account was not found");
                }
                return result.getString("currency");
            }
        }
    }

    private AssetGl getAssetGl(Connection connection, String branchCode) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanCancelPostQuery.GET_ASSET_GL)) {
            statement.setString(1, branchCode);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Asset GL account was not found for branch " + branchCode);
                }
                AssetGl assetGl = new AssetGl(
                        result.getString("iden"),
                        result.getString("main_head"),
                        result.getString("sub_head_1"),
                        result.getString("sub_head_2"),
                        result.getString("run_number"),
                        result.getString("check_digit"),
                        result.getString("currency"));
                if (result.next()) {
                    throw new SQLException("Multiple asset GL accounts found for branch " + branchCode);
                }
                return assetGl;
            }
        }
    }

    private void updateAccountShadowDebit(Connection connection, LoanRecord loan, BigDecimal amount)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanCancelPostQuery.UPDATE_ACCOUNT_SHADOW_DEBIT)) {
            statement.setBigDecimal(1, amount);
            statement.setString(2, loan.branchCode());
            statement.setString(3, loan.accountType());
            statement.setString(4, loan.customerNo());
            statement.setString(5, loan.runNumber());
            statement.setString(6, loan.checkDigit());
            requireOneUpdated(statement.executeUpdate(), "account shadow_debit");
        }
    }

    private void updateCreditLimit(Connection connection, LoanRecord loan, BigDecimal amount)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanCancelPostQuery.UPDATE_CREDIT_LIMIT)) {
            statement.setBigDecimal(1, amount);
            statement.setBigDecimal(2, amount);
            statement.setString(3, loan.limitNo());
            statement.setShort(4, loan.limitYear());
            statement.setBigDecimal(5, amount);
            requireOneUpdated(statement.executeUpdate(), "credit limit");
        }
    }

    private void updateLoanForCancellation(Connection connection, LoanRecord loan) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanCancelPostQuery.UPDATE_LOAN)) {
            statement.setString(1, loan.loanNo());
            statement.setShort(2, loan.loanYear());
            statement.setString(3, loan.branchCode());
            requireOneUpdated(statement.executeUpdate(), "cm_loan");
        }
    }

    private void updateAssetGlShadowCredit(
            Connection connection, LoanRecord loan, AssetGl assetGl, BigDecimal amount) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanCancelPostQuery.UPDATE_ASSET_GL_SHADOW_CREDIT)) {
            statement.setBigDecimal(1, amount);
            statement.setString(2, loan.branchCode());
            statement.setString(3, assetGl.iden());
            statement.setString(4, assetGl.mainHead());
            statement.setString(5, assetGl.subHead1());
            statement.setString(6, assetGl.subHead2());
            statement.setString(7, assetGl.runNumber());
            statement.setString(8, assetGl.checkDigit());
            requireOneUpdated(statement.executeUpdate(), "asset GL shadow_credit");
        }
    }

    private void lockTransactionTable(Connection connection) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanCancelPostQuery.LOCK_TRANSACTION_TABLE)) {
            statement.execute();
        }
    }

    private String getNextVoucherNo(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanCancelPostQuery.NEXT_VOUCHER_NO)) {
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Next voucher number could not be generated");
                }
                int nextVoucherNo = result.getInt("next_voucher_no");
                if (nextVoucherNo > 9999) {
                    throw new SQLException("Voucher number limit reached");
                }
                return String.format("%04d", nextVoucherNo);
            }
        }
    }

    private int getNextHistorySequence(Connection connection, LoanRecord loan) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanCancelPostQuery.NEXT_HISTORY_SEQUENCE)) {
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

    private void insertHistory(Connection connection, LoanRecord loan, String postBy, int sequence,
            LocalDate currentDate) throws SQLException {
        Timestamp historyTimestamp = Timestamp.valueOf(LocalDateTime.of(currentDate, LocalTime.now()));
        try (PreparedStatement statement = connection.prepareStatement(LoanCancelPostQuery.INSERT_HISTORY)) {
            statement.setString(1, loan.loanNo());
            statement.setShort(2, loan.loanYear());
            statement.setInt(3, sequence);
            statement.setShort(4, loan.noOfDays());
            statement.setString(5, loan.documentRefNo());
            statement.setString(6, loan.remarks());
            statement.setString(7, loan.loanStatus());
            statement.setString(8, postBy);
            statement.setTimestamp(9, historyTimestamp);
            statement.setTimestamp(10, historyTimestamp);
            requireOneUpdated(statement.executeUpdate(), "cm_loan_history insert");
        }
    }

    private void insertCancellationTransactions(
            Connection connection, LoanRecord loan, AssetGl assetGl, BigDecimal amount,
            String currency, LocalDate currentDate, String postBy, String voucherNo) throws SQLException {
        insertTransaction(connection, loan, assetGl, amount, assetGl.currency(), currentDate,
                postBy, voucherNo, 3, "86036", "Loan cancellation credit", true);
        insertTransaction(connection, loan, assetGl, amount.negate(), currency, currentDate,
                postBy, voucherNo, 4, "36036", "Loan cancellation debit", false);
    }
 
    private void insertTransaction(
            Connection connection, LoanRecord loan, AssetGl assetGl, BigDecimal amount,
            String currency, LocalDate currentDate, String postBy, String voucherNo,
            int tranNo, String tranCode, String narration, boolean glTransaction) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanCancelPostQuery.INSERT_TRANSACTION)) {
            statement.setShort(1, loan.loanYear());
            statement.setString(2, voucherNo);
            statement.setInt(3, tranNo);
            statement.setString(4, tranCode);
            statement.setString(5, loan.branchCode());
            setNullableString(statement, 6, glTransaction ? null : loan.accountType());
            setNullableString(statement, 7, glTransaction ? null : loan.customerNo());
            setNullableString(statement, 8, glTransaction ? null : loan.runNumber());
            setNullableString(statement, 9, glTransaction ? null : loan.checkDigit());
            setNullableString(statement, 10, glTransaction ? assetGl.iden() : null);
            setNullableString(statement, 11, glTransaction ? assetGl.mainHead() : null);
            setNullableString(statement, 12, glTransaction ? assetGl.subHead1() : null);
            setNullableString(statement, 13, glTransaction ? assetGl.subHead2() : null);
            setNullableString(statement, 14, glTransaction ? assetGl.runNumber() : null);
            setNullableString(statement, 15, glTransaction ? assetGl.checkDigit() : null);
            statement.setBigDecimal(16, amount);
            statement.setString(17, currency);
            statement.setString(18, loan.documentRefNo());
            statement.setString(19, loan.loanNo() + "/" + loan.loanYear());
            statement.setString(20, narration);
            statement.setNull(21, Types.VARCHAR);
            statement.setString(22, "PENDING");
            statement.setDate(23, Date.valueOf(currentDate));
            statement.setTime(24, Time.valueOf(LocalTime.now()));
            statement.setString(25, postBy);
            requireOneUpdated(statement.executeUpdate(), "transaction_table insert");
        }
    }

    private void setNullableString(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }

    private LoanCancelPostResponseDTO getHistoryBySequence(
            Connection connection, LoanRecord loan, int sequence) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanCancelPostQuery.GET_HISTORY_BY_SEQUENCE)) {
            statement.setString(1, loan.loanNo());
            statement.setShort(2, loan.loanYear());
            statement.setInt(3, sequence);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                LoanCancelPostResponseDTO response = new LoanCancelPostResponseDTO();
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
            logger.error("Failed to roll back loan cancellation transaction", rollbackError);
        }
    }

    private List<LoanCancelPostResponseDTO> postErrorResponse(String message) {
        LoanCancelPostResponseDTO response = new LoanCancelPostResponseDTO();
        response.setErrorMessage(message);
        response.setmBoolean(true);
        return List.of(response);
    }

    private java.time.LocalDateTime asLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private record LoanRecord(
            String loanNo, short loanYear, String branchCode, String accountType, String customerNo,
            String runNumber, String checkDigit, String limitNo, short limitYear,
            String documentRefNo, String remarks, BigDecimal dealAmount, short noOfDays,
            String loanOption, String loanStatus, String authStatus, LocalDate grantDate) {
    }

    private record AssetGl(
            String iden, String mainHead, String subHead1, String subHead2,
            String runNumber, String checkDigit, String currency) {
    }

    private LoanCancelGetResponseDTO mapLoan(ResultSet result) throws SQLException {
        LoanCancelGetResponseDTO loan = new LoanCancelGetResponseDTO();
        loan.setLoanNo(result.getString("loan_no"));
        loan.setLoanYear(result.getString("loan_year"));
        loan.setStatus(result.getString("loan_status"));
        loan.setAccountNo(result.getString("account_no"));
        loan.setAccountTitle(result.getString("account_title"));
        loan.setAccountCurrency(result.getString("currency"));
        BigDecimal limitAmount = result.getBigDecimal("limit_amount");
        BigDecimal utilizedLimit = result.getBigDecimal("utilized_limit");
        if (limitAmount == null || utilizedLimit == null) {
            loan.setErrorMessage("Loan limit information is incomplete");
            loan.setmBoolean(true);
            return loan;
        }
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
        return loan;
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

    private java.time.LocalDate asLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private List<LoanCancelGetResponseDTO> errorResponse(String message) {
        LoanCancelGetResponseDTO response = new LoanCancelGetResponseDTO();
        response.setErrorMessage(message);
        response.setmBoolean(true);
        return List.of(response);
    }
}
