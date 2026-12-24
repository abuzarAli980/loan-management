package com.teresol.core.api.web;

import com.teresol.core.api.dto.LoanModifyGetRequestDTO;
import com.teresol.core.api.dto.LoanModifyGetResponseDTO;
import com.teresol.core.api.dto.SystemDateRequestDTO;
import com.teresol.core.api.dto.SystemDateResponseDTO;
import com.teresol.core.api.dto.AuthorizeLoanDtos.*;
import com.teresol.core.api.services.AuthService;
import com.teresol.core.api.services.LoanModifyService;
import com.teresol.core.api.services.SetDateService;
import com.teresol.core.api.dto.UpdateDateRequestDTO;

import com.teresol.core.api.dto.LimitAssignRequestDTO;
import com.teresol.core.api.services.LimitAssignService;
import com.teresol.core.api.dto.UpdateLimitRequestDTO;
import java.util.List;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.core.Response;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.jboss.logging.Logger;

@Path("/capi")
public class MainResource {

    //@Inject
    //MainService mainService;

    @Inject
    SetDateService setDateService;

    @Inject
    LimitAssignService limitAssignService;

    @Inject
    LoanModifyService loanModifyService;

    @Inject
    Logger logger;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/getLoansInfo-LoanModify")
    @Operation(summary = "Get loan information for loan modification")
    @APIResponse(responseCode = "200", description = "Loan details", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(type = SchemaType.ARRAY, implementation = LoanModifyGetResponseDTO.class)))
    @APIResponse(responseCode = "400", description = "Loan number or year is invalid")
    @APIResponse(responseCode = "404", description = "Loan was not found")
    @APIResponse(responseCode = "500", description = "Loan details could not be retrieved")
    public List<LoanModifyGetResponseDTO> getLoanModifyInfo(
            @BeanParam LoanModifyGetRequestDTO loanModifyGetRequestDTO) {
        logger.info("Inside getLoanModifyInfo: " + loanModifyGetRequestDTO);
        return loanModifyService.getLoanModifyInfo(loanModifyGetRequestDTO);
    }

    @Inject
    AuthService authService;

    @GET
    @Path("/auth_getLoanList")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanListResDto> getLoanList(@BeanParam @Valid LoanListReqDto request) {
        if (request.getLoanOption() != null) {
            return authService.getLoanList(request);
        }
        if (request.getAuthStatus() != null) {
            return authService.getLoanList(request);
        }
        throw new BadRequestException("Invalid request parameters");
    }

    @GET
    @Path("/auth_getGlAccounts")
    @Produces(MediaType.APPLICATION_JSON)
    public List<GlAccountResDto> getGlAccounts(@BeanParam @Valid GlAccountReqDto request) {
        if (request.getBranchCode() != null) {
            return authService.getGlAccounts(request);
        }
        throw new BadRequestException("Invalid request parameters");
    }

    @GET
    @Path("/auth_getLoanInfo")
    @Produces(MediaType.APPLICATION_JSON)
    public List<LoanInfoResDto> getLoanInfo(@BeanParam @Valid LoanInfoReqDto request) {
        if (request.getLoanNo() != null) {
            return authService.getLoanInfo(request);
        }
        if (request.getLoanYear() != null) {
            return authService.getLoanInfo(request);
        }
        throw new BadRequestException("Invalid request parameters");
    }

    @PUT
    @Path("/authorizeBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response authorizeBookLoan(@Valid AuthBookReqDto request) {
        return authService.authorizeBookLoan(request);
    }

    @PUT
    @Path("/authorizeModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response authorizeModifyLoan(@Valid AuthModifyReqDto request) {
        return authService.authorizeModifyLoan(request);
    }

    @PUT
    @Path("/authorizeCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response authorizeCancelLoan(@Valid AuthCancelLoanReqDto request) {
        return authService.authorizeCancelLoan(request);
    }

    @PUT
    @Path("/rejectBookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rejectBookLoan(@Valid RejectBookLoanReqDto request) {
        return authService.rejectBookLoan(request);
    }

    @PUT
    @Path("/rejectModifyLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rejectModifyLoan(@Valid RejectModifyLoanReqDto request) {
        return authService.rejectModifyLoan(request);
    }

    @PUT
    @Path("/rejectCancelLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rejectCancelLoan(@Valid RejectCancelLoanReqDto request) {
        return authService.rejectCancelLoan(request);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/getSystemDate")
    @Operation(summary = "Get the system date for a branch")
    @APIResponse(responseCode = "200", description = "System date", content = @Content(mediaType = MediaType.APPLICATION_JSON, schema = @Schema(type = SchemaType.ARRAY, implementation = SystemDateResponseDTO.class)))
    @APIResponse(responseCode = "400", description = "Branch code is invalid")
    public List<SystemDateResponseDTO> getSystemDate(@BeanParam SystemDateRequestDTO requestDTO) {
        logger.info("Inside getSystemDate, branchCode: " + requestDTO.getBranchCode());
        return setDateService.getSystemDate(requestDTO);
    }

    @PUT
    @Path("/updateSystemDate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update the system date for a branch")
    public Response updateSystemDate(UpdateDateRequestDTO request) {
        logger.info("Inside updateSystemDate");
        return setDateService.updateSystemDate(request);
    }

    @GET
    @Path("/getLimit")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get the assigned limit of a customer account")
    public Response getLimit(@BeanParam LimitAssignRequestDTO request) {
        logger.info("Inside getLimit");
        return limitAssignService.getLimit(request);
    }

    @PUT
    @Path("/updateLimit")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update the limit amount of a customer account")
    public Response updateLimit(UpdateLimitRequestDTO request) {
        logger.info("Inside updateLimit");
        return limitAssignService.updateLimit(request);
    }
}