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
  public UpdateDateResponseDTO updateSystemDate(UpdateDateRequestDTO request) {
    if (request == null
        || request.getBranchCode() == null || !request.getBranchCode().matches("[A-Za-z0-9]{1,4}")
        || request.getUpdatedBy() == null || request.getUpdatedBy().isBlank()
        || request.getUpdatedBy().length() > 30
        || request.getTodayDate() == null || request.getNextDate() == null
        || request.getYesterdayDate() == null) {
      return UpdateDateResponseDTO.error(
          "branchCode, todayDate, nextDate, yesterdayDate and updatedBy are required and must be valid");
    }
    if (!request.getYesterdayDate().isBefore(request.getTodayDate())
        || !request.getNextDate().isAfter(request.getTodayDate())) {
      return UpdateDateResponseDTO.error("Dates must be in order: yesterdayDate < todayDate < nextDate");
    }

    try {
      if (setDateService.updateSystemDate(request) == 0) {
        return UpdateDateResponseDTO.error("No system date found for this branch");
      }
      return new UpdateDateResponseDTO("System date updated successfully");
    } catch (SQLException e) {
      logger.error("Exception in da_updateSystemDate", e);
      // -530 is a foreign key violation: updatedBy is not in app_user
      if (e.getErrorCode() == -530) {
        return UpdateDateResponseDTO.error("updatedBy is not a known user");
      }
      return UpdateDateResponseDTO.error("Unable to update system date");
    } catch (Exception e) {
      logger.error("Exception in da_updateSystemDate", e);
      return UpdateDateResponseDTO.error("Unable to update system date");
    }
  }

  @GET
  @Path("/da_getLimit")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(summary = "Get the assigned limit of a customer account")
  public LimitAssignResponseDTO getLimit(@BeanParam LimitAssignRequestDTO request) {
    if (!isDigits(request.getBranchCode()) || !isDigits(request.getAccountType())
        || !isDigits(request.getCustomerNo()) || !isDigits(request.getRunNumber())
        || !isDigits(request.getCheckDigit())) {
      return LimitAssignResponseDTO.error(
          "branchCode, accountType, customerNo, runNumber and checkDigit are required digits");
    }
    try {
      return limitAssignService.getLimit(request);
    } catch (Exception e) {
      logger.error("Exception in da_getLimit", e);
      return LimitAssignResponseDTO.error("Unable to fetch limit");
    }
  }

  @PUT
  @Path("/da_updateLimit")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(summary = "Update the limit amount of a customer account")
  public UpdateLimitResponseDTO updateLimit(UpdateLimitRequestDTO request) {
    if (request == null
        || !isDigits(request.getBranchCode()) || !isDigits(request.getAccountType())
        || !isDigits(request.getCustomerNo()) || !isDigits(request.getRunNumber())
        || !isDigits(request.getCheckDigit())) {
      return UpdateLimitResponseDTO.error(
          "branchCode, accountType, customerNo, runNumber and checkDigit are required digits");
    }
    BigDecimal amount = request.getLimitAmount();
    if (amount == null || amount.signum() <= 0
        || amount.stripTrailingZeros().scale() > 2
        || amount.compareTo(new BigDecimal("999999999999.99")) > 0) {
      return UpdateLimitResponseDTO.error("limitAmount must be above 0, with at most 12 digits and 2 decimals");
    }
    try {
      return limitAssignService.updateLimit(request);
    } catch (Exception e) {
      logger.error("Exception in da_updateLimit", e);
      return UpdateLimitResponseDTO.error("Unable to update limit");
    }
  }

  @GET
  @Path("/da_getAccountTitle")
  @Produces(MediaType.APPLICATION_JSON)
  public AccountTitleResponseDTO getAccountTitle(@BeanParam LoanBookRequestDTO request) {
    if (!isValidAccount(request)) {
      return AccountTitleResponseDTO.error("Invalid Parameters");
    }
    try {
      return loanBookService.getAccountTitle(request);
    } catch (Exception e) {
      logger.error("Exception in da_getAccountTitle", e);
      return AccountTitleResponseDTO.error("Unable to fetch data");
    }
  }

  @GET
  @Path("/da_getLimitsInfo")
  @Produces(MediaType.APPLICATION_JSON)
  public LimitsInfoResponseDTO getLimitsInfo(@BeanParam LoanBookRequestDTO request) {
    if (!isValidAccount(request)) {
      return LimitsInfoResponseDTO.error("Invalid Parameters");
    }
    try {
      return loanBookService.getLimitsInfo(request);
    } catch (Exception e) {
      logger.error("Exception in da_getLimitsInfo", e);
      return LimitsInfoResponseDTO.error("Unable to fetch data");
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
  public BookLoanResponseDTO bookLoan(BookLoanRequestDTO request) {
    String error = validateBookLoan(request);
    if (error != null) {
      return BookLoanResponseDTO.error(error);
    }
    try {
      return loanBookService.bookLoan(request);
    } catch (Exception e) {
      logger.error("Exception in da_bookLoan", e);
      return BookLoanResponseDTO.error("Unable to book loan");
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

  private boolean isDigits(String value) {
    return value != null && value.matches("[0-9]{1,10}");
  }
}