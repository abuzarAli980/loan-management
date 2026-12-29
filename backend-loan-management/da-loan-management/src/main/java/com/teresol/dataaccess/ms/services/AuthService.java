package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos.*;
import com.teresol.dataaccess.ms.querystores.autorizeloan.AuthorizeLoan;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AuthService {
    
    @Inject
    AuthorizeLoan authorizeLoan;

    @Inject
    Datasources datasources;

    public List<LoanListResDto> getLoanList(LoanListReqDto request) throws Exception {
        String loanOption = requireOneOf(
                request == null ? null : request.getLoanOption(),
                "loanOption", "BOOK", "MODIFY", "CANCEL");
        String authStatus = requireOneOf(
                request == null ? null : request.getAuthStatus(),
                "authStatus", "PENDING", "AUTHORIZED", "REJECTED");

        List<LoanListResDto> results = new ArrayList<>();
        String sql = authorizeLoan.getLoanListSql();

        try (Connection connection = datasources.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loanOption);
            statement.setString(2, authStatus);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    LoanListResDto response = new LoanListResDto();
                    response.setLoanNo(rs.getString("loan_no"));
                    response.setLoanYear(rs.getString("loan_year"));
                    response.setAccountTitle(rs.getString("account_title"));
                    response.setCurrency(rs.getString("currency"));
                    response.setAccountType(rs.getString("account_type"));
                    response.setCustomerNo(rs.getString("customer_no"));
                    response.setRunNumber(rs.getString("run_number"));
                    response.setCheckDigit(rs.getString("check_digit"));
                    response.setDealAmount(rs.getBigDecimal("deal_amount"));
                    response.setAuthStatus(rs.getString("auth_status"));
                    response.setMBoolean(false);
                    results.add(response);
                }
            }
            if (results.isEmpty()) {
                LoanListResDto response = new LoanListResDto();
                response.setErrorMessage("No loan found for the supplied loanOption and authStatus");
                response.setMBoolean(true);
                results.add(response);
            }
        }

        return results;
    }

    public List<GlAccountResDto> getGlAccounts(GlAccountReqDto request) throws Exception {
        String branchCode = requirePattern(
                request == null ? null : request.getBranchCode(),
                "branchCode", "[A-Za-z0-9]{1,4}", "must be 1 to 4 letters or digits");

        List<GlAccountResDto> results = new ArrayList<>();
        String sql = authorizeLoan.getGlAccountsSql();

        try (Connection connection = datasources.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, branchCode);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    GlAccountResDto response = new GlAccountResDto();
                    response.setIden(rs.getString("iden"));
                    response.setMainHead(rs.getString("main_head"));
                    response.setSubHead1(rs.getString("sub_head_1"));
                    response.setSubHead2(rs.getString("sub_head_2"));
                    response.setRunNumber(rs.getString("run_number"));
                    response.setCheckDigit(rs.getString("check_digit"));
                    response.setMBoolean(false);
                    results.add(response);
                }
            }
        }

        if (results.isEmpty()) {
            GlAccountResDto response = new GlAccountResDto();
            response.setErrorMessage("No GL accounts found for the supplied branchCode");
            response.setMBoolean(true);
            results.add(response);
        }
        return results;
    }

    public List<LoanInfoResDto> getLoanInfo(LoanInfoReqDto request) throws Exception {
        String loanNo = requirePattern(
                request == null ? null : request.getLoanNo(),
                "loanNo", "[0-9]{4}", "must contain exactly four digits");
        String loanYear = requirePattern(
                request == null ? null : request.getLoanYear(),
                "loanYear", "[0-9]{4}", "must contain exactly four digits");

        List<LoanInfoResDto> results = new ArrayList<>();
        String sql = authorizeLoan.getLoanInfoSql();

        try (Connection connection = datasources.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loanNo);
            statement.setString(2, loanYear);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    LoanInfoResDto response = new LoanInfoResDto();
                    response.setLoanNo(rs.getString("loan_no"));
                    response.setLoanYear(rs.getString("loan_year"));
                    response.setLimitAmount(rs.getBigDecimal("limit_amount"));
                    response.setOutstandingAmount(rs.getBigDecimal("outstanding_amount"));
                    response.setGrantDate(rs.getDate("grant_date"));
                    response.setDealAmount(rs.getBigDecimal("deal_amount"));
                    response.setRemarks(rs.getString("remarks"));
                    response.setAccrualMarkup(rs.getBigDecimal("accrual_markup"));
                    response.setNoOfDays(rs.getInt("no_of_days"));
                    response.setMaturityDate(rs.getDate("maturity_date"));
                    response.setBaseType(rs.getString("base_type"));
                    response.setRateValue(rs.getBigDecimal("rate_value"));
                    response.setSpreadRate(rs.getBigDecimal("spread_rate"));
                    response.setApplicableRate(rs.getBigDecimal("applicable_rate"));
                    response.setProfitAmount(rs.getBigDecimal("profit_amount"));
                    response.setReceivableAmount(rs.getBigDecimal("receivable_amount"));
                    response.setMBoolean(false);
                    results.add(response);
                } else {
                    LoanInfoResDto response = new LoanInfoResDto();
                    response.setErrorMessage("No loan found for the supplied loan no and loan year");
                    response.setMBoolean(true);
                    results.add(response);
                }
            }
        }

        return results;
    }

    @Transactional(rollbackOn = Exception.class)
    public LoanDecisionResDto authorizeBookLoan(AuthBookReqDto request) throws Exception {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        requireNonBlank(request.getAuthBy(), "authBy");
        requireNonBlank(request.getNarration2(), "narration2");
        requireNonBlank(request.getBranchCode(), "branchCode");
        requireNonBlank(request.getIden(), "iden");
        requireNonBlank(request.getAccountType(), "accountType");
        requireNonBlank(request.getCustomerNo(), "customerNo");
        requireNonBlank(request.getRunNumber(), "runNumber");
        requireNonBlank(request.getCheckDigit(), "checkDigit");
        if (request.getAuthAt() == null) {
            throw new IllegalArgumentException("authAt is required");
        }
        if (request.getLoanAmount() == null) {
            throw new IllegalArgumentException("loanAmount is required");
        }
        requirePattern(request.getLoanNo(), "loanNo", "[0-9]{4}", "must contain exactly four digits");
        requirePattern(request.getLoanYear(), "loanYear", "[0-9]{4}", "must contain exactly four digits");
        validateAccountKey(request.getBranchCode(), request.getAccountType(), request.getCustomerNo(),
                request.getRunNumber(), request.getCheckDigit());
        if (request.getLoanAmount().signum() <= 0) {
            throw new IllegalArgumentException("loanAmount must be greater than zero");
        }

        try (Connection connection = datasources.getConnection()) {
            int loanRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeBookLoanUpdateLoanSql())) {
                statement.setString(1, request.getAuthBy());
                        statement.setTimestamp(2, Timestamp.valueOf(request.getAuthAt()));
                        statement.setString(3, request.getLoanNo());
                        statement.setString(4, request.getLoanYear());
                loanRows = statement.executeUpdate();
            }
            if (loanRows != 1) {
                throw new IllegalStateException("Expected one loan row to be updated");
            }

            int transactionRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeBookLoanUpdateTransactionSql())) {
                statement.setString(1, request.getAuthBy());
                statement.setTimestamp(2, Timestamp.valueOf(request.getAuthAt()));
                statement.setString(3, request.getNarration2());
                transactionRows = statement.executeUpdate();
            }
            if (transactionRows != 2) {
                throw new IllegalStateException("Expected two transaction rows to be updated");
            }

            int glRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeBookLoanUpdateGlAccountSql())) {
                statement.setBigDecimal(1, request.getLoanAmount());
                statement.setBigDecimal(2, request.getLoanAmount());
                statement.setString(3, request.getBranchCode());
                statement.setString(4, request.getIden());
                glRows = statement.executeUpdate();
            }
            if (glRows != 1) {
                throw new IllegalStateException("Expected one GL account row to be updated");
            }

            int accountRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeBookLoanUpdateCustomerAccountSql())) {
                statement.setBigDecimal(1, request.getLoanAmount());
                statement.setBigDecimal(2, request.getLoanAmount());
                statement.setString(3, request.getBranchCode());
                statement.setString(4, request.getAccountType());
                statement.setString(5, request.getCustomerNo());
                statement.setString(6, request.getRunNumber());
                statement.setString(7, request.getCheckDigit());
                accountRows = statement.executeUpdate();
            }
            if (accountRows != 1) {
                throw new IllegalStateException("Expected one customer account row to be updated");
            }

        }

        return decisionResponse("ACTIVE", "AUTHORIZED", "Loan authorization completed successfully");
    }

    @Transactional(rollbackOn = Exception.class)
    public LoanDecisionResDto authorizeModifyLoan(AuthModifyReqDto request) throws Exception {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        if (request.getLoanNo() == null || request.getLoanNo().isBlank()
                || request.getLoanYear() == null || request.getLoanYear().isBlank()
                || request.getNoOfDays() == null
                || request.getDocumentRefNo() == null
                || request.getRemarks() == null
                || request.getAuthBy() == null || request.getAuthBy().isBlank()
                || request.getAuthAt() == null) {
            throw new IllegalArgumentException(
                    "loanNo, loanYear, noOfDays, documentRefNo, remarks, authBy, and authAt are required");
        }
        validateHistoryRequest(historyValues(
                request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(), request.getAuthAt()));

        try (Connection connection = datasources.getConnection()) {
            int loanRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeModifyLoanUpdateLoanSql())) {
                statement.setString(1, request.getAuthBy());
                statement.setTimestamp(2, Timestamp.valueOf(request.getAuthAt()));
                statement.setString(3, request.getLoanNo());
                statement.setString(4, request.getLoanYear());
                loanRows = statement.executeUpdate();
            }
            if (loanRows != 1) {
                throw new IllegalStateException("Expected one loan row to be updated");
            }

            int historyRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeModifyLoanInsertHistorySql())) {
                statement.setInt(1, request.getNoOfDays());
                statement.setString(2, request.getDocumentRefNo());
                statement.setString(3, request.getRemarks());
                statement.setString(4, request.getAuthBy());
                statement.setTimestamp(5, Timestamp.valueOf(request.getAuthAt()));
                statement.setTimestamp(6, Timestamp.valueOf(request.getAuthAt()));
                statement.setString(7, request.getLoanNo());
                statement.setString(8, request.getLoanYear());
                historyRows = statement.executeUpdate();
            }
            if (historyRows != 1) {
                throw new IllegalStateException("Expected one loan history row to be inserted");
            }
        }

        return decisionResponse("ACTIVE", "AUTHORIZED",
                "Loan modification authorization completed successfully");
    }

    @Transactional(rollbackOn = Exception.class)
    public LoanDecisionResDto authorizeCancelLoan(AuthCancelLoanReqDto request) throws Exception {
        requireRequest(request);
        HistoryValues history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(), request.getAuthAt());
        FinancialValues financial = financialValues(history, request.getNarration2(), request.getBranchCode(),
                request.getIden(), request.getAccountType(), request.getCustomerNo(), request.getRunNumber(),
                request.getCheckDigit(), request.getLoanAmount());
        validateFinancialRequest(financial);

        try (Connection connection = datasources.getConnection()) {
            requireOneRow(insertHistory(connection, authorizeLoan.authorizeCancelLoanInsertHistorySql(), history),
                    "loan history row to be inserted");
            requireOneRow(updateLoan(connection, authorizeLoan.authorizeCancelLoanUpdateLoanSql(), history),
                    "loan row to be updated");

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeCancelLoanUpdateGlAccountSql())) {
                statement.setBigDecimal(1, financial.loanAmount());
                statement.setBigDecimal(2, financial.loanAmount());
                statement.setString(3, financial.branchCode());
                statement.setString(4, financial.iden());
                requireOneRow(statement.executeUpdate(), "GL account row to be updated");
            }

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeCancelLoanUpdateAccountSql())) {
                statement.setBigDecimal(1, financial.loanAmount());
                statement.setBigDecimal(2, financial.loanAmount());
                bindAccount(statement, 3, financial);
                requireOneRow(statement.executeUpdate(), "customer account row to be updated");
            }

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeCancelLoanUpdateTransactionSql())) {
                bindTransaction(statement, financial);
                requireTwoRows(statement.executeUpdate(), "transaction rows to be updated");
            }
        }

        return decisionResponse("CANCELLED", "AUTHORIZED",
                "Loan cancellation authorization completed successfully");
    }

    @Transactional(rollbackOn = Exception.class)
    public LoanDecisionResDto rejectBookLoan(RejectBookLoanReqDto request) throws Exception {
        requireRequest(request);
        HistoryValues history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(), request.getAuthAt());
        FinancialValues financial = financialValues(history, request.getNarration2(), request.getBranchCode(),
                request.getIden(), request.getAccountType(), request.getCustomerNo(), request.getRunNumber(),
                request.getCheckDigit(), request.getLoanAmount());
        validateFinancialRequest(financial);

        try (Connection connection = datasources.getConnection()) {
            requireOneRow(insertHistory(connection, authorizeLoan.rejectBookLoanInsertHistorySql(), history),
                    "loan history row to be inserted");
            requireOneRow(updateLoan(connection, authorizeLoan.rejectBookLoanUpdateLoanSql(), history),
                    "loan row to be updated");

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.rejectBookLoanUpdateGlAccountSql())) {
                statement.setBigDecimal(1, financial.loanAmount());
                statement.setString(2, financial.branchCode());
                statement.setString(3, financial.iden());
                requireOneRow(statement.executeUpdate(), "GL account row to be updated");
            }

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.rejectBookLoanUpdateAccountSql())) {
                statement.setBigDecimal(1, financial.loanAmount());
                bindAccount(statement, 2, financial);
                requireOneRow(statement.executeUpdate(), "customer account row to be updated");
            }

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.rejectBookLoanUpdateTransactionSql())) {
                bindTransaction(statement, financial);
                requireTwoRows(statement.executeUpdate(), "transaction rows to be updated");
            }

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.rejectBookLoanUpdateCreditLimitSql())) {
                statement.setBigDecimal(1, financial.loanAmount());
                statement.setBigDecimal(2, financial.loanAmount());
                bindAccount(statement, 3, financial);
                requireOneRow(statement.executeUpdate(), "credit limit row to be updated");
            }
        }

        return decisionResponse("NEW", "REJECTED", "Book loan rejected successfully");
    }

    @Transactional(rollbackOn = Exception.class)
    public LoanDecisionResDto rejectModifyLoan(RejectModifyLoanReqDto request) throws Exception {
        requireRequest(request);
        HistoryValues history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(), request.getAuthAt());
        validateHistoryRequest(history);

        try (Connection connection = datasources.getConnection()) {
            requireOneRow(insertHistory(connection, authorizeLoan.rejectModifyLoanInsertHistorySql(), history),
                    "loan history row to be inserted");
            requireOneRow(updateLoan(connection, authorizeLoan.rejectModifyLoanUpdateLoanSql(), history),
                    "loan row to be updated");
        }

        return decisionResponse("ACTIVE", "REJECTED", "Loan modification rejected successfully");
    }

    @Transactional(rollbackOn = Exception.class)
    public LoanDecisionResDto rejectCancelLoan(RejectCancelLoanReqDto request) throws Exception {
        requireRequest(request);
        HistoryValues history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(), request.getAuthAt());
        FinancialValues financial = financialValues(history, request.getNarration2(), request.getBranchCode(),
                request.getIden(), request.getAccountType(), request.getCustomerNo(), request.getRunNumber(),
                request.getCheckDigit(), request.getLoanAmount());
        validateFinancialRequest(financial);

        try (Connection connection = datasources.getConnection()) {
            requireOneRow(insertHistory(connection, authorizeLoan.rejectCancelLoanInsertHistorySql(), history),
                    "loan history row to be inserted");
            requireOneRow(updateLoan(connection, authorizeLoan.rejectCancelLoanUpdateLoanSql(), history),
                    "loan row to be updated");

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.rejectCancelLoanUpdateGlAccountSql())) {
                statement.setBigDecimal(1, financial.loanAmount());
                statement.setString(2, financial.branchCode());
                statement.setString(3, financial.iden());
                requireOneRow(statement.executeUpdate(), "GL account row to be updated");
            }

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.rejectCancelLoanUpdateAccountSql())) {
                statement.setBigDecimal(1, financial.loanAmount());
                bindAccount(statement, 2, financial);
                requireOneRow(statement.executeUpdate(), "customer account row to be updated");
            }

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.rejectCancelLoanUpdateTransactionSql())) {
                bindTransaction(statement, financial);
                requireTwoRows(statement.executeUpdate(), "transaction rows to be updated");
            }
        }

        return decisionResponse("ACTIVE", "REJECTED", "Loan cancellation rejected successfully");
    }

    private HistoryValues historyValues(String loanNo, String loanYear, Integer noOfDays, String documentRefNo,
            String remarks, String authBy, LocalDateTime authAt) {
        return new HistoryValues(loanNo, loanYear, noOfDays, documentRefNo, remarks, authBy, authAt);
    }

    private FinancialValues financialValues(HistoryValues history, String narration2, String branchCode, String iden,
            String accountType, String customerNo, String runNumber, String checkDigit, BigDecimal loanAmount) {
        return new FinancialValues(history, narration2, branchCode, iden, accountType, customerNo, runNumber,
                checkDigit, loanAmount);
    }

    private void validateFinancialRequest(FinancialValues request) {
        validateHistoryRequest(request.history());
        requireNonBlank(request.narration2(), "narration2");
        requireNonBlank(request.iden(), "iden");
        if (request.loanAmount() == null) {
            throw new IllegalArgumentException("loanAmount is required");
        }
        validateAccountKey(request.branchCode(), request.accountType(), request.customerNo(),
                request.runNumber(), request.checkDigit());
        if (request.loanAmount().signum() <= 0) {
            throw new IllegalArgumentException("loanAmount must be greater than zero");
        }
    }

    private void validateHistoryRequest(HistoryValues request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        if (request.loanNo() == null || request.loanNo().isBlank()
                || request.loanYear() == null || request.loanYear().isBlank()
                || request.noOfDays() == null
                || request.documentRefNo() == null || request.documentRefNo().isBlank()
                || request.remarks() == null || request.remarks().isBlank()
                || request.authBy() == null || request.authBy().isBlank()
                || request.authAt() == null) {
            throw new IllegalArgumentException(
                    "loanNo, loanYear, noOfDays, documentRefNo, remarks, authBy, and authAt are required");
        }
        requirePattern(request.loanNo(), "loanNo", "[0-9]{4}", "must contain exactly four digits");
        requirePattern(request.loanYear(), "loanYear", "[0-9]{4}", "must contain exactly four digits");
        if (request.noOfDays() <= 0) {
            throw new IllegalArgumentException("noOfDays must be greater than zero");
        }
    }

    private static void requireRequest(Object request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
    }

    private static void requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }

    private static void validateAccountKey(
            String branchCode, String accountType, String customerNo, String runNumber, String checkDigit) {
        requirePattern(branchCode, "branchCode", "[A-Za-z0-9]{1,4}", "must be 1 to 4 letters or digits");
        requirePattern(accountType, "accountType", "[0-9]{1,10}", "must contain 1 to 10 digits");
        requirePattern(customerNo, "customerNo", "[0-9]{1,10}", "must contain 1 to 10 digits");
        requirePattern(runNumber, "runNumber", "[0-9]{1,10}", "must contain 1 to 10 digits");
        requirePattern(checkDigit, "checkDigit", "[0-9]{1,10}", "must contain 1 to 10 digits");
    }

    private static String requireOneOf(String value, String field, String... allowedValues) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        for (String allowedValue : allowedValues) {
            if (allowedValue.equals(normalized)) {
                return normalized;
            }
        }
        throw new IllegalArgumentException(field + " must be one of: " + String.join(", ", allowedValues));
    }

    private static String requirePattern(String value, String field, String pattern, String requirement) {
        if (value == null || !value.trim().matches(pattern)) {
            throw new IllegalArgumentException(field + " " + requirement);
        }
        return value.trim();
    }

    private int insertHistory(Connection connection, String sql, HistoryValues request) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, request.noOfDays());
            statement.setString(2, request.documentRefNo());
            statement.setString(3, request.remarks());
            statement.setString(4, request.authBy());
            statement.setTimestamp(5, Timestamp.valueOf(request.authAt()));
            statement.setTimestamp(6, Timestamp.valueOf(request.authAt()));
            statement.setString(7, request.loanNo());
            statement.setString(8, request.loanYear());
            return statement.executeUpdate();
        }
    }

    private int updateLoan(Connection connection, String sql, HistoryValues request) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, request.authBy());
            statement.setTimestamp(2, Timestamp.valueOf(request.authAt()));
            statement.setString(3, request.loanNo());
            statement.setString(4, request.loanYear());
            return statement.executeUpdate();
        }
    }

    private void bindAccount(PreparedStatement statement, int firstParameter, FinancialValues request)
            throws Exception {
        statement.setString(firstParameter, request.branchCode());
        statement.setString(firstParameter + 1, request.accountType());
        statement.setString(firstParameter + 2, request.customerNo());
        statement.setString(firstParameter + 3, request.runNumber());
        statement.setString(firstParameter + 4, request.checkDigit());
    }

    private void bindTransaction(PreparedStatement statement, FinancialValues request) throws Exception {
        statement.setString(1, request.history().authBy());
        statement.setTimestamp(2, Timestamp.valueOf(request.history().authAt()));
        statement.setString(3, request.narration2());
    }

    private void requireOneRow(int affectedRows, String description) {
        if (affectedRows != 1) {
            throw new IllegalStateException("Expected one " + description + ", got " + affectedRows);
        }
    }

    private void requireTwoRows(int affectedRows, String description) {
        if (affectedRows != 2) {
            throw new IllegalStateException("Expected two " + description + ", got " + affectedRows);
        }
    }

    private LoanDecisionResDto decisionResponse(String loanStatus, String authStatus, String message) {
        LoanDecisionResDto response = new LoanDecisionResDto();
        response.setLoanStatus(loanStatus);
        response.setAuthStatus(authStatus);
        response.setStatus(authStatus);
        response.setSuccess(true);
        response.setMessage(message);
        response.setMBoolean(false);
        return response;
    }

    private record HistoryValues(
            String loanNo,
            String loanYear,
            Integer noOfDays,
            String documentRefNo,
            String remarks,
            String authBy,
            LocalDateTime authAt) {
    }

    private record FinancialValues(
            HistoryValues history,
            String narration2,
            String branchCode,
            String iden,
            String accountType,
            String customerNo,
            String runNumber,
            String checkDigit,
            BigDecimal loanAmount) {
    }
}