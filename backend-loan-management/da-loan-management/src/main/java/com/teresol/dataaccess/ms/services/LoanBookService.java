package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.loan.AccountTitleResponseDTO;
import com.teresol.dataaccess.ms.dto.loan.BaseRateResponseDTO;
import com.teresol.dataaccess.ms.dto.loan.BookLoanRequestDTO;
import com.teresol.dataaccess.ms.dto.loan.BookLoanResponseDTO;
import com.teresol.dataaccess.ms.dto.loan.LimitsInfoResponseDTO;
import com.teresol.dataaccess.ms.dto.loan.LoanBookRequestDTO;
import com.teresol.dataaccess.ms.querystores.LoanBookQueries;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class LoanBookService {

    private record Limit(String no, int year, BigDecimal outstanding) {
    }

    private record Rate(long id, BigDecimal value) {
    }

    private record Gl(String mainHead, String subHead1, String subHead2, String runNumber, String checkDigit) {
    }

    @Inject
    Datasources datasources;

    public AccountTitleResponseDTO getAccountTitle(LoanBookRequestDTO request) throws SQLException {
        if (!isValidAccount(request)) {
            return AccountTitleResponseDTO.error("Invalid Parameters");
        }
        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(LoanBookQueries.GET_ACCOUNT_TITLE)) {
            setAccount(statement, request);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return AccountTitleResponseDTO.error("Account number does not exist");
                }
                AccountTitleResponseDTO account = new AccountTitleResponseDTO();
                account.setAccountTitle(result.getString("account_title"));
                account.setCurrency(result.getString("currency"));
                account.setmBoolean(false);
                return account;
            }
        }
    }

    public LimitsInfoResponseDTO getLimitsInfo(LoanBookRequestDTO request) throws SQLException {
        if (!isValidAccount(request)) {
            return LimitsInfoResponseDTO.error("Invalid Parameters");
        }
        try (Connection connection = datasources.getConnection()) {
            try (PreparedStatement accountStatement = connection.prepareStatement(LoanBookQueries.GET_ACCOUNT)) {
                setAccount(accountStatement, request);
                try (ResultSet account = accountStatement.executeQuery()) {
                    if (!account.next()) {
                        return LimitsInfoResponseDTO.error("Account number does not exist");
                    }
                    if (!"PKR".equals(account.getString("currency"))) {
                        return LimitsInfoResponseDTO.error("Only PKR accounts are allowed");
                    }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(LoanBookQueries.GET_LIMITS_INFO)) {
                setCustomer(statement, request);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        return LimitsInfoResponseDTO.error("No active limit found for this customer");
                    }
                    LimitsInfoResponseDTO limits = new LimitsInfoResponseDTO();
                    limits.setLimitAmount(result.getBigDecimal("limit_amount"));
                    limits.setOutstandingLimit(result.getBigDecimal("outstanding_limit"));
                    limits.setUtilizedLimit(result.getBigDecimal("utilized_limit"));
                    limits.setmBoolean(false);
                    return limits;
                }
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
                rate.setmBoolean(false);
                rates.add(rate);
            }
            if (rates.isEmpty()) {
                rates.add(BaseRateResponseDTO.error("No base rate found"));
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

    private void setCustomer(PreparedStatement statement, LoanBookRequestDTO request) throws SQLException {
        statement.setString(1, request.getBranchCode());
        statement.setString(2, request.getCustomerNo());
    }

    // ----- Book loan (POST) -----

    // All writes succeed together or none do. An error response is never committed.
    public BookLoanResponseDTO bookLoan(BookLoanRequestDTO request) throws SQLException {
        String validationError = validateBookLoan(request);
        if (validationError != null) {
            return BookLoanResponseDTO.error(validationError);
        }
        try (Connection connection = datasources.getConnection()) {
            connection.setAutoCommit(false);
            boolean committed = false;
            try {
                BookLoanResponseDTO response = book(connection, request);
                if (!response.ismBoolean()) {
                    connection.commit();
                    committed = true;
                }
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
            throws SQLException {
        String branch = r.getBranchCode();
        BigDecimal amount = r.getDealAmount();

        if (!isAllowedMaker(connection, r)) {
            return BookLoanResponseDTO.error("User is not allowed to book loans for this branch");
        }
        LocalDate grantDate = getBusinessDate(connection, branch);
        if (grantDate == null) {
            return BookLoanResponseDTO.error("System date is not set for this branch");
        }
        String accountError = checkAccount(connection, r);
        if (accountError != null) {
            return BookLoanResponseDTO.error(accountError);
        }
        Limit limit = getLimit(connection, r);
        if (limit == null) {
            return BookLoanResponseDTO.error("No active limit found for this account");
        }
        if (amount.compareTo(limit.outstanding()) > 0) {
            return BookLoanResponseDTO.error("Deal amount exceeds the available limit");
        }
        Rate rate = getBaseRate(connection, r.getBaseType(), grantDate);
        if (rate == null) {
            return BookLoanResponseDTO.error("No base rate found for " + r.getBaseType());
        }
        List<Gl> gls = getAssetGls(connection, branch);
        if (gls.size() != 1) {
            return BookLoanResponseDTO.error("Exactly one Asset GL must be configured for this branch");
        }
        Gl gl = gls.get(0);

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
        if (nextLoan > 9999 || nextVoucher > 9999) {
            return BookLoanResponseDTO.error("Loan or voucher numbers are used up for this year");
        }
        String loanNo = String.format("%04d", nextLoan);
        String voucherNo = String.valueOf(nextVoucher);

        // 1. cm_loan
        LocalTime bookingTime = LocalTime.now();
        Timestamp createdAt = Timestamp.valueOf(LocalDateTime.of(grantDate, bookingTime));
        execute(connection, LoanBookQueries.INSERT_LOAN,
                loanNo, year, branch, r.getAccountType(), r.getCustomerNo(), r.getRunNumber(),
                r.getCheckDigit(), limit.no(), limit.year(), r.getDocumentRefNo(), r.getRemarks(),
                amount, r.getNoOfDays(), Date.valueOf(grantDate), Date.valueOf(maturityDate),
                rate.id(), r.getSpreadRate(), applicableRate, profit, receivable, r.getUserId(),
                createdAt);

        // 2. cm_loan_history
        execute(connection, LoanBookQueries.INSERT_LOAN_HISTORY, loanNo, year);

        // 3. credit_limit
        if (execute(connection, LoanBookQueries.UPDATE_LIMIT,
                amount, amount, limit.no(), limit.year(), amount) != 1) {
            return BookLoanResponseDTO.error("Deal amount exceeds the available limit");
        }

        // 4. account
        if (execute(connection, LoanBookQueries.UPDATE_ACCOUNT, amount, branch, r.getAccountType(),
                r.getCustomerNo(), r.getRunNumber(), r.getCheckDigit()) != 1) {
            return BookLoanResponseDTO.error("Account is not active");
        }

        // 5. gl_account
        if (execute(connection, LoanBookQueries.UPDATE_GL, amount, branch, gl.mainHead(), gl.subHead1(),
                gl.subHead2(), gl.runNumber(), gl.checkDigit()) != 1) {
            return BookLoanResponseDTO.error("Unable to update the Asset GL");
        }

        // 6. transaction_table: GL debit (minus), then customer credit (plus)
        String narration2 = loanNo + "/" + year;
        Time tranTime = Time.valueOf(bookingTime);
        execute(connection, LoanBookQueries.INSERT_GL_TRANSACTION,
                year, voucherNo, branch, gl.mainHead(), gl.subHead1(), gl.subHead2(), gl.runNumber(),
                gl.checkDigit(), amount.negate(), r.getDocumentRefNo(), narration2,
                Date.valueOf(grantDate), tranTime, r.getUserId());
        execute(connection, LoanBookQueries.INSERT_CUSTOMER_TRANSACTION,
                year, voucherNo, branch, r.getAccountType(), r.getCustomerNo(), r.getRunNumber(),
                r.getCheckDigit(), amount, r.getDocumentRefNo(), narration2,
                Date.valueOf(grantDate), tranTime, r.getUserId());

        BookLoanResponseDTO response = new BookLoanResponseDTO();
        response.setMessage("Loan booked, pending authorization");
        response.setLoanNo(loanNo);
        response.setLoanYear(year);
        response.setVoucherNo(voucherNo);
        response.setGrantDate(grantDate.toString());
        response.setMaturityDate(maturityDate.toString());
        response.setApplicableRate(applicableRate);
        response.setProfitAmount(profit);
        response.setReceivableAmount(receivable);
        response.setmBoolean(false);
        return response;
    }

    private boolean isAllowedMaker(Connection connection, BookLoanRequestDTO r) throws SQLException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.CHECK_MAKER,
                r.getUserId(), r.getBranchCode());
                ResultSet rs = statement.executeQuery()) {
            return rs.next();
        }
    }

    private LocalDate getBusinessDate(Connection connection, String branch) throws SQLException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_BUSINESS_DATE, branch);
                ResultSet rs = statement.executeQuery()) {
            return rs.next() ? rs.getDate("t_date").toLocalDate() : null;
        }
    }

    // Returns the error message, or null if the account can be used
    private String checkAccount(Connection connection, BookLoanRequestDTO r) throws SQLException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_ACCOUNT,
                r.getBranchCode(), r.getAccountType(), r.getCustomerNo(), r.getRunNumber(), r.getCheckDigit());
                ResultSet rs = statement.executeQuery()) {
            if (!rs.next()) {
                return "Account number does not exist";
            }
            if (!"ACTIVE".equals(rs.getString("status"))) {
                return "Account is not active";
            }
            if (!"PKR".equals(rs.getString("currency"))) {
                return "Only PKR accounts are allowed";
            }
            return null;
        }
    }

    private Limit getLimit(Connection connection, BookLoanRequestDTO r) throws SQLException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_LIMIT_FOR_BOOKING,
                r.getBranchCode(), r.getCustomerNo());
                ResultSet rs = statement.executeQuery()) {
            return rs.next()
                    ? new Limit(rs.getString("limit_no"), rs.getInt("limit_year"),
                            rs.getBigDecimal("outstanding_limit"))
                    : null;
        }
    }

    private Rate getBaseRate(Connection connection, String baseType, LocalDate date) throws SQLException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_BASE_RATE,
                baseType, Date.valueOf(date), Date.valueOf(date));
                ResultSet rs = statement.executeQuery()) {
            return rs.next() ? new Rate(rs.getLong("rate_id"), rs.getBigDecimal("rate_value")) : null;
        }
    }

    private List<Gl> getAssetGls(Connection connection, String branch) throws SQLException {
        try (PreparedStatement statement = prepare(connection, LoanBookQueries.GET_ASSET_GL, branch);
                ResultSet rs = statement.executeQuery()) {
            List<Gl> gls = new ArrayList<>();
            while (rs.next()) {
                gls.add(new Gl(rs.getString("main_head"), rs.getString("sub_head_1"),
                        rs.getString("sub_head_2"), rs.getString("run_number"), rs.getString("check_digit")));
            }
            return gls;
        }
    }

    private int nextNumber(Connection connection, String sql, int year) throws SQLException {
        try (PreparedStatement statement = prepare(connection, sql, year);
                ResultSet rs = statement.executeQuery()) {
            rs.next();
            return rs.getInt(1);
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

    private String validateBookLoan(BookLoanRequestDTO request) {
        if (request == null) {
            return "Request body is required";
        }
        if (!matches(request.getBranchCode(), "[0-9]{4}")
                || !matches(request.getAccountType(), "[0-9]{4}")
                || !matches(request.getCustomerNo(), "[0-9]{6}")
                || !matches(request.getRunNumber(), "[0-9]{2}")
                || !matches(request.getCheckDigit(), "[0-9]")) {
            return "branchCode (4), accountType (4), customerNo (6), runNumber (2) and checkDigit (1) must be digits";
        }
        if (isBlankOrLong(request.getUserId(), 30)) {
            return "userId is required, at most 30 characters";
        }
        if (isBlankOrLong(request.getDocumentRefNo(), 12)) {
            return "documentRefNo is required, at most 12 characters";
        }
        if (isBlankOrLong(request.getRemarks(), 250)) {
            return "remarks is required, at most 250 characters";
        }
        BigDecimal amount = request.getDealAmount();
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(new BigDecimal("999999999999.99")) > 0) {
            return "dealAmount must be above 0, with at most 12 digits and 2 decimals";
        }
        if (request.getNoOfDays() == null || request.getNoOfDays() < 1 || request.getNoOfDays() > 999) {
            return "noOfDays must be between 1 and 999";
        }
        if (isBlankOrLong(request.getBaseType(), 30)) {
            return "baseType is required";
        }
        BigDecimal spread = request.getSpreadRate();
        if (spread == null || spread.signum() < 0 || spread.stripTrailingZeros().scale() > 2
                || spread.compareTo(new BigDecimal("99.99")) > 0) {
            return "spreadRate must be between 0 and 99.99, with at most 2 decimals";
        }
        return null;
    }

    private boolean isValidAccount(LoanBookRequestDTO request) {
        return request != null
                && isDigits(request.getBranchCode())
                && isDigits(request.getAccountType())
                && isDigits(request.getCustomerNo())
                && isDigits(request.getRunNumber())
                && isDigits(request.getCheckDigit());
    }

    private static boolean isDigits(String value) {
        return value != null && value.matches("[0-9]{1,10}");
    }

    private static boolean matches(String value, String regex) {
        return value != null && value.matches(regex);
    }

    private static boolean isBlankOrLong(String value, int max) {
        return value == null || value.isBlank() || value.length() > max;
    }
}