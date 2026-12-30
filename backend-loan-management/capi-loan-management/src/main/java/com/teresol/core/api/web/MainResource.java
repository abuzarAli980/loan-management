package com.teresol.core.api.web;

import com.teresol.core.api.dto.account.*;
import com.teresol.core.api.dto.loan.*;
import com.teresol.core.api.dto.authorize.*;
import com.teresol.core.api.services.*;

import java.util.List;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.jboss.logging.Logger;

@Path("/capi")
public class MainResource {

    @Inject
    LoanModifyService loanModifyService;

    @Inject
    LoanInquireService loanInquireService;

    @Inject
    LoanCancelService loanCancelService;

    @Inject
    SetDateService setDateService;

    @Inject
    LimitAssignService limitAssignService;

    @Inject
    AuthService authService;

    @Inject
    LoanBookService loanBookService;

    @Inject
    Logger logger;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/getLoansInfo-LoanModify")
    public List<LoanModifyGetResponseDTO> getLoanModifyInfo(
            @BeanParam LoanModifyGetRequestDTO loanModifyGetRequestDTO) {
        logger.info("Inside getLoanModifyInfo: " + loanModifyGetRequestDTO);
        return loanModifyService.getLoanModifyInfo(loanModifyGetRequestDTO);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/postLoansInfo-LoanModify")
    public List<LoanModifyPostResponseDTO> postLoanModifyInfo(
            LoanModifyPostRequestDTO loanModifyPostRequestDTO) {
        logger.info("Inside postLoanModifyInfo");
        return loanModifyService.postLoanModifyInfo(loanModifyPostRequestDTO);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/getLoansInfo-LoanInquire")
    public List<LoanInquireGetResponseDTO> getLoanInquireInfo(
            @BeanParam LoanInquireGetRequestDTO loanInquireGetRequestDTO) {
        logger.info("Inside getLoanInquireInfo: " + loanInquireGetRequestDTO);
        if (loanInquireGetRequestDTO == null
                || !isFourDigits(loanInquireGetRequestDTO.getLoanNo())
                || !isFourDigits(loanInquireGetRequestDTO.getLoanYear())) {
            LoanInquireGetResponseDTO response = new LoanInquireGetResponseDTO();
            response.setErrorMessage("loan_no and loan_year must each contain four digits");
            response.setmBoolean(true);
            return List.of(response);
        }
        return loanInquireService.getLoanInquireInfo(loanInquireGetRequestDTO);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/getLoansInfo-LoanCancel")
    public List<LoanCancelGetResponseDTO> getLoanCancelInfo(
            @BeanParam LoanCancelGetRequestDTO loanCancelGetRequestDTO) {
        logger.info("Inside getLoanCancelInfo: " + loanCancelGetRequestDTO);
        return loanCancelService.getLoanCancelInfo(loanCancelGetRequestDTO);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/postLoansInfo-LoanCancel")
    public List<LoanCancelPostResponseDTO> postLoanCancelInfo(
            LoanCancelPostRequestDTO loanCancelPostRequestDTO) {
        logger.info("Inside postLoanCancelInfo");
        return loanCancelService.postLoanCancelInfo(loanCancelPostRequestDTO);
    }

    @GET
    @Path("/auth_getLoanList")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanListResDto> getLoanList(@BeanParam LoanListReqDto request) {
        if (request == null || request.getBranchCode() == null
                || !request.getBranchCode().trim().matches("[A-Za-z0-9]{1,4}")
                || !isOneOf(request.getLoanOption(), "BOOK", "MODIFY", "CANCEL")
                || !isOneOf(request.getAuthStatus(), "PENDING", "AUTHORIZED", "REJECTED")) {
            LoanListResDto error = new LoanListResDto();
            error.setErrorMessage(
                    "branch_code must be 1 to 4 letters or digits, and loan_option and auth_status must be valid values");
            error.setMBoolean(true);
            return List.of(error);
        }
        request.setBranchCode(request.getBranchCode().trim());
        return authService.getLoanList(request);
    }

    @GET
    @Path("/auth_getGlAccounts")
    @Produces(MediaType.APPLICATION_JSON)
    public List<GlAccountResDto> getGlAccounts(@BeanParam GlAccountReqDto request) {
        if (request == null || request.getBranchCode() == null
                || !request.getBranchCode().trim().matches("[A-Za-z0-9]{1,4}")) {
            GlAccountResDto error = new GlAccountResDto();
            error.setErrorMessage("branch_code must be 1 to 4 letters or digits");
            error.setMBoolean(true);
            return List.of(error);
        }
        request.setBranchCode(request.getBranchCode().trim());
        return authService.getGlAccounts(request);
    }

    @GET
    @Path("/auth_getLoanInfo")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanInfoResDto> getLoanInfo(@BeanParam LoanInfoReqDto request) {
        if (request == null || !isFourDigits(request.getLoanNo()) || !isFourDigits(request.getLoanYear())
                || request.getBranchCode() == null
                || !request.getBranchCode().trim().matches("[A-Za-z0-9]{1,4}")) {
            LoanInfoResDto error = new LoanInfoResDto();
            error.setErrorMessage(
                    "loan_no and loan_year must each contain four digits, and branch_code must be 1 to 4 letters or digits");
            error.setMBoolean(true);
            return List.of(error);
        }
        request.setLoanNo(request.getLoanNo().trim());
        request.setLoanYear(request.getLoanYear().trim());
        request.setBranchCode(request.getBranchCode().trim());
        return authService.getLoanInfo(request);
    }

    @PUT
    @Path("/authorizeBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanDecisionResDto> authorizeBookLoan(AuthBookReqDto request) {
        return authService.authorizeBookLoan(request);
    }

    @GET
    @Path("/getVoucherEntries")
    @Produces(MediaType.APPLICATION_JSON)
    public List<VoucherEntryResDto> getVoucherEntries(@BeanParam VoucherEntryReqDto request) {
        return authService.getVoucherEntries(request);
    }

    @PUT
    @Path("/authorizeModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanDecisionResDto> authorizeModifyLoan(AuthModifyReqDto request) {
        return authService.authorizeModifyLoan(request);
    }

    @PUT
    @Path("/authorizeCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanDecisionResDto> authorizeCancelLoan(AuthCancelLoanReqDto request) {
        return authService.authorizeCancelLoan(request);
    }

    @PUT
    @Path("/rejectBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanDecisionResDto> rejectBookLoan(RejectBookLoanReqDto request) {
        return authService.rejectBookLoan(request);
    }

    @PUT
    @Path("/rejectModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanDecisionResDto> rejectModifyLoan(RejectModifyLoanReqDto request) {
        return authService.rejectModifyLoan(request);
    }

    @PUT
    @Path("/rejectCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanDecisionResDto> rejectCancelLoan(RejectCancelLoanReqDto request) {
        return authService.rejectCancelLoan(request);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/getSystemDate")
    @Operation(summary = "Get the system date for a branch")
    @APIResponse(responseCode = "200", description = "System date", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(type = SchemaType.ARRAY, implementation = SystemDateResponseDTO.class)))
    public List<SystemDateResponseDTO> getSystemDate(@BeanParam SystemDateRequestDTO requestDTO) {
        String branchCode = requestDTO == null ? null : requestDTO.getBranchCode();
        logger.info("Inside getSystemDate, branchCode: " + branchCode);
        if (branchCode == null || !branchCode.trim().matches("[A-Za-z0-9]{1,4}")) {
            return List.of(SystemDateResponseDTO.error("branchCode must be 1 to 4 letters or digits"));
        }
        requestDTO.setBranchCode(branchCode.trim());
        return setDateService.getSystemDate(requestDTO);
    }

    @PUT
    @Path("/updateSystemDate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update the system date for a branch")
    public List<UpdateDateResponseDTO> updateSystemDate(UpdateDateRequestDTO request) {
        logger.info("Inside updateSystemDate");
        return setDateService.updateSystemDate(request);
    }

    @GET
    @Path("/getLimit")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get the assigned limit of a customer account")
    public List<LimitAssignResponseDTO> getLimit(@BeanParam LimitAssignRequestDTO request) {
        logger.info("Inside getLimit");
        return limitAssignService.getLimit(request);
    }

    @PUT
    @Path("/updateLimit")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update the limit amount of a customer account")
    public List<UpdateLimitResponseDTO> updateLimit(UpdateLimitRequestDTO request) {
        logger.info("Inside updateLimit");
        return limitAssignService.updateLimit(request);
    }

    private boolean isFourDigits(String value) {
        return value != null && value.trim().matches("[0-9]{4}");
    }

    private boolean isOneOf(String value, String... allowedValues) {
        if (value == null || value.isBlank()) {
            return false;
        }
        for (String allowedValue : allowedValues) {
            if (allowedValue.equalsIgnoreCase(value.trim())) {
                return true;
            }
        }
        return false;
    }

    @GET
    @Path("/getAccountTitle")
    @Produces(MediaType.APPLICATION_JSON)
    public List<AccountTitleResponseDTO> getAccountTitle(@BeanParam LoanBookRequestDTO request) {
        logger.info("Inside getAccountTitle");
        return loanBookService.getAccountTitle(request);
    }

    @GET
    @Path("/getLimitsInfo")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LimitsInfoResponseDTO> getLimitsInfo(@BeanParam LoanBookRequestDTO request) {
        logger.info("Inside getLimitsInfo");
        return loanBookService.getLimitsInfo(request);
    }

    @GET
    @Path("/getAllBaseRate")
    @Produces(MediaType.APPLICATION_JSON)
    public List<BaseRateResponseDTO> getAllBaseRate() {
        logger.info("Inside getAllBaseRate");
        return loanBookService.getAllBaseRate();
    }

    @POST
    @Path("/bookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Book a new loan")
    public List<BookLoanResponseDTO> bookLoan(BookLoanRequestDTO request) {
        logger.info("Inside bookLoan");
        return loanBookService.bookLoan(request);
    }

    @PUT
    @Path("/updateAccrualMarkup")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update accrual markup for active loans in a branch")
    public List<UpdateAccrualMarkupResponseDTO> updateAccrualMarkup(UpdateAccrualMarkupRequestDTO request) {
        return loanBookService.updateAccrualMarkup(request);
    }

    @PUT
    @Path("/settleMaturedLoans")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Settle matured active loans for a branch")
    public List<LoanSettlementResponseDTO> settleMaturedLoans(LoanSettlementRequestDTO request) {
        if (request == null || request.getBranchCode() == null
                || !request.getBranchCode().trim().matches("[A-Za-z0-9]{1,4}")) {
            return List.of(LoanSettlementResponseDTO.error("branch_code must be 1 to 4 letters or digits"));
        }
        if (request.getCurrentDate() == null) {
            return List.of(LoanSettlementResponseDTO.error("current_date is required"));
        }
        if (request.getPostBy() == null || request.getPostBy().trim().isEmpty()
                || request.getPostBy().trim().length() > 30) {
            return List.of(LoanSettlementResponseDTO.error("post_by is required and must be at most 30 characters"));
        }
        request.setBranchCode(request.getBranchCode().trim());
        request.setPostBy(request.getPostBy().trim());
        return loanBookService.settleMaturedLoans(request);
    }

    @GET
    @Path("/getSettlementVoucherEntries")
    @Produces(MediaType.APPLICATION_JSON)
    public List<VoucherEntryResDto> getSettlementVoucherEntries(
            @BeanParam SettlementVoucherReqDto request) {
        if (request == null || request.getVoucherYear() == null
                || request.getVoucherYear() < 1 || request.getVoucherYear() > 9999
                || request.getVoucherNo() == null
                || !request.getVoucherNo().trim().matches("[0-9]{1,4}")) {
            throw new BadRequestException("voucher_year and a 1 to 4 digit voucher_no are required");
        }
        return loanBookService.getSettlementVoucherEntries(request);
    }
}
