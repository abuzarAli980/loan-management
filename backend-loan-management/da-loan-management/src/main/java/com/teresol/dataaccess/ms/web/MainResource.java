package com.teresol.dataaccess.ms.web;

import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

import com.teresol.dataaccess.ms.dto.*;
import com.teresol.dataaccess.ms.services.*;
import com.teresol.dataaccess.ms.util.Utility;

import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;
import jakarta.validation.Valid;

@Path("/data-access")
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
}
