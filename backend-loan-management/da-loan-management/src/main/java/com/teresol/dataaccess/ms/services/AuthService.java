package com.teresol.dataaccess.ms.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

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
        if (request == null || request.getLoanOption() == null) {
            throw new IllegalArgumentException("loanOption is required");
        }
        if (request.getAuthStatus() == null) {
            throw new IllegalArgumentException("authStatus is required");
        }

        List<LoanListResDto> results = new ArrayList<>();
        String sql = authorizeLoan.getLoanListSql();

        try (Connection connection = datasources.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, request.getLoanOption());
            statement.setString(2, request.getAuthStatus());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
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
                    results.add(response);
                } else {
                    LoanListResDto response = new LoanListResDto();
                    response.setErrorMessage("No loan found for the supplied loanOption and authStatus");
                    results.add(response);
                }
            }
        }

        return results;
    }

    public List<GlAccountResDto> getGlAccounts(GlAccountReqDto request) throws Exception {
        if (request == null || request.getBranchCode() == null) {
            throw new IllegalArgumentException("branchCode is required");
        }

        List<GlAccountResDto> results = new ArrayList<>();
        String sql = authorizeLoan.getGlAccountsSql();

        try (Connection connection = datasources.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, request.getBranchCode());

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    GlAccountResDto response = new GlAccountResDto();
                    response.setIden(rs.getString("iden"));
                    response.setMainHead(rs.getString("main_head"));
                    response.setSubHead1(rs.getString("sub_head_1"));
                    response.setSubHead2(rs.getString("sub_head_2"));
                    response.setRunNumber(rs.getString("run_number"));
                    response.setCheckDigit(rs.getString("check_digit"));
                    results.add(response);
                }
            }
        }

        return results;
    }

    public List<LoanInfoResDto> getLoanInfo(LoanInfoReqDto request) throws Exception {
        if (request == null || request.getLoanNo() == null) {
            throw new IllegalArgumentException("Loan No is required");
        }
        if (request == null || request.getLoanYear() == null) {
            throw new IllegalArgumentException("Loan Year is required");
        }

        List<LoanInfoResDto> results = new ArrayList<>();
        String sql = authorizeLoan.getLoanInfoSql();

        try (Connection connection = datasources.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, request.getLoanNo());
            statement.setString(2, request.getLoanYear());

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
                    results.add(response);
                } else {
                    LoanInfoResDto response = new LoanInfoResDto();
                    response.setErrorMessage("No loan found for the supplied loan no and loan year");
                    results.add(response);
                }
            }
        }

        return results;
    }

    @Transactional(rollbackOn = Exception.class)
    public AuthBookResDto authorizeBookLoan(AuthBookReqDto request) throws Exception {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        if (request.getLoanNo() == null
                || request.getLoanYear() == null
                || request.getAuthBy() == null || request.getAuthBy().isBlank()
                || request.getAuthAt() == null
                || request.getNarration2() == null
                || request.getBranchCode() == null
                || request.getIden() == null
                || request.getAccountType() == null
                || request.getCustomerNo() == null
                || request.getRunNumber() == null
                || request.getCheckDigit() == null
                || request.getLoanAmount() == null) {
            throw new IllegalArgumentException(
                    "loanNo, loanYear, authBy, authAt, narration2, branchCode, iden, accountType, customerNo, runNumber, checkDigit, and loanAmount are required");
        }

        try (Connection connection = datasources.getConnection()) {
            int loanRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.updateLoanAccountSql())) {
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
                        connection.prepareStatement(authorizeLoan.updateTransactionSql())) {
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
                        connection.prepareStatement(authorizeLoan.updateGlAccountSql())) {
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
                        connection.prepareStatement(authorizeLoan.updateCusAccountSql())) {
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

        AuthBookResDto response = new AuthBookResDto();
        response.setLoanStatus("ACTIVE");
        response.setAuthStatus("AUTHORIZED");
        response.setStatus("AUTHORIZED");
        response.setSuccess(true);
        response.setMessage("Loan authorization completed successfully");
        return response;
    }

    @Transactional(rollbackOn = Exception.class)
    public AuthModifyResDto authorizeModifyLoan(AuthModifyReqDto request) throws Exception {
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

        try (Connection connection = datasources.getConnection()) {
            int loanRows;
            try (PreparedStatement statement =
                        connection.prepareStatement(authorizeLoan.updateLoanHistorySql())) {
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
                        connection.prepareStatement(authorizeLoan.insertLoanHistorySql())) {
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

        AuthModifyResDto response = new AuthModifyResDto();
        response.setLoanStatus("ACTIVE");
        response.setAuthStatus("AUTHORIZED");
        response.setStatus("AUTHORIZED");
        response.setSuccess(true);
        response.setMessage("Loan modification authorization completed successfully");
        return response;
    }
}