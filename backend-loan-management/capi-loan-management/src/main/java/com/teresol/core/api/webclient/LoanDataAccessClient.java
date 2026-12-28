package com.teresol.core.api.webclient;

import com.teresol.core.api.dto.*;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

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

    @GET
    @Path("/da_getLoanList")
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanListResDto> getLoanList(@BeanParam LoanListReqDto request);

    @GET
    @Path("/da_getGlAccounts")
    @Produces(MediaType.APPLICATION_JSON)
    List<GlAccountResDto> getGlAccounts(@BeanParam GlAccountReqDto request);

    @GET
    @Path("/da_getLoanInfo")
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanInfoResDto> getLoanInfo(@BeanParam LoanInfoReqDto request);

    @PUT
    @Path("/da_authorizeBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response authorizeBookLoan(AuthBookReqDto request);

    @PUT
    @Path("/da_authorizeModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response authorizeModifyLoan(AuthModifyReqDto request);

    @PUT
    @Path("/da_authorizeCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response authorizeCancelLoan(AuthCancelLoanReqDto request);

    @PUT
    @Path("/da_rejectBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response rejectBookLoan(RejectBookLoanReqDto request);

    @PUT
    @Path("/da_rejectModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response rejectModifyLoan(RejectModifyLoanReqDto request);

    @PUT
    @Path("/da_rejectCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response rejectCancelLoan(RejectCancelLoanReqDto request);
}
