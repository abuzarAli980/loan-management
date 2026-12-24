package com.teresol.core.api.web;

import com.teresol.core.api.dto.LoanModifyGetRequestDTO;
import com.teresol.core.api.dto.LoanModifyGetResponseDTO;
import com.teresol.core.api.dto.SystemDateRequestDTO;
import com.teresol.core.api.dto.SystemDateResponseDTO;
import com.teresol.core.api.services.LoanModifyService;
import com.teresol.core.api.services.SetDateService;
import com.teresol.core.api.dto.UpdateDateRequestDTO;

import com.teresol.core.api.dto.LimitAssignRequestDTO;
import com.teresol.core.api.services.LimitAssignService;
import com.teresol.core.api.dto.UpdateLimitRequestDTO;
import com.teresol.core.api.dto.LoanBookRequestDTO;
import com.teresol.core.api.services.LoanBookService;
import com.teresol.core.api.dto.BookLoanRequestDTO;
import java.util.List;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.core.Response;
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

    @GET
    @Path("/getAccountTitle")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAccountTitle(@BeanParam LoanBookRequestDTO request) {
        logger.info("Inside getAccountTitle");
        return loanBookService.getAccountTitle(request);
    }

    @GET
    @Path("/getLimitsInfo")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getLimitsInfo(@BeanParam LoanBookRequestDTO request) {
        logger.info("Inside getLimitsInfo");
        return loanBookService.getLimitsInfo(request);
    }

    @GET
    @Path("/getAllBaseRate")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllBaseRate() {
        logger.info("Inside getAllBaseRate");
        return loanBookService.getAllBaseRate();
    }

    @POST
    @Path("/bookLoan")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Book a new loan")
    public Response bookLoan(BookLoanRequestDTO request) {
        logger.info("Inside bookLoan");
        return loanBookService.bookLoan(request);
    }
}