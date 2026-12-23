package com.teresol.dataaccess.ms.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos.*;
import com.teresol.dataaccess.ms.querystores.autorizeloan.AuthorizeLoan;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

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

}