package com.teresol.core.api.webclient;

import com.teresol.core.api.dto.LimitAssignRequestDTO;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "data-access")
@Path("/")
public interface LimitAssignDataAccessClient {

    @GET
    @Path("/da_getLimit")
    @Produces(MediaType.APPLICATION_JSON)
    Response getLimit(@BeanParam LimitAssignRequestDTO request);
}