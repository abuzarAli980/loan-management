package com.teresol.core.api.services;

import com.teresol.core.api.dto.LimitAssignRequestDTO;
import com.teresol.core.api.dto.LimitAssignResponseDTO;
import com.teresol.core.api.dto.UpdateLimitRequestDTO;
import com.teresol.core.api.dto.UpdateLimitResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@RequestScoped
public class LimitAssignService {

    @Inject
    @RestClient
    LoanDataAccessClient dataAccessClient;

    // Read
    public List<LimitAssignResponseDTO> getLimit(LimitAssignRequestDTO request) {
        return dataAccessClient.getLimit(request);
    }

    // Update
    public List<UpdateLimitResponseDTO> updateLimit(UpdateLimitRequestDTO request) {
        return dataAccessClient.updateLimit(request);
    }
}