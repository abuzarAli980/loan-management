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
import java.util.ArrayList;
import java.util.List;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.authorize.SettlementVoucherReqDto;
import com.teresol.dataaccess.ms.dto.authorize.VoucherEntryResDto;
import com.teresol.dataaccess.ms.dto.loan.LoanSettlementRequestDTO;
import com.teresol.dataaccess.ms.dto.loan.LoanSettlementResponseDTO;
import com.teresol.dataaccess.ms.dto.loan.LoanSettlementResultDTO;
import com.teresol.dataaccess.ms.querystores.LoanSettlementQueries;
import com.teresol.dataaccess.ms.util.BalanceHashUtil;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@RequestScoped
public class LoanSettlementService {

    private static final String CUSTOMER_DEBIT = "Loan settlement - Customer debit";
    private static final String ASSET_CREDIT = "Loan settlement - Asset GL credit";
    private static final String INCOME_CREDIT = "Loan settlement - Income GL credit";

    @Inject
    Datasources datasources;

    @Inject
    BalanceHashUtil balanceHashUtil;

    @Inject
    Logger logger;

    public List<LoanSettlementResponseDTO> settleMaturedLoans(LoanSettlementRequestDTO request) {
        String validationError = validateRequest(request);
        if (validationError != null) {
            return List.of(LoanSettlementResponseDTO.error(validationError));
        }

        String branchCode = request.getBranchCode().trim();
        String postBy = request.getPostBy().trim();
        LocalDate currentDate = request.getCurrentDate();
        LoanSettlementResponseDTO response = new LoanSettlementResponseDTO();

        try (Connection connection = datasources.getConnection()) {
            connection.setAutoCommit(false);
            try {
                List<LoanRecord> loans = getMaturedLoans(connection, branchCode, currentDate);
                lockTransactionTable(connection);

                for (LoanRecord loan : loans) {
                    if (!branchCode.equals(loan.branchCode())) {
                        throw new SQLException("Matured-loan query returned a different branch");
                    }
                    LoanSettlementResultDTO result = settleLoan(connection, loan, currentDate, postBy);
                    response.getResults().add(result);
                    if ("PAID".equals(result.getStatus())) {
                        response.setPaidCount(response.getPaidCount() + 1);
                    } else {
                        response.setSkippedCount(response.getSkippedCount() + 1);
                    }
                }

                connection.commit();
                response.setmBoolean(false);
                return List.of(response);
            } catch (SQLException e) {
                rollback(connection, e);
                logger.error("Unable to settle matured loans", e);
                return List.of(LoanSettlementResponseDTO.error("Unable to settle matured loans"));
            } catch (RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            logger.error("Unable to start matured-loan settlement", e);
            return List.of(LoanSettlementResponseDTO.error("Unable to settle matured loans"));
        }
    }

    public List<VoucherEntryResDto> getSettlementVoucherEntries(SettlementVoucherReqDto request)
            throws SQLException {
        if (request == null || request.getVoucherYear() == null
                || request.getVoucherYear() < 1 || request.getVoucherYear() > 9999
                || request.getVoucherNo() == null
                || !request.getVoucherNo().trim().matches("[0-9]{1,4}")) {
            throw new IllegalArgumentException("voucher_year and a 1 to 4 digit voucher_no are required");
        }

        List<VoucherEntryResDto> entries = new ArrayList<>();
        try (Connection connection = datasources.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(LoanSettlementQueries.GET_SETTLEMENT_VOUCHER_ENTRIES)) {
            statement.setInt(1, request.getVoucherYear());
            statement.setString(2, request.getVoucherNo().trim());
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

    private String validateRequest(LoanSettlementRequestDTO request) {
        if (request == null) {
            return "Request is required";
        }
        String branchCode = request.getBranchCode() == null ? "" : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            return "branch_code must be 1 to 4 letters or digits";
        }
        if (request.getCurrentDate() == null) {
            return "current_date is required";
        }
        String postBy = request.getPostBy() == null ? "" : request.getPostBy().trim();
        if (postBy.isEmpty() || postBy.length() > 30) {
            return "post_by is required and must be at most 30 characters";
        }
        return null;
    }

    private List<LoanRecord> getMaturedLoans(Connection connection, String branchCode, LocalDate currentDate)
            throws SQLException {
        List<LoanRecord> loans = new ArrayList<>();
        try (PreparedStatement statement =
                connection.prepareStatement(LoanSettlementQueries.GET_MATURED_ACTIVE_LOANS)) {
            statement.setString(1, branchCode);
            statement.setDate(2, Date.valueOf(currentDate));
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    loans.add(new LoanRecord(
                            result.getString("loan_no"),
                            result.getShort("loan_year"),
                            result.getString("branch_code"),
                            result.getString("account_type"),
                            result.getString("customer_no"),
                            result.getString("run_number"),
                            result.getString("check_digit"),
                            result.getBigDecimal("deal_amount"),
                            result.getBigDecimal("profit_amount"),
                            result.getBigDecimal("receivable_amount"),
                            result.getShort("no_of_days"),
                            result.getString("document_ref_no")));
                }
            }
        }
        return loans;
    }

    private LoanSettlementResultDTO settleLoan(
            Connection connection, LoanRecord loan, LocalDate currentDate, String postBy) throws SQLException {
        LoanSettlementResultDTO result = new LoanSettlementResultDTO();
        result.setLoanNo(loan.loanNo());
        result.setLoanYear(loan.loanYear());

        validateAmounts(loan);
        CustomerAccount account = getCustomerAccount(connection, loan);
        if (account == null) {
            return skipped(result, "Customer account was not found");
        }
        if (!"ACTIVE".equalsIgnoreCase(account.status())) {
            return skipped(result, "Customer account is not active");
        }
        if (account.ledgerBalance() == null) {
            throw new SQLException("Customer ledger balance is missing for loan " + loan.loanNo());
        }
        if (account.ledgerBalance().compareTo(loan.receivableAmount()) < 0) {
            return skipped(result, "Insufficient customer ledger balance");
        }
        if (account.currency() == null || account.currency().isBlank()) {
            throw new SQLException("Customer account currency is missing for loan " + loan.loanNo());
        }

        GlAccount assetGl = getGlAccount(connection, loan.branchCode(), "A", account.currency());
        GlAccount incomeGl = getGlAccount(connection, loan.branchCode(), "I", account.currency());
        if (assetGl == null || incomeGl == null) {
            throw new SQLException("Asset or income GL account was not found for loan " + loan.loanNo());
        }
        if (assetGl.balance() == null || incomeGl.balance() == null) {
            throw new SQLException("GL balance is missing for loan " + loan.loanNo());
        }

        int voucherYear = currentDate.getYear();
        String voucherNo = getNextVoucherNo(connection, voucherYear);
        int firstTranNo = getNextTranNo(connection, loan.loanNo() + "/" + loan.loanYear());

        updateCustomerBalance(connection, loan, account);
        updateGlBalance(connection, loan.dealAmount(), assetGl, loan.branchCode());
        updateGlBalance(connection, loan.profitAmount(), incomeGl, loan.branchCode());
        insertTransaction(connection, loan, null, loan.receivableAmount().negate(), account.currency(),
                currentDate, postBy, voucherYear, voucherNo, firstTranNo, "36036", CUSTOMER_DEBIT, false);
        insertTransaction(connection, loan, assetGl, loan.dealAmount(), account.currency(),
                currentDate, postBy, voucherYear, voucherNo, firstTranNo + 1, "86036", ASSET_CREDIT, true);
        insertTransaction(connection, loan, incomeGl, loan.profitAmount(), account.currency(),
                currentDate, postBy, voucherYear, voucherNo, firstTranNo + 2, "86036", INCOME_CREDIT, true);
        updateLoanStatus(connection, loan, currentDate);
        insertHistory(connection, loan, getNextHistorySequence(connection, loan), currentDate);

        result.setStatus("PAID");
        result.setVoucherNo(voucherNo);
        result.setVoucherYear(voucherYear);
        return result;
    }

    private void validateAmounts(LoanRecord loan) throws SQLException {
        if (loan.dealAmount() == null || loan.dealAmount().signum() <= 0
                || loan.profitAmount() == null || loan.profitAmount().signum() < 0
                || loan.receivableAmount() == null || loan.receivableAmount().signum() <= 0
                || loan.dealAmount().add(loan.profitAmount()).compareTo(loan.receivableAmount()) != 0) {
            throw new SQLException("Loan amounts are missing or unbalanced for loan " + loan.loanNo());
        }
    }

    private CustomerAccount getCustomerAccount(Connection connection, LoanRecord loan) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanSettlementQueries.GET_CUSTOMER_ACCOUNT)) {
            statement.setString(1, loan.branchCode());
            statement.setString(2, loan.accountType());
            statement.setString(3, loan.customerNo());
            statement.setString(4, loan.runNumber());
            statement.setString(5, loan.checkDigit());
            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? new CustomerAccount(
                                result.getString("status"),
                                result.getString("currency"),
                                result.getBigDecimal("ledger_balance"))
                        : null;
            }
        }
    }

    private GlAccount getGlAccount(Connection connection, String branchCode, String iden, String currency)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanSettlementQueries.GET_GL_ACCOUNT)) {
            statement.setString(1, branchCode);
            statement.setString(2, iden);
            statement.setString(3, currency);
            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? new GlAccount(
                                result.getString("iden"),
                                result.getString("main_head"),
                                result.getString("sub_head_1"),
                                result.getString("sub_head_2"),
                                result.getString("run_number"),
                                result.getString("check_digit"),
                                result.getString("currency"),
                                result.getBigDecimal("balance"))
                        : null;
            }
        }
    }

    private void updateCustomerBalance(Connection connection, LoanRecord loan, CustomerAccount account)
            throws SQLException {
        if (account.ledgerBalance() == null) {
            throw new SQLException("Customer account ledger balance is null");
        }
        BigDecimal updatedBalance = account.ledgerBalance().subtract(loan.receivableAmount());
        String accountHash = balanceHashUtil.computeAccountHash(
                loan.branchCode(), loan.accountType(), loan.customerNo(), loan.runNumber(),
                loan.checkDigit(), updatedBalance);
        try (PreparedStatement statement =
                connection.prepareStatement(LoanSettlementQueries.UPDATE_CUSTOMER_BALANCE)) {
            statement.setBigDecimal(1, updatedBalance);
            statement.setString(2, accountHash);
            statement.setString(3, loan.branchCode());
            statement.setString(4, loan.accountType());
            statement.setString(5, loan.customerNo());
            statement.setString(6, loan.runNumber());
            statement.setString(7, loan.checkDigit());
            statement.setBigDecimal(8, loan.receivableAmount());
            requireOneUpdated(statement.executeUpdate(), "customer account balance");
        }
    }

    private void updateGlBalance(Connection connection, BigDecimal amount, GlAccount gl, String branchCode)
            throws SQLException {
        if (gl.balance() == null) {
            throw new SQLException("GL balance is null");
        }
        BigDecimal updatedBalance = gl.balance().add(amount);
        String glHash = balanceHashUtil.computeGlHash(
                branchCode, gl.iden(), gl.mainHead(), gl.subHead1(), gl.subHead2(),
                gl.runNumber(), gl.checkDigit(), updatedBalance);
        try (PreparedStatement statement = connection.prepareStatement(LoanSettlementQueries.UPDATE_GL_BALANCE)) {
            statement.setBigDecimal(1, updatedBalance);
            statement.setString(2, glHash);
            statement.setString(3, branchCode);
            statement.setString(4, gl.iden());
            statement.setString(5, gl.mainHead());
            statement.setString(6, gl.subHead1());
            statement.setString(7, gl.subHead2());
            statement.setString(8, gl.runNumber());
            statement.setString(9, gl.checkDigit());
            statement.setString(10, gl.currency());
            requireOneUpdated(statement.executeUpdate(), "GL balance");
        }
    }

    private void updateLoanStatus(Connection connection, LoanRecord loan, LocalDate currentDate)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanSettlementQueries.UPDATE_LOAN_STATUS)) {
            statement.setString(1, loan.loanNo());
            statement.setShort(2, loan.loanYear());
            statement.setString(3, loan.branchCode());
            statement.setDate(4, Date.valueOf(currentDate));
            requireOneUpdated(statement.executeUpdate(), "loan status");
        }
    }

    private void insertHistory(Connection connection, LoanRecord loan, int sequence, LocalDate currentDate)
            throws SQLException {
        Timestamp loggedAt = Timestamp.valueOf(LocalDateTime.of(currentDate, LocalTime.now()));
        try (PreparedStatement statement = connection.prepareStatement(LoanSettlementQueries.INSERT_HISTORY)) {
            statement.setInt(1, sequence);
            statement.setTimestamp(2, loggedAt);
            statement.setString(3, loan.loanNo());
            statement.setShort(4, loan.loanYear());
            statement.setString(5, loan.branchCode());
            requireOneUpdated(statement.executeUpdate(), "loan history");
        }
    }

    private void insertTransaction(
            Connection connection, LoanRecord loan, GlAccount gl, BigDecimal amount, String currency,
            LocalDate currentDate, String postBy, int voucherYear, String voucherNo, int tranNo,
            String tranCode, String narration, boolean glTransaction) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanSettlementQueries.INSERT_TRANSACTION)) {
            statement.setInt(1, voucherYear);
            statement.setString(2, voucherNo);
            statement.setInt(3, tranNo);
            statement.setString(4, tranCode);
            statement.setString(5, loan.branchCode());
            setNullableString(statement, 6, glTransaction ? null : loan.accountType());
            setNullableString(statement, 7, glTransaction ? null : loan.customerNo());
            setNullableString(statement, 8, glTransaction ? null : loan.runNumber());
            setNullableString(statement, 9, glTransaction ? null : loan.checkDigit());
            setNullableString(statement, 10, glTransaction ? gl.iden() : null);
            setNullableString(statement, 11, glTransaction ? gl.mainHead() : null);
            setNullableString(statement, 12, glTransaction ? gl.subHead1() : null);
            setNullableString(statement, 13, glTransaction ? gl.subHead2() : null);
            setNullableString(statement, 14, glTransaction ? gl.runNumber() : null);
            setNullableString(statement, 15, glTransaction ? gl.checkDigit() : null);
            statement.setBigDecimal(16, amount);
            statement.setString(17, currency);
            statement.setString(18, loan.documentRefNo());
            statement.setString(19, loan.loanNo() + "/" + loan.loanYear());
            statement.setString(20, narration);
            statement.setNull(21, Types.VARCHAR);
            statement.setDate(22, Date.valueOf(currentDate));
            statement.setTime(23, Time.valueOf(LocalTime.now()));
            statement.setString(24, postBy);
            statement.setString(25, postBy);
            statement.setDate(26, Date.valueOf(currentDate));
            requireOneUpdated(statement.executeUpdate(), "settlement transaction");
        }
    }

    private String getNextVoucherNo(Connection connection, int voucherYear) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanSettlementQueries.NEXT_VOUCHER_NO)) {
            statement.setInt(1, voucherYear);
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

    private int getNextTranNo(Connection connection, String narration2) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LoanSettlementQueries.NEXT_TRAN_NO)) {
            statement.setString(1, narration2);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Next transaction number could not be generated");
                }
                int nextTranNo = result.getInt("next_tran_no");
                if (nextTranNo < 1 || nextTranNo > Integer.MAX_VALUE - 2) {
                    throw new SQLException("Transaction number limit reached");
                }
                return nextTranNo;
            }
        }
    }

    private int getNextHistorySequence(Connection connection, LoanRecord loan) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanSettlementQueries.NEXT_HISTORY_SEQUENCE)) {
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

    private void lockTransactionTable(Connection connection) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(LoanSettlementQueries.LOCK_TRANSACTION_TABLE)) {
            statement.execute();
        }
    }

    private LoanSettlementResultDTO skipped(LoanSettlementResultDTO result, String reason) {
        result.setStatus("SKIPPED");
        result.setReason(reason);
        return result;
    }

    private void setNullableString(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }

    private void requireOneUpdated(int rows, String entity) throws SQLException {
        if (rows != 1) {
            throw new SQLException("Expected one " + entity + " row to be updated, but found " + rows);
        }
    }

    private void rollback(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
            logger.error("Failed to roll back matured-loan settlement", rollbackError);
        }
    }

    private record LoanRecord(
            String loanNo,
            short loanYear,
            String branchCode,
            String accountType,
            String customerNo,
            String runNumber,
            String checkDigit,
            BigDecimal dealAmount,
            BigDecimal profitAmount,
            BigDecimal receivableAmount,
            short noOfDays,
            String documentRefNo) {
    }

    private record CustomerAccount(String status, String currency, BigDecimal ledgerBalance) {
    }

    private record GlAccount(
            String iden,
            String mainHead,
            String subHead1,
            String subHead2,
            String runNumber,
            String checkDigit,
            String currency,
            BigDecimal balance) {
    }
}
