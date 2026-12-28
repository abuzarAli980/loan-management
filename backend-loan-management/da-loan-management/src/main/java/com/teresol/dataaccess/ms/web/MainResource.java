package com.teresol.dataaccess.ms.web;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

import com.teresol.dataaccess.ms.dto.*;
import com.teresol.dataaccess.ms.services.*;
import com.teresol.dataaccess.ms.util.Utility;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;

@Path("/data-access")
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
    Logger logger;

    @Inject
    Utility utility;

    GET
    @Path("/loan-modify/get")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanModifyGetResponseDTO> getLoanModifyInfo(
            @Valid @BeanParam LoanModifyGetRequestDTO request) {
        logger.info("Processing loan modification inquiry request");
        return loanModifyService.getLoanModifyInfo(request);
    }

    @POST
    @Path("/loan-modify/post")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public List<LoanModifyPostResponseDTO> postLoanModifyInfo(
            @Valid LoanModifyPostRequestDTO request) {
        logger.info("Processing loan modification request");
        return loanModifyService.postLoanModifyInfo(request);
    }

    @GET
    @Path("/loan-inquire/get")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanInquireGetResponseDTO> getLoanInquireInfo(
            @Valid @BeanParam LoanInquireGetRequestDTO request) {
        logger.infof("Retrieving loan inquiry details for %s/%s", request.getLoanNo(), request.getLoanYear());
        try {
            return loanInquireService.getLoanInquireInfo(request);
        } catch (SQLException e) {
            e.printStackTrace();
            logger.error("Failed to retrieve loan inquiry details for " + request.getLoanNo() + "/" + request.getLoanYear(), e);
            List<LoanInquireGetResponseDTO> LoanInquireGetResponseDto = new ArrayList<>();
            LoanInquireGetResponseDTO dto = new LoanInquireGetResponseDTO();
            dto.setErrorMessage(utility.ExceptionErrors(e.getMessage()));
            dto.setmBoolean(true);
            LoanInquireGetResponseDto.add(dto);
            return LoanInquireGetResponseDto;
        }
    }

    @GET
    @Path("/loan-cancel/get")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanCancelGetResponseDTO> getLoanCancelInfo(
            @Valid @BeanParam LoanCancelGetRequestDTO request) {
        logger.infof("Retrieving loan cancel details for %s/%s", request.getLoanNo(), request.getLoanYear());
        try {
            return loanCancelService.getLoanCancelInfo(request);
        } catch (SQLException e) {
            e.printStackTrace();
            logger.error("Failed to retrieve loan cancel details for " + request.getLoanNo() + "/" + request.getLoanYear(), e);
            List<LoanCancelGetResponseDTO> LoanCancelGetResponseDto = new ArrayList<>();
            LoanCancelGetResponseDTO dto = new LoanCancelGetResponseDTO();
            dto.setErrorMessage(utility.ExceptionErrors(e.getMessage()));
            dto.setmBoolean(true);
            LoanCancelGetResponseDto.add(dto);
            return LoanCancelGetResponseDto;
        }
    }

    @POST
    @Path("/loan-cancel/post")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public List<LoanCancelPostResponseDTO> postLoanCancelInfo(
            @Valid LoanCancelPostRequestDTO request) {
        logger.info("Processing loan cancellation request");
        return loanCancelService.postLoanCancelInfo(request);
    }

    @GET
  @Path("/da_getSystemDate")
  @Produces(MediaType.APPLICATION_JSON)
  public List<SystemDateResponseDTO> getSystemDate(@BeanParam SystemDateRequestDTO requestDTO) {
    try {
      logger.info("Request on da_getSystemDate, branchCode: " + requestDTO.getBranchCode());
      return setDateService.getSystemDate(requestDTO);
    } catch (Exception e) {
      logger.error("Exception in da_getSystemDate", e);
      return List.of(SystemDateResponseDTO.error("Unable to fetch system date"));
    }
  }

  @PUT
  @Path("/da_updateSystemDate")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(summary = "Update the system date for a branch")
  public Response updateSystemDate(UpdateDateRequestDTO request) {
    if (request == null
        || request.getBranchCode() == null || !request.getBranchCode().matches("[A-Za-z0-9]{1,4}")
        || request.getUpdatedBy() == null || request.getUpdatedBy().isBlank()
        || request.getUpdatedBy().length() > 30
        || request.getTodayDate() == null || request.getNextDate() == null
        || request.getYesterdayDate() == null) {
      return reply(400, "branchCode, todayDate, nextDate, yesterdayDate and updatedBy are required and must be valid");
    }
    if (!request.getYesterdayDate().isBefore(request.getTodayDate())
        || !request.getNextDate().isAfter(request.getTodayDate())) {
      return reply(400, "Dates must be in order: yesterdayDate < todayDate < nextDate");
    }

    try {
      if (setDateService.updateSystemDate(request) == 0) {
        return reply(404, "No system date found for this branch");
      }
      return reply(200, "System date updated successfully");
    } catch (SQLException e) {
      logger.error("Exception in da_updateSystemDate", e);
      // -530 is a foreign key violation: updatedBy is not in app_user
      if (e.getErrorCode() == -530) {
        return reply(400, "updatedBy is not a known user");
      }
      return reply(500, "Unable to update system date");
    }
  }

  @GET
  @Path("/da_getLimit")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(summary = "Get the assigned limit of a customer account")
  public Response getLimit(@BeanParam LimitAssignRequestDTO request) {
    if (!isDigits(request.getBranchCode()) || !isDigits(request.getAccountType())
        || !isDigits(request.getCustomerNo()) || !isDigits(request.getRunNumber())
        || !isDigits(request.getCheckDigit())) {
      return Response.status(400)
          .entity(new LimitAssignResponseDTO(
              "branchCode, accountType, customerNo, runNumber and checkDigit are required digits"))
          .build();
    }
    try {
      return Response.ok(limitAssignService.getLimit(request)).build();
    } catch (SQLException e) {
      logger.error("Exception in da_getLimit", e);
      return Response.serverError()
          .entity(new LimitAssignResponseDTO("Unable to fetch limit"))
          .build();
    }
  }

  @PUT
  @Path("/da_updateLimit")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(summary = "Update the limit amount of a customer account")
  public Response updateLimit(UpdateLimitRequestDTO request) {
    if (request == null
        || !isDigits(request.getBranchCode()) || !isDigits(request.getAccountType())
        || !isDigits(request.getCustomerNo()) || !isDigits(request.getRunNumber())
        || !isDigits(request.getCheckDigit())) {
      return limitReply(400, "branchCode, accountType, customerNo, runNumber and checkDigit are required digits");
    }
    BigDecimal amount = request.getLimitAmount();
    if (amount == null || amount.signum() <= 0
        || amount.stripTrailingZeros().scale() > 2
        || amount.compareTo(new BigDecimal("999999999999.99")) > 0) {
      return limitReply(400, "limitAmount must be above 0, with at most 12 digits and 2 decimals");
    }
    try {
      limitAssignService.updateLimit(request);
      return limitReply(200, "Limit updated successfully");
    } catch (LimitAssignService.LimitException e) {
      return limitReply(e.getStatus(), e.getMessage());
    } catch (SQLException e) {
      logger.error("Exception in da_updateLimit", e);
      return limitReply(500, "Unable to update limit");
    }
  }

  private Response limitReply(int status, String message) {
    return Response.status(status)
        .entity(new UpdateLimitResponseDTO(message))
        .type(MediaType.APPLICATION_JSON)
        .build();
  }

  private boolean isDigits(String value) {
    return value != null && value.matches("[0-9]{1,10}");
  }

  private Response reply(int status, String message) {
    return Response.status(status)
        .entity(new UpdateDateResponseDTO(message))
        .type(MediaType.APPLICATION_JSON)
        .build();
  }

    @GET
    @Path("/da_getLoanList")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanListResDto> getLoanList(
            @Valid @BeanParam LoanListReqDto request) {
        try {
            return authService.getLoanList(request);
        } catch (Exception e) {
            logger.error("Failed to retrieve Loan List", e);
            LoanListResDto error = new LoanListResDto();
            error.setErrorMessage(utility.ExceptionErrors(e.getMessage()));
            error.setMBoolean(true);
            return java.util.Collections.singletonList(error);
        }
    }

    @GET
    @Path("/da_getGlAccounts")
    @Produces(MediaType.APPLICATION_JSON)
    public List<GlAccountResDto> getGlAccounts(
            @Valid @BeanParam GlAccountReqDto request) {
        try {
            return authService.getGlAccounts(request);
        } catch (Exception e) {
            logger.error("Failed to retrieve GL Accounts", e);
            GlAccountResDto error = new GlAccountResDto();
            error.setErrorMessage(utility.ExceptionErrors(e.getMessage()));
            error.setMBoolean(true);
            return java.util.Collections.singletonList(error);
        }
    }

    @GET
    @Path("/da_getLoanInfo")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanInfoResDto> getLoanInfo(
            @Valid @BeanParam LoanInfoReqDto request) {
        try {
            return authService.getLoanInfo(request);
        } catch (Exception e) {
            logger.error("Failed to retrieve Loan Info", e);
            LoanInfoResDto error = new LoanInfoResDto();
            error.setErrorMessage(utility.ExceptionErrors(e.getMessage()));
            error.setMBoolean(true);
            return java.util.Collections.singletonList(error);
        }
    }

    @PUT
    @Path("/da_authorizeBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public Response authorizeBookLoan(
            @Valid AuthBookReqDto request) throws Exception {
        return loanDecisionReply("authorize book loan", () -> authService.authorizeBookLoan(request));
    }

    @PUT
    @Path("/da_authorizeModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public Response authorizeModifyLoan(
            @Valid AuthModifyReqDto request) throws Exception {
        return loanDecisionReply("authorize modify loan", () -> authService.authorizeModifyLoan(request));
    }

    @PUT
    @Path("/da_authorizeCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public Response authorizeCancelLoan(
            @Valid AuthCancelLoanReqDto request) throws Exception {
        return loanDecisionReply("authorize cancel loan", () -> authService.authorizeCancelLoan(request));
    }

    @PUT
    @Path("/da_rejectBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public Response rejectBookLoan(
            @Valid RejectBookLoanReqDto request) throws Exception {
        return loanDecisionReply("reject book loan", () -> authService.rejectBookLoan(request));
    }

    @PUT
    @Path("/da_rejectModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public Response rejectModifyLoan(
            @Valid RejectModifyLoanReqDto request) throws Exception {
        return loanDecisionReply("reject modify loan", () -> authService.rejectModifyLoan(request));
    }

    @PUT
    @Path("/da_rejectCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public Response rejectCancelLoan(
            @Valid RejectCancelLoanReqDto request) throws Exception {
        return loanDecisionReply("reject cancel loan", () -> authService.rejectCancelLoan(request));
    }

    private Response loanDecisionReply(String operation, LoanDecisionAction action) {
        try {
            return Response.ok(action.execute())
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        } catch (Exception e) {
            logger.error("Failed to " + operation, e);
            LoanDecisionResDto error = new LoanDecisionResDto();
            error.setSuccess(false);
            error.setMBoolean(true);
            error.setErrorMessage(utility.ExceptionErrors(e.getMessage()));
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(error)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    @FunctionalInterface
    private interface LoanDecisionAction {
        LoanDecisionResDto execute() throws Exception;
    }
}
