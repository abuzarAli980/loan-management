package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.loan.UpdateAccrualMarkupRequestDTO;
import com.teresol.dataaccess.ms.dto.loan.UpdateAccrualMarkupResponseDTO;
import com.teresol.dataaccess.ms.querystores.SystemDateQueries;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AccrualMarkupService {

    @Inject
    Datasources datasources;

    @Transactional(rollbackOn = Exception.class)
    public UpdateAccrualMarkupResponseDTO update(UpdateAccrualMarkupRequestDTO request) throws SQLException {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        String branchCode = request.getBranchCode() == null ? "" : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            throw new IllegalArgumentException("branch_code must be 1 to 4 letters or digits");
        }
        LocalDate currentDate = request.getCurrentDate();
        if (currentDate == null) {
            throw new IllegalArgumentException("current_date is required");
        }

        try (Connection connection = datasources.getConnection()) {
            int updatedCount = updateAccrualValues(connection, branchCode, currentDate);
            return UpdateAccrualMarkupResponseDTO.success(updatedCount);
        }
    }

    private int updateAccrualValues(Connection connection, String branchCode, LocalDate currentDate)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(SystemDateQueries.UPDATE_ACCRUAL_MARKUP)) {
            Date sqlCurrentDate = Date.valueOf(currentDate);
            statement.setDate(1, sqlCurrentDate);
            statement.setString(2, branchCode);
            statement.setDate(3, sqlCurrentDate);
            return statement.executeUpdate();
        }
    }
}
