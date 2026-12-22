package com.teresol.core.api.webclient;

import com.teresol.core.api.dto.LoanModifyGetRequestDTO;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.BeanParam;

@RegisterRestClient(configKey = "data-access")
@Path("/loan-modify")
public interface LoanDataAccessClient {

    @GET 
    @Path("/get")
    @Produces(MediaType.APPLICATION_JSON)
    Response getLoanModifyInfo(@BeanParam LoanModifyGetRequestDTO request);
}
