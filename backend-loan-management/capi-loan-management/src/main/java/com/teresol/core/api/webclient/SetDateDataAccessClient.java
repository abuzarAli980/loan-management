package com.teresol.core.api.webclient;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import com.teresol.core.api.dto.SystemDateRequestDTO;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RegisterRestClient(configKey = "data-access")
@Path("/")
public interface SetDateDataAccessClient {

    @GET
    @Path("/da_getSystemDate")
    @Produces(MediaType.APPLICATION_JSON)
    Response getSystemDate(@BeanParam SystemDateRequestDTO request);
}