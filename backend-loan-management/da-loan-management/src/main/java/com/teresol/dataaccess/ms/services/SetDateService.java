package com.teresol.dataaccess.ms.services;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.SystemDateRequestDTO;
import com.teresol.dataaccess.ms.dto.SystemDateResponseDTO;
import com.teresol.dataaccess.ms.dto.UpdateDateRequestDTO;
import com.teresol.dataaccess.ms.querystores.SystemDateQueries;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class SetDateService {

    @Inject
    Datasources datasources;

    // Read
    public List<SystemDateResponseDTO> getSystemDate(SystemDateRequestDTO request) throws SQLException {
        String branchCode = request.getBranchCode();
        if (branchCode == null || branchCode.isBlank()) {
            return List.of(SystemDateResponseDTO.error("Invalid Parameters"));
        }

        List<SystemDateResponseDTO> list = new ArrayList<>();

        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(SystemDateQueries.GET_SYSTEM_DATE)) {

            statement.setString(1, branchCode);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    SystemDateResponseDTO dto = new SystemDateResponseDTO();
                    dto.setTodayDate(rs.getString("T_DATE"));
                    dto.setNextDate(rs.getString("N_DATE"));
                    dto.setYesterdayDate(rs.getString("Y_DATE"));
                    dto.setUpdatedBy(rs.getString("UPDATED_BY"));
                    list.add(dto);
                }
            }
        }

        if (list.isEmpty()) {
            list.add(SystemDateResponseDTO.error("No system date found for this branch"));
        }
        return list;
    }

    // Update: returns the number of rows updated
    public int updateSystemDate(UpdateDateRequestDTO request) throws SQLException {
        try (Connection connection = datasources.getConnection();
                PreparedStatement statement = connection.prepareStatement(SystemDateQueries.UPDATE_SYSTEM_DATE)) {

            statement.setDate(1, Date.valueOf(request.getTodayDate()));
            statement.setDate(2, Date.valueOf(request.getNextDate()));
            statement.setDate(3, Date.valueOf(request.getYesterdayDate()));
            statement.setString(4, request.getUpdatedBy());
            statement.setString(5, request.getBranchCode());
            return statement.executeUpdate();
        }
    }
}