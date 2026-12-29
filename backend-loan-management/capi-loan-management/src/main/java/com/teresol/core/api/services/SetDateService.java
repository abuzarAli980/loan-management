package com.teresol.core.api.services;

import com.teresol.core.api.dto.SystemDateRequestDTO;
import com.teresol.core.api.dto.SystemDateResponseDTO;
import com.teresol.core.api.dto.UpdateDateRequestDTO;
import com.teresol.core.api.dto.UpdateDateResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@RequestScoped
public class SetDateService {

    @Inject
    @RestClient
    LoanDataAccessClient dataAccessClient;

    public List<SystemDateResponseDTO> getSystemDate(SystemDateRequestDTO request) {
        String branchCode = request == null || request.getBranchCode() == null
                ? ""
                : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            return List.of(SystemDateResponseDTO.error("branchCode must be 1 to 4 letters or digits"));
        }
        request.setBranchCode(branchCode);

        return dataAccessClient.getSystemDate(request);
    }

    public List<UpdateDateResponseDTO> updateSystemDate(UpdateDateRequestDTO request) {
        return dataAccessClient.updateSystemDate(request);
    }
}