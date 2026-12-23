package com.teresol.core.api.webclient;

import com.teresol.core.api.dto.LimitAssignRequestDTO;
import com.teresol.core.api.dto.UpdateLimitRequestDTO;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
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

    @PUT
    @Path("/da_updateLimit")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response updateLimit(UpdateLimitRequestDTO request);
}