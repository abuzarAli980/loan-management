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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.authorize.*;
import com.teresol.dataaccess.ms.querystores.LoanBookQueries;
import com.teresol.dataaccess.ms.querystores.autorizeloan.AuthorizeLoan;
import com.teresol.dataaccess.ms.util.BalanceHashUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AuthService {
    
    @Inject
    AuthorizeLoan authorizeLoan;

    @Inject
    Datasources datasources;

    @Inject
    BalanceHashUtil balanceHashUtil;

    public List<LoanListResDto> getLoanList(LoanListReqDto request) throws Exception {
        String branchCode = requirePattern(
                request == null ? null : request.getBranchCode(),
                "branchCode", "[A-Za-z0-9]{1,4}", "must be 1 to 4 letters or digits");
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
            statement.setString(1, branchCode);
            statement.setString(2, loanOption);
            statement.setString(3, authStatus);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    LoanListResDto response = new LoanListResDto();
                    response.setLoanNo(rs.getString("loan_no"));
                    response.setLoanYear(rs.getString("loan_year"));
                    response.setBranchCode(rs.getString("branch_code"));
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
        String branchCode = requirePattern(
                request == null ? null : request.getBranchCode(),
                "branchCode", "[A-Za-z0-9]{1,4}", "must be 1 to 4 letters or digits");

        List<LoanInfoResDto> results = new ArrayList<>();
        String sql = authorizeLoan.getLoanInfoSql();

        try (Connection connection = datasources.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loanNo);
            statement.setString(2, loanYear);
            statement.setString(3, branchCode);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    LoanInfoResDto response = new LoanInfoResDto();
                    response.setLoanNo(rs.getString("loan_no"));
                    response.setLoanYear(rs.getString("loan_year"));
                    response.setLimitAmount(rs.getBigDecimal("limit_amount"));
                    response.setOutstandingAmount(rs.getBigDecimal("outstanding_amount"));
                    Date grantDate = rs.getDate("grant_date");
                    response.setGrantDate(grantDate == null ? null : grantDate.toLocalDate());
                    response.setDealAmount(rs.getBigDecimal("deal_amount"));
                    response.setRemarks(rs.getString("remarks"));
                    response.setAccrualMarkup(rs.getBigDecimal("accrual_markup"));
                    response.setDocumentRefNo(rs.getString("doc_ref_no"));
                    response.setNoOfDays(rs.getInt("no_of_days"));
                    Date maturityDate = rs.getDate("maturity_date");
                    response.setMaturityDate(maturityDate == null ? null : maturityDate.toLocalDate());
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
    public List<LoanDecisionResDto> authorizeBookLoan(AuthBookReqDto request) throws Exception {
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
            LocalDateTime authAt = getBusinessAuthAt(
                    connection, request.getLoanNo(), request.getLoanYear(), request.getAuthAt());
            int loanRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeBookLoanUpdateLoanSql())) {
                statement.setString(1, request.getAuthBy());
                        statement.setTimestamp(2, Timestamp.valueOf(authAt));
                        statement.setString(3, request.getLoanNo());
                        statement.setString(4, request.getLoanYear());
                loanRows = statement.executeUpdate();
            }
            if (loanRows != 1) {
                throw new IllegalStateException("Expected one loan row to be updated");
            }

            int historyRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeBookLoanInsertHistorySql())) {
                statement.setTimestamp(1, Timestamp.valueOf(authAt));
                statement.setString(2, request.getLoanNo());
                statement.setString(3, request.getLoanYear());
                historyRows = statement.executeUpdate();
            }
            if (historyRows != 1) {
                throw new IllegalStateException("Expected one loan history row to be inserted");
            }

            int transactionRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeBookLoanUpdateTransactionSql())) {
                statement.setString(1, request.getAuthBy());
                statement.setTimestamp(2, Timestamp.valueOf(authAt));
                statement.setString(3, request.getNarration2());
                transactionRows = statement.executeUpdate();
            }
            if (transactionRows != 2) {
                throw new IllegalStateException("Expected two transaction rows to be updated");
            }

            GlAccountBalance glAccount = getGlAccountBalance(connection, request.getBranchCode(), request.getIden());
            BigDecimal newGlBalance = glAccount.balance().subtract(request.getLoanAmount());
            String glHash = balanceHashUtil.computeGlHash(
                    request.getBranchCode(), glAccount.iden(), glAccount.mainHead(),
                    glAccount.subHead1(), glAccount.subHead2(), glAccount.runNumber(),
                    glAccount.checkDigit(), newGlBalance);
            int glRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeBookLoanUpdateGlAccountSql())) {
                statement.setBigDecimal(1, request.getLoanAmount());
                statement.setBigDecimal(2, newGlBalance);
                statement.setString(3, glHash);
                statement.setString(4, request.getBranchCode());
                statement.setString(5, request.getIden());
                glRows = statement.executeUpdate();
            }
            if (glRows != 1) {
                throw new IllegalStateException("Expected one GL account row to be updated");
            }

            BigDecimal newLedgerBalance = getCustomerLedgerBalance(connection, request)
                    .add(request.getLoanAmount());
            String accountHash = balanceHashUtil.computeAccountHash(
                    request.getBranchCode(), request.getAccountType(), request.getCustomerNo(),
                    request.getRunNumber(), request.getCheckDigit(), newLedgerBalance);
            int accountRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeBookLoanUpdateCustomerAccountSql())) {
                statement.setBigDecimal(1, request.getLoanAmount());
                statement.setBigDecimal(2, newLedgerBalance);
                statement.setString(3, accountHash);
                statement.setString(4, request.getBranchCode());
                statement.setString(5, request.getAccountType());
                statement.setString(6, request.getCustomerNo());
                statement.setString(7, request.getRunNumber());
                statement.setString(8, request.getCheckDigit());
                accountRows = statement.executeUpdate();
            }
            if (accountRows != 1) {
                throw new IllegalStateException("Expected one customer account row to be updated");
            }

        }

        return decisionResponse("ACTIVE", "AUTHORIZED", "Loan authorization completed successfully");
    }

    private GlAccountBalance getGlAccountBalance(Connection connection, String branchCode, String iden)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(authorizeLoan.authorizeBookLoanGetGlAccountSql())) {
            statement.setString(1, branchCode);
            statement.setString(2, iden);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("GL account was not found during loan authorization");
                }
                BigDecimal balance = result.getBigDecimal("balance");
                if (balance == null) {
                    throw new SQLException("GL account balance is null");
                }
                return new GlAccountBalance(
                        result.getString("iden"),
                        result.getString("main_head"),
                        result.getString("sub_head_1"),
                        result.getString("sub_head_2"),
                        result.getString("run_number"),
                        result.getString("check_digit"),
                        balance);
            }
        }
    }

    private BigDecimal getCustomerLedgerBalance(Connection connection, AuthBookReqDto request) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(authorizeLoan.authorizeBookLoanGetCustomerAccountBalanceSql())) {
            statement.setString(1, request.getBranchCode());
            statement.setString(2, request.getAccountType());
            statement.setString(3, request.getCustomerNo());
            statement.setString(4, request.getRunNumber());
            statement.setString(5, request.getCheckDigit());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Customer account was not found during loan authorization");
                }
                BigDecimal balance = result.getBigDecimal("ledger_balance");
                if (balance == null) {
                    throw new SQLException("Customer account ledger balance is null");
                }
                return balance;
            }
        }
    }

    public List<VoucherEntryResDto> getVoucherEntries(VoucherEntryReqDto request) throws SQLException {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        requireNonBlank(request.getNarration2(), "narration2");

        List<VoucherEntryResDto> entries = new ArrayList<>();
        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(authorizeLoan.getVoucherEntriesSql())) {
            statement.setString(1, request.getNarration2().trim());
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    VoucherEntryResDto entry = new VoucherEntryResDto();
                    entry.setTranCode(result.getString("tran_code"));
                    entry.setVoucherNo(result.getString("voucher_no"));
                    entry.setVoucherYear(result.getInt("voucher_year"));
                    entry.setTranNo(result.getInt("tran_no"));
                    entry.setAccountType(result.getString("account_type"));
                    entry.setCustomerNo(result.getString("customer_no"));
                    entry.setRunNumber(result.getString("run_number"));
                    entry.setCheckDigit(result.getString("check_digit"));
                    entry.setAccountTitle(result.getString("account_title"));
                    entry.setGlIden(result.getString("gl_iden"));
                    entry.setGlMainHead(result.getString("gl_main_head"));
                    entry.setGlSubHead1(result.getString("gl_sub_head_1"));
                    entry.setGlSubHead2(result.getString("gl_sub_head_2"));
                    entry.setGlRunNumber(result.getString("gl_run_number"));
                    entry.setGlCheckDigit(result.getString("gl_check_digit"));
                    entry.setGlTitle(result.getString("gl_title"));
                    entry.setCurrency(result.getString("currency"));
                    entry.setDealAmount(result.getBigDecimal("deal_amount"));
                    entries.add(entry);
                }
            }
        }
        return entries;
    }

    @Transactional(rollbackOn = Exception.class)
    public List<LoanDecisionResDto> authorizeModifyLoan(AuthModifyReqDto request) throws Exception {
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
            LocalDateTime authAt = getBusinessAuthAt(
                    connection, request.getLoanNo(), request.getLoanYear(), request.getAuthAt());
            int loanRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.authorizeModifyLoanUpdateLoanSql())) {
                statement.setString(1, request.getAuthBy());
                statement.setTimestamp(2, Timestamp.valueOf(authAt));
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
                statement.setTimestamp(5, Timestamp.valueOf(authAt));
                statement.setTimestamp(6, Timestamp.valueOf(authAt));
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
    public List<LoanDecisionResDto> authorizeCancelLoan(AuthCancelLoanReqDto request) throws Exception {
        requireRequest(request);
        HistoryValues history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(), request.getAuthAt());
        FinancialValues financial = financialValues(history, request.getNarration2(), request.getBranchCode(),
                request.getIden(), request.getAccountType(), request.getCustomerNo(), request.getRunNumber(),
                request.getCheckDigit(), request.getLoanAmount());
        validateFinancialRequest(financial);

        try (Connection connection = datasources.getConnection()) {
            history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                    request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(),
                    getBusinessAuthAt(connection, request.getLoanNo(), request.getLoanYear(), request.getAuthAt()));
            financial = financialValues(history, request.getNarration2(), request.getBranchCode(),
                    request.getIden(), request.getAccountType(), request.getCustomerNo(), request.getRunNumber(),
                    request.getCheckDigit(), request.getLoanAmount());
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
                requireFourRows(statement.executeUpdate(), "transaction rows to be updated");
            }
        }

        return decisionResponse("CANCELLED", "AUTHORIZED",
                "Loan cancellation authorization completed successfully");
    }

    @Transactional(rollbackOn = Exception.class)
    public List<LoanDecisionResDto> rejectBookLoan(RejectBookLoanReqDto request) throws Exception {
        requireRequest(request);
        HistoryValues history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(), request.getAuthAt());
        FinancialValues financial = financialValues(history, request.getNarration2(), request.getBranchCode(),
                request.getIden(), request.getAccountType(), request.getCustomerNo(), request.getRunNumber(),
                request.getCheckDigit(), request.getLoanAmount());
        validateFinancialRequest(financial);

        try (Connection connection = datasources.getConnection()) {
            history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                    request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(),
                    getBusinessAuthAt(connection, request.getLoanNo(), request.getLoanYear(), request.getAuthAt()));
            financial = financialValues(history, request.getNarration2(), request.getBranchCode(),
                    request.getIden(), request.getAccountType(), request.getCustomerNo(), request.getRunNumber(),
                    request.getCheckDigit(), request.getLoanAmount());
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
                statement.setString(3, financial.branchCode());
                statement.setString(4, financial.customerNo());
                requireOneRow(statement.executeUpdate(), "credit limit row to be updated");
            }
        }

        return decisionResponse("NEW", "REJECTED", "Book loan rejected successfully");
    }

    @Transactional(rollbackOn = Exception.class)
    public List<LoanDecisionResDto> rejectModifyLoan(RejectModifyLoanReqDto request) throws Exception {
        requireRequest(request);
        HistoryValues history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(), request.getAuthAt());
        validateHistoryRequest(history);

        try (Connection connection = datasources.getConnection()) {
            history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                    request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(),
                    getBusinessAuthAt(connection, request.getLoanNo(), request.getLoanYear(), request.getAuthAt()));
            RejectModifyLoanState pendingLoan = lockPendingModifyLoan(connection, history);
            AuthorizedLoanTerms authorizedTerms = getLastAuthorizedLoanTerms(connection, history);
            LoanFinancialCalculator.Values calculatedValues = LoanFinancialCalculator.calculate(
                    pendingLoan.grantDate(), pendingLoan.dealAmount(), pendingLoan.applicableRate(),
                    authorizedTerms.noOfDays());

            requireOneRow(insertRejectedModifyHistory(connection, history),
                    "rejected loan history row to be inserted");

            try (PreparedStatement statement =
                    connection.prepareStatement(authorizeLoan.rejectModifyLoanUpdateLoanSql())) {
                statement.setInt(1, authorizedTerms.noOfDays());
                statement.setDate(2, Date.valueOf(calculatedValues.maturityDate()));
                statement.setBigDecimal(3, calculatedValues.profitAmount());
                statement.setBigDecimal(4, calculatedValues.receivableAmount());
                statement.setString(5, authorizedTerms.documentRefNo());
                statement.setString(6, authorizedTerms.remarks());
                statement.setString(7, history.authBy());
                statement.setTimestamp(8, Timestamp.valueOf(history.authAt()));
                statement.setString(9, history.loanNo());
                statement.setString(10, history.loanYear());
                requireOneRow(statement.executeUpdate(), "pending loan modification row to be restored");
            }
        }

        return decisionResponse("ACTIVE", "REJECTED", "Loan modification rejected successfully");
    }

    private RejectModifyLoanState lockPendingModifyLoan(Connection connection, HistoryValues request)
            throws Exception {
        try (PreparedStatement statement =
                connection.prepareStatement(authorizeLoan.rejectModifyLoanLockSql())) {
            statement.setString(1, request.loanNo());
            statement.setString(2, request.loanYear());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalStateException("Loan was not found");
                }

                String loanOption = result.getString("loan_option");
                String loanStatus = result.getString("loan_status");
                String authStatus = result.getString("auth_status");
                if (!"MODIFY".equalsIgnoreCase(loanOption)
                        || !"ACTIVE".equalsIgnoreCase(loanStatus)
                        || !"PENDING".equalsIgnoreCase(authStatus)) {
                    throw new IllegalStateException("Loan is not pending modification");
                }

                Date grantDate = result.getDate("grant_date");
                BigDecimal dealAmount = result.getBigDecimal("deal_amount");
                BigDecimal applicableRate = result.getBigDecimal("applicable_rate");
                if (grantDate == null || dealAmount == null || applicableRate == null) {
                    throw new IllegalStateException("Loan calculation details are incomplete");
                }
                return new RejectModifyLoanState(
                        grantDate.toLocalDate(), dealAmount, applicableRate);
            }
        }
    }

    private AuthorizedLoanTerms getLastAuthorizedLoanTerms(Connection connection, HistoryValues request)
            throws Exception {
        try (PreparedStatement statement =
                connection.prepareStatement(authorizeLoan.rejectModifyLoanLastAuthorizedHistorySql())) {
            statement.setString(1, request.loanNo());
            statement.setString(2, request.loanYear());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalStateException("No prior authorized loan history is available to restore");
                }

                int noOfDays = result.getInt("no_of_days");
                if (result.wasNull() || noOfDays <= 0) {
                    throw new IllegalStateException("Prior authorized loan history has invalid no_of_days");
                }
                return new AuthorizedLoanTerms(
                        noOfDays, result.getString("document_ref_no"), result.getString("remarks"));
            }
        }
    }

    private int insertRejectedModifyHistory(Connection connection, HistoryValues request) throws Exception {
        try (PreparedStatement statement =
                connection.prepareStatement(authorizeLoan.rejectModifyLoanInsertHistorySql())) {
            statement.setString(1, request.authBy());
            statement.setTimestamp(2, Timestamp.valueOf(request.authAt()));
            statement.setTimestamp(3, Timestamp.valueOf(request.authAt()));
            statement.setString(4, request.loanNo());
            statement.setString(5, request.loanYear());
            return statement.executeUpdate();
        }
    }

    @Transactional(rollbackOn = Exception.class)
    public List<LoanDecisionResDto> rejectCancelLoan(RejectCancelLoanReqDto request) throws Exception {
        requireRequest(request);
        HistoryValues history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(), request.getAuthAt());
        FinancialValues financial = financialValues(history, request.getNarration2(), request.getBranchCode(),
                request.getIden(), request.getAccountType(), request.getCustomerNo(), request.getRunNumber(),
                request.getCheckDigit(), request.getLoanAmount());
        validateFinancialRequest(financial);

        try (Connection connection = datasources.getConnection()) {
            history = historyValues(request.getLoanNo(), request.getLoanYear(), request.getNoOfDays(),
                    request.getDocumentRefNo(), request.getRemarks(), request.getAuthBy(),
                    getBusinessAuthAt(connection, request.getLoanNo(), request.getLoanYear(), request.getAuthAt()));
            financial = financialValues(history, request.getNarration2(), request.getBranchCode(),
                    request.getIden(), request.getAccountType(), request.getCustomerNo(), request.getRunNumber(),
                    request.getCheckDigit(), request.getLoanAmount());
            requireOneRow(insertHistory(connection, authorizeLoan.rejectCancelLoanInsertHistorySql(), history),
                    "loan history row to be inserted");
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.rejectCancelLoanUpdateLoanSql())) {
                statement.setString(1, history.loanNo());
                statement.setString(2, history.loanYear());
                requireOneRow(statement.executeUpdate(), "loan row to be updated");
            }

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

            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.rejectCancelLoanUpdateCreditLimitSql())) {
                statement.setBigDecimal(1, financial.loanAmount());
                statement.setBigDecimal(2, financial.loanAmount());
                statement.setString(3, financial.branchCode());
                statement.setString(4, financial.customerNo());
                requireOneRow(statement.executeUpdate(), "credit limit row to be updated");
            }
        }

        return decisionResponse("NEW", "PENDING", "Loan cancellation rejected successfully");
    }

    private HistoryValues historyValues(String loanNo, String loanYear, Integer noOfDays, String documentRefNo,
            String remarks, String authBy, LocalDateTime authAt) {
        return new HistoryValues(loanNo, loanYear, noOfDays, documentRefNo, remarks, authBy, authAt);
    }

    private LocalDateTime getBusinessAuthAt(
            Connection connection, String loanNo, String loanYear, LocalDateTime requestedAuthAt) throws SQLException {
        String branchCode;
        try (PreparedStatement statement =
                    connection.prepareStatement(authorizeLoan.getLoanBranchCodeSql())) {
            statement.setString(1, loanNo);
            statement.setString(2, loanYear);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalStateException("Loan was not found");
                }
                branchCode = result.getString("branch_code");
            }
        }

        try (PreparedStatement statement = connection.prepareStatement(LoanBookQueries.GET_BUSINESS_DATE)) {
            statement.setString(1, branchCode);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalStateException("Business date is not configured for the loan branch");
                }
                Date businessDate = result.getDate("t_date");
                if (businessDate == null) {
                    throw new IllegalStateException("Business date is not configured for the loan branch");
                }
                return businessDate.toLocalDate().atTime(requestedAuthAt.toLocalTime());
            }
        }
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

    private void requireFourRows(int affectedRows, String description) {
        if (affectedRows != 4) {
            throw new IllegalStateException("Expected four " + description + ", got " + affectedRows);
        }
    }

    private List<LoanDecisionResDto> decisionResponse(String loanStatus, String authStatus, String message) {
        LoanDecisionResDto response = new LoanDecisionResDto();
        response.setLoanStatus(loanStatus);
        response.setAuthStatus(authStatus);
        response.setStatus(authStatus);
        response.setSuccess(true);
        response.setMessage(message);
        response.setMBoolean(false);
        return List.of(response);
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

    private record RejectModifyLoanState(
            LocalDate grantDate, BigDecimal dealAmount, BigDecimal applicableRate) {
    }

    private record AuthorizedLoanTerms(
            int noOfDays, String documentRefNo, String remarks) {
    }

    private record GlAccountBalance(
            String iden,
            String mainHead,
            String subHead1,
            String subHead2,
            String runNumber,
            String checkDigit,
            BigDecimal balance) {
    }
}