package com.teresol.core.api.web;

import com.teresol.core.api.services.MainService;
import com.teresol.core.api.dto.LoanModifyGetRequestDTO;
import com.teresol.core.api.dto.LoanModifyGetResponseDTO;
import com.teresol.core.api.services.LoanModifyService;

import java.util.List;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.jboss.logging.Logger;

@Path("/capi")
public class MainResource {

    @Inject
    MainService mainService;

    @Inject
    LoanModifyService loanModifyService;

    @Inject
    Logger logger;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/getLoansInfo-LoanModify")
    @Operation(summary = "Get loan information for loan modification")
    @APIResponse(
            responseCode = "200",
            description = "Loan details",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(
                            type = SchemaType.ARRAY,
                            implementation = LoanModifyGetResponseDTO.class)))
    @APIResponse(responseCode = "400", description = "Loan number or year is invalid")
    @APIResponse(responseCode = "404", description = "Loan was not found")
    @APIResponse(responseCode = "500", description = "Loan details could not be retrieved")
    public List<LoanModifyGetResponseDTO> getLoanModifyInfo(
            @BeanParam LoanModifyGetRequestDTO loanModifyGetRequestDTO) {
        logger.info("Inside getLoanModifyInfo: " + loanModifyGetRequestDTO);
        return loanModifyService.getLoanModifyInfo(loanModifyGetRequestDTO);
    }
}

