package com.teresol.core.api.web;

import com.teresol.core.api.dto.*;
import com.teresol.core.api.services.*;

import com.teresol.core.api.util.Utility;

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
    Logger logger;

    @Inject
    Utility utility;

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
        if (loanInquireGetRequestDTO == null || loanInquireGetRequestDTO.getLoanNo() == null || loanInquireGetRequestDTO.getLoanYear() == null) {
            LoanInquireGetResponseDTO response = new LoanInquireGetResponseDTO();
            response.setErrorMessage("Loan No. and Loan Year are required");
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
}

