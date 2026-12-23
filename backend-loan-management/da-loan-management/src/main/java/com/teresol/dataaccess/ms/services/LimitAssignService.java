package com.teresol.dataaccess.ms.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.LimitAssignRequestDTO;
import com.teresol.dataaccess.ms.dto.LimitAssignResponseDTO;
import com.teresol.dataaccess.ms.querystores.LimitAssignQueries;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class LimitAssignService {

    @Inject
    Datasources datasources;

    // Read
    public LimitAssignResponseDTO getLimit(LimitAssignRequestDTO request) throws SQLException {
        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(LimitAssignQueries.GET_LIMIT)) {

            statement.setString(1, request.getBranchCode());
            statement.setString(2, request.getAccountType());
            statement.setString(3, request.getCustomerNo());
            statement.setString(4, request.getRunNumber());
            statement.setString(5, request.getCheckDigit());

            try (ResultSet result = statement.executeQuery()) {
                // MAX with COALESCE always returns exactly one row
                result.next();
                LimitAssignResponseDTO limit = new LimitAssignResponseDTO();
                limit.setLimitAmount(result.getBigDecimal("LIMIT_AMOUNT"));
                limit.setUtilizedLimit(result.getBigDecimal("UTILIZED_LIMIT"));
                limit.setOutstandingLimit(result.getBigDecimal("OUTSTANDING_LIMIT"));
                return limit;
            }
        }
    }
}