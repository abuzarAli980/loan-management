package com.teresol.dataaccess.ms.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource; // javax is correct here

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import com.teresol.dataaccess.ms.dto.SystemDateRequestDTO;
import com.teresol.dataaccess.ms.dto.SystemDateResponseDTO;
import com.teresol.dataaccess.ms.querystores.SystemDateQueries;

@ApplicationScoped
public class MainTransactionService {

    @Inject
    DataSource dataSource;

    public List<SystemDateResponseDTO> getSystemDate(SystemDateRequestDTO request) throws SQLException {
        String branchCode = request.getBranchCode();
        if (branchCode == null || branchCode.isBlank()) {
            return List.of(SystemDateResponseDTO.error("Invalid Parameters"));
        }

        List<SystemDateResponseDTO> list = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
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

}