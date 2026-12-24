package com.teresol.dataaccess.ms.web;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.teresol.dataaccess.ms.dto.*;
import com.teresol.dataaccess.ms.services.LimitAssignService;
import com.teresol.dataaccess.ms.services.LoanBookService;
import com.teresol.dataaccess.ms.services.LoanModifyService;
import com.teresol.dataaccess.ms.services.SetDateService;

import io.smallrye.common.annotation.Blocking;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.jboss.logging.Logger;

@Path("/data-access")
public class MainResource {

  @Inject
  LoanModifyService loanModifyService;

  @Inject
  SetDateService setDateService;

  @Inject
  LimitAssignService limitAssignService;

  @Inject
  LoanBookService loanBookService;

  @Inject
  Logger logger;

  @GET
  @Path("/loan-modify/get")
  @Produces(MediaType.APPLICATION_JSON)
  @Blocking
  @Operation(summary = "Retrieve loan details for loan modification")
  @APIResponse(responseCode = "200", description = "Loan details", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(type = SchemaType.ARRAY, implementation = LoanModifyGetResponseDTO.class)))
  @APIResponse(responseCode = "400", description = "Loan number or year is invalid")
  @APIResponse(responseCode = "404", description = "Loan was not found")
  @APIResponse(responseCode = "500", description = "Loan details could not be retrieved")
  public List<LoanModifyGetResponseDTO> getLoanModifyInfo(
      @Valid @BeanParam LoanModifyGetRequestDTO request) {
    String loanNo = request.getLoanNo() == null ? "" : request.getLoanNo().trim();
    String loanYear = request.getLoanYear() == null ? "" : request.getLoanYear().trim();
    if (!loanNo.matches("[0-9]{4}") || !loanYear.matches("[0-9]{4}")) {
      throw new BadRequestException("loan_no and loan_year must each contain four digits");
    }

    LoanModifyGetResponseDTO loan;
    try {
      short year = Short.parseShort(loanYear);
      loan = loanModifyService.getLoanModifyInfo(loanNo, year);
    } catch (SQLException e) {
      logger.error("Failed to retrieve loan details for " + loanNo + "/" + loanYear, e);
      throw new InternalServerErrorException("Unable to retrieve loan details", e);
    }
    if (loan == null) {
      throw new NotFoundException("Loan " + loanNo + "/" + loanYear + " was not found");
    }
    return List.of(loan);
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

  @GET
  @Path("/da_getAccountTitle")
  @Produces(MediaType.APPLICATION_JSON)
  public Response getAccountTitle(@BeanParam LoanBookRequestDTO request) {
    if (!isValidAccount(request)) {
      return loanBookReply(400, "branchCode, accountType, customerNo, runNumber and checkDigit are required digits");
    }
    try {
      AccountTitleResponseDTO result = loanBookService.getAccountTitle(request);
      return result == null
          ? loanBookReply(404, "Account number does not exist")
          : Response.ok(result).build();
    } catch (SQLException e) {
      logger.error("Exception in da_getAccountTitle", e);
      return loanBookReply(500, "Unable to fetch data");
    }
  }

  @GET
  @Path("/da_getLimitsInfo")
  @Produces(MediaType.APPLICATION_JSON)
  public Response getLimitsInfo(@BeanParam LoanBookRequestDTO request) {
    if (!isValidAccount(request)) {
      return loanBookReply(400, "branchCode, accountType, customerNo, runNumber and checkDigit are required digits");
    }
    try {
      LimitsInfoResponseDTO result = loanBookService.getLimitsInfo(request);
      return result == null
          ? loanBookReply(404, "No active limit found for this account")
          : Response.ok(result).build();
    } catch (SQLException e) {
      logger.error("Exception in da_getLimitsInfo", e);
      return loanBookReply(500, "Unable to fetch data");
    }
  }

  @GET
  @Path("/da_getAllBaseRate")
  @Produces(MediaType.APPLICATION_JSON)
  public Response getAllBaseRate() {
    try {
      return Response.ok(loanBookService.getAllBaseRate()).build();
    } catch (SQLException e) {
      logger.error("Exception in da_getAllBaseRate", e);
      return loanBookReply(500, "Unable to fetch base rates");
    }
  }

  @POST
  @Path("/da_bookLoan")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Blocking
  @Operation(summary = "Book a new loan")
  public Response bookLoan(BookLoanRequestDTO request) {
    String error = validateBookLoan(request);
    if (error != null) {
      return loanBookReply(400, error);
    }
    try {
      return Response.status(201).entity(loanBookService.bookLoan(request)).build();
    } catch (LoanBookService.BookLoanException e) {
      return loanBookReply(e.getStatus(), e.getMessage());
    } catch (SQLException e) {
      logger.error("Exception in da_bookLoan", e);
      // -911 and -913 are deadlock or lock timeout
      if (e.getErrorCode() == -911 || e.getErrorCode() == -913) {
        return loanBookReply(409, "Another transaction is in progress, please try again");
      }
      return loanBookReply(500, "Unable to book loan");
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
    return isDigits(request.getBranchCode()) && isDigits(request.getAccountType())
        && isDigits(request.getCustomerNo()) && isDigits(request.getRunNumber())
        && isDigits(request.getCheckDigit());
  }

  private Response loanBookReply(int status, String message) {
    LoanBookMessageDTO body = new LoanBookMessageDTO();
    body.setMessage(message);
    return Response.status(status).entity(body).type(MediaType.APPLICATION_JSON).build();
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
}