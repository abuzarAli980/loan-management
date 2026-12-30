package com.teresol.core.api.services;

import java.util.List;

import com.teresol.core.api.dto.account.LimitAssignRequestDTO;
import com.teresol.core.api.dto.account.LimitAssignResponseDTO;
import com.teresol.core.api.dto.account.UpdateLimitRequestDTO;
import com.teresol.core.api.dto.account.UpdateLimitResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@RequestScoped
public class LimitAssignService {

    @Inject
    @RestClient
    LoanDataAccessClient dataAccessClient;

    @Inject
    Logger logger;

    public List<LimitAssignResponseDTO> getLimit(LimitAssignRequestDTO request) {
        try {
            return dataAccessClient.getLimit(request);
        } catch (Exception e) {
            logger.error("Unable to retrieve limit from data access", e);
            return List.of(LimitAssignResponseDTO.error("Unable to fetch limit"));
        }
    }

    public List<UpdateLimitResponseDTO> updateLimit(UpdateLimitRequestDTO request) {
        try {
            return dataAccessClient.updateLimit(request);
        } catch (Exception e) {
            logger.error("Unable to update limit through data access", e);
            return List.of(UpdateLimitResponseDTO.error("Unable to update limit"));
        }
    }
}
