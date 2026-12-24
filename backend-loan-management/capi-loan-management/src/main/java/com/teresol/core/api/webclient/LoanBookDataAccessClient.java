package com.teresol.core.api.webclient;

import com.teresol.core.api.dto.BookLoanRequestDTO;
import com.teresol.core.api.dto.LoanBookRequestDTO;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "data-access")
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public interface LoanBookDataAccessClient {

    @GET
    @Path("/da_getAccountTitle")
    Response getAccountTitle(@BeanParam LoanBookRequestDTO request);

    @GET
    @Path("/da_getLimitsInfo")
    Response getLimitsInfo(@BeanParam LoanBookRequestDTO request);

    @GET
    @Path("/da_getAllBaseRate")
    Response getAllBaseRate();

    @POST
    @Path("/da_bookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    Response bookLoan(BookLoanRequestDTO request);
}