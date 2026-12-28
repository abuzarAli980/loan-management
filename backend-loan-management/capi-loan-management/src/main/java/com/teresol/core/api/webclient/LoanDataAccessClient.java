package com.teresol.core.api.webclient;

import com.teresol.core.api.dto.*;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.BeanParam;

@RegisterRestClient(configKey = "data-access")
public interface LoanDataAccessClient {

    @GET
    @Path("/loan-modify/get")
    @Produces(MediaType.APPLICATION_JSON)
    Response getLoanModifyInfo(@BeanParam LoanModifyGetRequestDTO request);

    @GET
    @Path("/loan-inquire/get")
    @Produces(MediaType.APPLICATION_JSON)
    Response getLoanInquireInfo(@BeanParam LoanInquireGetRequestDTO request);

    @GET
    @Path("/loan-cancel/get")
    @Produces(MediaType.APPLICATION_JSON)
    Response getLoanCancelInfo(@BeanParam LoanCancelGetRequestDTO request);

    @POST
    @Path("/loan-cancel/post")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response postLoanCancelInfo(LoanCancelPostRequestDTO request);

    @POST
    @Path("/loan-modify/post")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response postLoanModifyInfo(LoanModifyPostRequestDTO request);
}
