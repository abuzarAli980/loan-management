package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.AccountTitleResponseDTO;
import com.teresol.dataaccess.ms.dto.BaseRateResponseDTO;
import com.teresol.dataaccess.ms.dto.BookLoanRequestDTO;
import com.teresol.dataaccess.ms.dto.BookLoanResponseDTO;
import com.teresol.dataaccess.ms.dto.LimitsInfoResponseDTO;
import com.teresol.dataaccess.ms.dto.LoanBookRequestDTO;
import com.teresol.dataaccess.ms.querystores.LoanBookQueries;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class LoanBookService {

    public static class BookLoanException extends Exception {
        private final int status;

        public BookLoanException(int status, String message) {
            super(message);
            this.status = status;
        }

        public int getStatus() {
            return status;
        }
    }

    private record Limit(String no, int year) {
    }

    private record Rate(long id, BigDecimal value) {
    }

    private record Gl(String mainHead, String subHead1, String subHead2, String runNumber, String checkDigit) {
    }

    @Inject
    Datasources datasources;

    /** Returns null if the account does not exist. */
    public AccountTitleResponseDTO getAccountTitle(LoanBookRequestDTO request) throws SQLException {
        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(LoanBookQueries.GET_ACCOUNT_TITLE)) {
            setAccount(statement, request);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                AccountTitleResponseDTO account = new AccountTitleResponseDTO();
                account.setAccountTitle(result.getString("account_title"));
                account.setCurrency(result.getString("currency"));
                return account;
            }
        }
    }

    /** Returns null if the account has no active limit. */
    public LimitsInfoResponseDTO getLimitsInfo(LoanBookRequestDTO request) throws SQLException {
        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(LoanBookQueries.GET_LIMITS_INFO)) {
            setAccount(statement, request);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                LimitsInfoResponseDTO limits = new LimitsInfoResponseDTO();
                limits.setLimitAmount(result.getBigDecimal("limit_amount"));
                limits.setOutstandingLimit(result.getBigDecimal("outstanding_limit"));
                limits.setUtilizedLimit(result.getBigDecimal("utilized_limit"));
                return limits;
            }
        }
    }

    public List<BaseRateResponseDTO> getAllBaseRate() throws SQLException {
        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(LoanBookQueries.GET_ALL_BASE_RATE);
                ResultSet result = statement.executeQuery()) {

            List<BaseRateResponseDTO> rates = new ArrayList<>();
            while (result.next()) {
                BaseRateResponseDTO rate = new BaseRateResponseDTO();
                rate.setBaseType(result.getString("base_type"));
                rate.setRateValue(result.getBigDecimal("rate_value"));
                rates.add(rate);
            }
            return rates;
        }
    }

    private void setAccount(PreparedStatement statement, LoanBookRequestDTO request) throws SQLException {
        statement.setString(1, request.getBranchCode());
        statement.setString(2, request.getAccountType());
        statement.setString(3, request.getCustomerNo());
        statement.setString(4, request.getRunNumber());
        statement.setString(5, request.getCheckDigit());
    }

    // ----- Book loan (POST) -----

    // All writes succeed together or none do
    public BookLoanResponseDTO bookLoan(BookLoanRequestDTO request) throws SQLException, BookLoanException {
        try (Connection connection = datasources.getConnection()) {
            connection.setAutoCommit(false);
            boolean committed = false;
            try {
                BookLoanResponseDTO response = book(connection, request);
                connection.commit();
                committed = true;
                return response;
            } finally {
                if (!committed) {
                    connection.rollback();
                }
                connection.setAutoCommit(true);
            }
        }
    }

    private BookLoanResponseDTO book(Connection connection, BookLoanRequestDTO r)
            throws SQLException, BookLoanException {
        String branch = r.getBranchCode();
        BigDecimal amount = r.getDealAmount();

        checkMaker(connection, r);
        LocalDate grantDate = getBusinessDate(connection, branch);
        checkAccount(connection, r);
        Limit limit = getLimit(connection, r);
        Rate rate = getBaseRate(connection, r.getBaseType(), grantDate);
        Gl gl = getAssetGl(connection, branch);

        int year = grantDate.getYear();
        LocalDate maturityDate = grantDate.plusDays(r.getNoOfDays());
        BigDecimal applicableRate = rate.value().add(r.getSpreadRate());
        BigDecimal profit = amount.multiply(applicableRate)
                .multiply(BigDecimal.valueOf(r.getNoOfDays()))
                .divide(BigDecimal.valueOf(36500), 2, RoundingMode.HALF_UP);
        BigDecimal receivable = amount.add(profit);

        // Held until commit, so two requests cannot take the same numbers
        try (PreparedStatement lock = connection.prepareStatement(LoanBookQueries.LOCK_LOAN_TABLE)) {
            lock.execute();
        }
        int nextLoan = nextNumber(connection, LoanBookQueries.NEXT_LOAN_NO, year);
        int nextVoucher = nextNumber(connection, LoanBookQueries.NEXT_VOUCHER_NO, year);
        String loanNo = String.format("%04d", nextLoan);
        String voucherNo = String.valueOf(nextVoucher);

        // 1. cm_loan
        execute(connection, LoanBookQueries.INSERT_LOAN,
                loanNo, year, branch, r.getAccountType(), r.getCustomerNo(), r.getRunNumber(),
                r.getCheckDigit(), limit.no(), limit.year(), r.getDocumentRefNo(), r.getRemarks(),
                amount, r.getNoOfDays(), Date.valueOf(grantDate), Date.valueOf(maturityDate),
                rate.id(), r.getSpreadRate(), applicableRate, profit, receivable, r.getUserId());

        // 2. cm_loan_history
        execute(connection, LoanBookQueries.INSERT_LOAN_HISTORY, loanNo, year);

        // 3. credit_limit
        if (execute(connection, LoanBookQueries.UPDATE_LIMIT,
                amount, amount, limit.no(), limit.year(), amount) != 1) {
            throw new BookLoanException(422, "Deal amount exceeds the available limit");
        }

        // 4. account
        if (execute(connection, LoanBookQueries.UPDATE_ACCOUNT, amount, branch, r.getAccountType(),
                r.getCustomerNo(), r.getRunNumber(), r.getCheckDigit()) != 1) {
            throw new BookLoanException(422, "Account is not active");
        }

        // 5. gl_account
        if (execute(connection, LoanBookQueries.UPDATE_GL, amount, branch, gl.mainHead(), gl.subHead1(),
                gl.subHead2(), gl.runNumber(), gl.checkDigit()) != 1) {
            throw new BookLoanException(500, "Unable to update the Asset GL");
        }

        // 6. transaction_table: GL debit (minus), then customer credit (plus)
        String narration2 = loanNo + "/" + year;
        execute(connection, LoanBookQueries.INSERT_GL_TRANSACTION,
                year, voucherNo, branch, gl.mainHead(), gl.subHead1(), gl.subHead2(), gl.runNumber(),
                gl.checkDigit(), amount.negate(), r.getDocumentRefNo(), narration2,
                Date.valueOf(grantDate), r.getUserId());
        execute(connection, LoanBookQueries.INSERT_CUSTOMER_TRANSACTION,
                year, voucherNo, branch, r.getAccountType(), r.getCustomerNo(), r.getRunNumber(),
                r.getCheckDigit(), amount, r.getDocumentRefNo(), narration2,
                Date.valueOf(grantDate), r.getUserId());

        BookLoanResponseDTO response = new BookLoanResponseDTO("Loan booked, pending authorization");
        response.setLoanNo(loanNo);
        response.setLoanYear(year);
        response.setVoucherNo(voucherNo);
        response.setGrantDate(grantDate.toString());
        response.setMaturityDate(maturityDate.toString());
        response.setApplicableRate(applicableRate);
        response.setProfitAmount(profit);
        response.setReceivableAmount(receivable);
        return response;
    }

    private void checkMaker(Connection connection, BookLoanRequestDTO r)
            throws SQLException, BookLoanException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.CHECK_MAKER,
                r.getUserId(), r.getBranchCode());
                ResultSet rs = statement.executeQuery()) {
            if (!rs.next()) {
                throw new BookLoanException(403, "User is not allowed to book loans for this branch");
            }
        }
    }

    private LocalDate getBusinessDate(Connection connection, String branch)
            throws SQLException, BookLoanException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_BUSINESS_DATE, branch);
                ResultSet rs = statement.executeQuery()) {
            if (!rs.next()) {
                throw new BookLoanException(422, "System date is not set for this branch");
            }
            return rs.getDate("t_date").toLocalDate();
        }
    }

    private void checkAccount(Connection connection, BookLoanRequestDTO r)
            throws SQLException, BookLoanException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_ACCOUNT,
                r.getBranchCode(), r.getAccountType(), r.getCustomerNo(), r.getRunNumber(), r.getCheckDigit());
                ResultSet rs = statement.executeQuery()) {
            if (!rs.next()) {
                throw new BookLoanException(404, "Account number does not exist");
            }
            if (!"ACTIVE".equals(rs.getString("status"))) {
                throw new BookLoanException(422, "Account is not active");
            }
            if (!"PKR".equals(rs.getString("currency"))) {
                throw new BookLoanException(422, "Only PKR accounts are allowed");
            }
        }
    }

    private Limit getLimit(Connection connection, BookLoanRequestDTO r)
            throws SQLException, BookLoanException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_LIMIT_FOR_BOOKING,
                r.getBranchCode(), r.getAccountType(), r.getCustomerNo(), r.getRunNumber(), r.getCheckDigit());
                ResultSet rs = statement.executeQuery()) {
            if (!rs.next()) {
                throw new BookLoanException(404, "No active limit found for this account");
            }
            if (r.getDealAmount().compareTo(rs.getBigDecimal("outstanding_limit")) > 0) {
                throw new BookLoanException(422, "Deal amount exceeds the available limit");
            }
            return new Limit(rs.getString("limit_no"), rs.getInt("limit_year"));
        }
    }

    private Rate getBaseRate(Connection connection, String baseType, LocalDate date)
            throws SQLException, BookLoanException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_BASE_RATE,
                baseType, Date.valueOf(date), Date.valueOf(date));
                ResultSet rs = statement.executeQuery()) {
            if (!rs.next()) {
                throw new BookLoanException(422, "No base rate found for " + baseType);
            }
            return new Rate(rs.getLong("rate_id"), rs.getBigDecimal("rate_value"));
        }
    }

    private Gl getAssetGl(Connection connection, String branch) throws SQLException, BookLoanException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_ASSET_GL, branch);
                ResultSet rs = statement.executeQuery()) {
            if (!rs.next()) {
                throw new BookLoanException(422, "Asset GL is not configured for this branch");
            }
            Gl gl = new Gl(rs.getString("main_head"), rs.getString("sub_head_1"),
                    rs.getString("sub_head_2"), rs.getString("run_number"), rs.getString("check_digit"));
            if (rs.next()) {
                throw new BookLoanException(422, "More than one Asset GL is configured for this branch");
            }
            return gl;
        }
    }

    private int nextNumber(Connection connection, String sql, int year)
            throws SQLException, BookLoanException {
        try (PreparedStatement statement = prepare(connection, sql, year);
                ResultSet rs = statement.executeQuery()) {
            rs.next();
            int next = rs.getInt(1);
            if (next > 9999) {
                throw new BookLoanException(422, "Loan or voucher numbers are used up for this year");
            }
            return next;
        }
    }

    private int execute(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = prepare(connection, sql, values)) {
            return statement.executeUpdate();
        }
    }

    private PreparedStatement prepare(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
        return statement;
    }
}