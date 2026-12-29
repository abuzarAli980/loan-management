package com.teresol.core.api.services;

import java.util.List;

import com.teresol.core.api.dto.account.SystemDateRequestDTO;
import com.teresol.core.api.dto.account.SystemDateResponseDTO;
import com.teresol.core.api.dto.account.UpdateDateRequestDTO;
import com.teresol.core.api.dto.account.UpdateDateResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@RequestScoped
public class SetDateService {

    @Inject
    @RestClient
    LoanDataAccessClient dataAccessClient;

    @Inject
    Logger logger;

    public List<SystemDateResponseDTO> getSystemDate(SystemDateRequestDTO request) {
        String branchCode = request == null || request.getBranchCode() == null
                ? ""
                : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            return List.of(SystemDateResponseDTO.error("branchCode must be 1 to 4 letters or digits"));
        }
        request.setBranchCode(branchCode);
        try {
            return dataAccessClient.getSystemDate(request);
        } catch (Exception e) {
            logger.error("Unable to retrieve system date from data access", e);
            return List.of(SystemDateResponseDTO.error("Unable to fetch system date"));
        }
    }

    public List<UpdateDateResponseDTO> updateSystemDate(UpdateDateRequestDTO request) {
        try {
            return dataAccessClient.updateSystemDate(request);
        } catch (Exception e) {
            logger.error("Unable to update system date through data access", e);
            return List.of(UpdateDateResponseDTO.error("Unable to update system date"));
        }
    }
}
