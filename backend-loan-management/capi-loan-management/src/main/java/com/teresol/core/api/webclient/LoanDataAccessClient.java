package com.teresol.core.api.webclient;

import com.teresol.core.api.dto.account.*;
import com.teresol.core.api.dto.loan.*;
import com.teresol.core.api.dto.authorize.*;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.BeanParam;

@RegisterRestClient(configKey = "data-access")
public interface LoanDataAccessClient {

    @GET
    @Path("/loan-modify/get")
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanModifyGetResponseDTO> getLoanModifyInfo(@BeanParam LoanModifyGetRequestDTO request);

    @GET
    @Path("/loan-inquire/get")
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanInquireGetResponseDTO> getLoanInquireInfo(@BeanParam LoanInquireGetRequestDTO request);

    @GET
    @Path("/loan-cancel/get")
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanCancelGetResponseDTO> getLoanCancelInfo(@BeanParam LoanCancelGetRequestDTO request);

    @POST
    @Path("/loan-cancel/post")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanCancelPostResponseDTO> postLoanCancelInfo(LoanCancelPostRequestDTO request);

    @POST
    @Path("/loan-modify/post")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanModifyPostResponseDTO> postLoanModifyInfo(LoanModifyPostRequestDTO request);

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

    @GET
    @Path("/da_getSystemDate")
    @Produces(MediaType.APPLICATION_JSON)
    List<SystemDateResponseDTO> getSystemDate(@BeanParam SystemDateRequestDTO request);

    @PUT
    @Path("/da_updateSystemDate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<UpdateDateResponseDTO> updateSystemDate(UpdateDateRequestDTO request);

    @GET
    @Path("/da_getLimit")
    @Produces(MediaType.APPLICATION_JSON)
    List<LimitAssignResponseDTO> getLimit(@BeanParam LimitAssignRequestDTO request);

    @PUT
    @Path("/da_updateLimit")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<UpdateLimitResponseDTO> updateLimit(UpdateLimitRequestDTO request);

    @GET
    @Path("/da_getAccountTitle")
    @Produces(MediaType.APPLICATION_JSON)
    List<AccountTitleResponseDTO> getAccountTitle(@BeanParam LoanBookRequestDTO request);

    @GET
    @Path("/da_getLimitsInfo")
    @Produces(MediaType.APPLICATION_JSON)
    List<LimitsInfoResponseDTO> getLimitsInfo(@BeanParam LoanBookRequestDTO request);

    @GET
    @Path("/da_getAllBaseRate")
    @Produces(MediaType.APPLICATION_JSON)
    List<BaseRateResponseDTO> getAllBaseRate();

    @POST
    @Path("/da_bookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<BookLoanResponseDTO> bookLoan(BookLoanRequestDTO request);

    @PUT
    @Path("/da_updateAccrualMarkup")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<UpdateAccrualMarkupResponseDTO> updateAccrualMarkup(UpdateAccrualMarkupRequestDTO request);

    @PUT
    @Path("/da_settleMaturedLoans")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanSettlementResponseDTO> settleMaturedLoans(LoanSettlementRequestDTO request);

    @GET
    @Path("/da_getSettlementVoucherEntries")
    @Produces(MediaType.APPLICATION_JSON)
    List<VoucherEntryResDto> getSettlementVoucherEntries(@BeanParam SettlementVoucherReqDto request);

    @PUT
    @Path("/da_authorizeBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanDecisionResDto> authorizeBookLoan(AuthBookReqDto request);

    @GET
    @Path("/da_getVoucherEntries")
    @Produces(MediaType.APPLICATION_JSON)
    List<VoucherEntryResDto> getVoucherEntries(@BeanParam VoucherEntryReqDto request);

    @PUT
    @Path("/da_authorizeModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanDecisionResDto> authorizeModifyLoan(AuthModifyReqDto request);

    @PUT
    @Path("/da_authorizeCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanDecisionResDto> authorizeCancelLoan(AuthCancelLoanReqDto request);

    @PUT
    @Path("/da_rejectBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanDecisionResDto> rejectBookLoan(RejectBookLoanReqDto request);

    @PUT
    @Path("/da_rejectModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanDecisionResDto> rejectModifyLoan(RejectModifyLoanReqDto request);

    @PUT
    @Path("/da_rejectCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanDecisionResDto> rejectCancelLoan(RejectCancelLoanReqDto request);
}
