package com.teresol.dataaccess.ms.web;

import java.sql.SQLException;
import java.util.List;

import com.teresol.dataaccess.ms.dto.*;
import com.teresol.dataaccess.ms.services.LoanModifyService;
import com.teresol.dataaccess.ms.services.AuthService;
import com.teresol.dataaccess.ms.util.Utility;
import com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos.*;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.jboss.logging.Logger;
import jakarta.validation.Valid;

@Path("/data-access")
public class MainResource {

    @Inject
    LoanModifyService loanModifyService;

    @Inject
    Logger logger;

    @GET
    @Path("/loan-modify/get")
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    @Operation(summary = "Retrieve loan details for loan modification")
    @APIResponse(
            responseCode = "200",
            description = "Loan details",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(type = SchemaType.ARRAY, implementation = LoanModifyGetResponseDTO.class)))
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

    @Inject
    AuthService authService;

    @Inject
    Utility utility;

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
            return java.util.Collections.singletonList(error);
        }
    }

}