package com.teresol.dataaccess.ms.web;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

import com.teresol.dataaccess.ms.dto.*;
import com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos.*;
import com.teresol.dataaccess.ms.services.*;
import com.teresol.dataaccess.ms.util.*;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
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
    LoanBookService loanBookService;

    @Inject
    LimitAssignService limitAssignService;

    @Inject
    AuthService authService;

    @Inject
    Logger logger;
    
    @Inject
    Utility utility;

    @GET
    @Path("/loan-modify/get")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanModifyGetResponseDTO> getLoanModifyInfo(
            @BeanParam LoanModifyGetRequestDTO request) {
        logger.info("Processing loan modification inquiry request");
        return loanModifyService.getLoanModifyInfo(request);
    }

    @POST
    @Path("/loan-modify/post")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public List<LoanModifyPostResponseDTO> postLoanModifyInfo(
            LoanModifyPostRequestDTO request) {
        logger.info("Processing loan modification request");
        return loanModifyService.postLoanModifyInfo(request);
    }

    @GET
    @Path("/loan-inquire/get")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanInquireGetResponseDTO> getLoanInquireInfo(
            @BeanParam LoanInquireGetRequestDTO request) {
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
            @BeanParam LoanCancelGetRequestDTO request) {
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
            LoanCancelPostRequestDTO request) {
        logger.info("Processing loan cancellation request");
        return loanCancelService.postLoanCancelInfo(request);
    }

    @GET
    @Path("/da_getSystemDate")
    @Produces(MediaType.APPLICATION_JSON)
    public List<SystemDateResponseDTO> getSystemDate(@BeanParam SystemDateRequestDTO requestDTO) {
        try {
        logger.info("Request on da_getSystemDate, branchCode: "
            + (requestDTO == null ? null : requestDTO.getBranchCode()));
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
    public List<UpdateDateResponseDTO> updateSystemDate(UpdateDateRequestDTO request) {
        try {
        setDateService.updateSystemDate(request);
        return ApiResponseFactory.systemDateReply(200, "System date updated successfully");
        } catch (SetDateService.SetDateException e) {
        return ApiResponseFactory.systemDateReply(e.getStatus(), e.getMessage());
        } catch (SQLException e) {
        logger.error("Exception in da_updateSystemDate", e);
        return ApiResponseFactory.systemDateReply(500, "Unable to update system date");
        }
    }

    @GET
    @Path("/da_getLimit")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get the assigned limit of a customer account")
    public List<LimitAssignResponseDTO> getLimit(@BeanParam LimitAssignRequestDTO request) {
        try {
        return List.of(limitAssignService.getLimit(request));
        } catch (LimitAssignService.LimitException e) {
        LimitAssignResponseDTO error = new LimitAssignResponseDTO(e.getMessage());
        error.setmBoolean(true);
        return List.of(error);
        } catch (SQLException e) {
        logger.error("Exception in da_getLimit", e);
        LimitAssignResponseDTO error = new LimitAssignResponseDTO("Unable to fetch limit");
        error.setmBoolean(true);
        return List.of(error);
        }
    }

    @PUT
    @Path("/da_updateLimit")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update the limit amount of a customer account")
    public List<UpdateLimitResponseDTO> updateLimit(UpdateLimitRequestDTO request) {
        try {
        limitAssignService.updateLimit(request);
        return ApiResponseFactory.limitReply(200, "Limit updated successfully");
        } catch (LimitAssignService.LimitException e) {
        return ApiResponseFactory.limitReply(e.getStatus(), e.getMessage());
        } catch (SQLException e) {
        logger.error("Exception in da_updateLimit", e);
        return ApiResponseFactory.limitReply(500, "Unable to update limit");
        }
    }

    @GET
    @Path("/da_getLoanList")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanListResDto> getLoanList(
            @BeanParam LoanListReqDto request) {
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
            @BeanParam GlAccountReqDto request) {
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
            @BeanParam LoanInfoReqDto request) {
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
    public List<LoanDecisionResDto> authorizeBookLoan(
            AuthBookReqDto request) {
        return ApiResponseFactory.loanDecisionReply(
                "authorize book loan", () -> authService.authorizeBookLoan(request), logger, utility);
    }

    @PUT
    @Path("/da_authorizeModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public List<LoanDecisionResDto> authorizeModifyLoan(
            AuthModifyReqDto request) {
        return ApiResponseFactory.loanDecisionReply(
                "authorize modify loan", () -> authService.authorizeModifyLoan(request), logger, utility);
    }

    @PUT
    @Path("/da_authorizeCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public List<LoanDecisionResDto> authorizeCancelLoan(
            AuthCancelLoanReqDto request) {
        return ApiResponseFactory.loanDecisionReply(
                "authorize cancel loan", () -> authService.authorizeCancelLoan(request), logger, utility);
    }

    @PUT
    @Path("/da_rejectBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public List<LoanDecisionResDto> rejectBookLoan(
            RejectBookLoanReqDto request) {
        return ApiResponseFactory.loanDecisionReply(
                "reject book loan", () -> authService.rejectBookLoan(request), logger, utility);
    }

    @PUT
    @Path("/da_rejectModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public List<LoanDecisionResDto> rejectModifyLoan(
            RejectModifyLoanReqDto request) {
        return ApiResponseFactory.loanDecisionReply(
                "reject modify loan", () -> authService.rejectModifyLoan(request), logger, utility);
    }

    @PUT
    @Path("/da_rejectCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    public List<LoanDecisionResDto> rejectCancelLoan(
            RejectCancelLoanReqDto request) {
        return ApiResponseFactory.loanDecisionReply(
                "reject cancel loan", () -> authService.rejectCancelLoan(request), logger, utility);
    }
  @GET
  @Path("/da_getAccountTitle")
  @Produces(MediaType.APPLICATION_JSON)
  public List<AccountTitleResponseDTO> getAccountTitle(@BeanParam LoanBookRequestDTO request) {
      if (!isValidAccount(request)) {
          return List.of(AccountTitleResponseDTO.error("Invalid Parameters"));
      }
      try {
          return List.of(loanBookService.getAccountTitle(request));
      } catch (Exception e) {
          logger.error("Exception in da_getAccountTitle", e);
          return List.of(AccountTitleResponseDTO.error("Unable to fetch data"));
      }
  }

  @GET
  @Path("/da_getLimitsInfo")
  @Produces(MediaType.APPLICATION_JSON)
    public List<LimitsInfoResponseDTO> getLimitsInfo(@BeanParam LoanBookRequestDTO request) {
        if (!isValidAccount(request)) {
            return List.of(LimitsInfoResponseDTO.error("Invalid Parameters"));
        }
        try {
            return List.of(loanBookService.getLimitsInfo(request));
        } catch (Exception e) {
            logger.error("Exception in da_getLimitsInfo", e);
            return List.of(LimitsInfoResponseDTO.error("Unable to fetch data"));
        }
    }

  @GET
  @Path("/da_getAllBaseRate")
  @Produces(MediaType.APPLICATION_JSON)
  public List<BaseRateResponseDTO> getAllBaseRate() {
    try {
      return loanBookService.getAllBaseRate();
    } catch (Exception e) {
      logger.error("Exception in da_getAllBaseRate", e);
      return List.of(BaseRateResponseDTO.error("Unable to fetch base rates"));
    }
  }

  @POST
  @Path("/da_bookLoan")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Blocking
  @Operation(summary = "Book a new loan")
    public List<BookLoanResponseDTO> bookLoan(BookLoanRequestDTO request) {
        String error = validateBookLoan(request);
        if (error != null) {
            return List.of(BookLoanResponseDTO.error(error));
        }
        try {
            return List.of(loanBookService.bookLoan(request));
        } catch (Exception e) {
            logger.error("Exception in da_bookLoan", e);
            return List.of(BookLoanResponseDTO.error("Unable to book loan"));
        }
    }

    private String validateBookLoan(BookLoanRequestDTO r) {
    if (r == null) {
      return "Request body is required";
      }
    if (!matches(r.getBranchCode(), "[0-9]{4}") || !matches(r.getAccountType(), "[0-9]{4}")
        || !matches(r.getCustomerNo(), "[0-9]{6}") || !matches(r.getRunNumber(), "[0-9]{2}")
        || !matches(r.getCheckDigit(), "[0-9]")) {
      return "branchCode (4), accountType (4), customerNo (6), runNumber (2) and checkDigit (1) must be digits";
    }
    if (isBlankOrLong(r.getUserId(), 30)) {
      return "userId is required, at most 30 characters";
    }
    if (isBlankOrLong(r.getDocumentRefNo(), 12)) {
      return "documentRefNo is required, at most 12 characters";
    }
    if (isBlankOrLong(r.getRemarks(), 250)) {
      return "remarks is required, at most 250 characters";
    }
    BigDecimal amount = r.getDealAmount();
    if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2
        || amount.compareTo(new BigDecimal("999999999999.99")) > 0) {
      return "dealAmount must be above 0, with at most 12 digits and 2 decimals";
    }
    if (r.getNoOfDays() == null || r.getNoOfDays() < 1 || r.getNoOfDays() > 999) {
      return "noOfDays must be between 1 and 999";
    }
    if (isBlankOrLong(r.getBaseType(), 30)) {
      return "baseType is required";
    }
    BigDecimal spread = r.getSpreadRate();
    if (spread == null || spread.signum() < 0 || spread.stripTrailingZeros().scale() > 2
        || spread.compareTo(new BigDecimal("99.99")) > 0) {
      return "spreadRate must be between 0 and 99.99, with at most 2 decimals";
    }
    return null;
  }

    private boolean matches(String value, String regex) {
    return value != null && value.matches(regex);
    }

    private boolean isBlankOrLong(String value, int max) {
    return value == null || value.isBlank() || value.length() > max;
    }

    private boolean isValidAccount(LoanBookRequestDTO request) {
        return request != null && isDigits(request.getBranchCode()) && isDigits(request.getAccountType())
        && isDigits(request.getCustomerNo()) && isDigits(request.getRunNumber())
        && isDigits(request.getCheckDigit());
    }

    private boolean isDigits(String value) {
    return value != null && value.matches("[0-9]{1,10}");
    }
}
