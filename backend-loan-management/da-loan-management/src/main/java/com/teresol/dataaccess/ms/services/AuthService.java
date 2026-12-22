package com.teresol.dataaccess.ms.services;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.*;
import com.teresol.dataaccess.ms.querystores.autorizeloan.AuthorizeLoan;

import jakarta.inject.Inject;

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

    try (Connection connection = datasources.getTieUpConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, request.getEmployeeId());

        try (ResultSet rs = statement.executeQuery()) {
            if (rs.next()) {
                EmployeeLookupResponseDto response = new EmployeeLookupResponseDto();
                response.setContactNumber(rs.getString("CONTACT_NO"));
                response.setEmail(rs.getString("EMAIL"));
                response.setAddress(rs.getString("ADDRESS"));
                results.add(response);
            } else {
                EmployeeLookupResponseDto response = new EmployeeLookupResponseDto();
                response.setErrorMessage("No employee found for the supplied employeeId");
                results.add(response);
            }
        }
    }

    return results;
}

}
