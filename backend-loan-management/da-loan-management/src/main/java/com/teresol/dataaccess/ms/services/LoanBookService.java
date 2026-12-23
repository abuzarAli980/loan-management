package com.teresol.dataaccess.ms.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.AccountTitleResponseDTO;
import com.teresol.dataaccess.ms.dto.BaseRateResponseDTO;
import com.teresol.dataaccess.ms.dto.LimitsInfoResponseDTO;
import com.teresol.dataaccess.ms.dto.LoanBookRequestDTO;
import com.teresol.dataaccess.ms.querystores.LoanBookQueries;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class LoanBookService {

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
}