package com.teresol.core.api.web;

import com.teresol.core.api.services.MainService;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/capi")
public class MainResource {

    @Inject
    MainService mainService;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    @Path("/getuserinfo")
    @Operation(summary = "Get user information")
    @APIResponse(responseCode = "501", description = "User information is not implemented")
    public Response getUserInfo(Object loginRequest) {
        return mainService.getUserInfo(loginRequest);
    }

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @Path("/getLoansInfo-LoanModify")
    @Operation(summary = "Get loan information for loan modification")
    @APIResponse(responseCode = "501", description = "Loan information is not implemented")
    public Response getLoans() {
        return mainService.getLoans();
    }
}

