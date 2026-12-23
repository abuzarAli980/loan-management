package com.teresol.core.api.webclient;

import com.teresol.core.api.dto.LoanModifyGetRequestDTO;
import com.teresol.core.api.dto.AuthorizeLoanDtos.*;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.BeanParam;

@RegisterRestClient(configKey = "data-access")
public interface LoanDataAccessClient {

    @GET 
    @Path("/get")
    @Produces(MediaType.APPLICATION_JSON)
    Response getLoanModifyInfo(@BeanParam LoanModifyGetRequestDTO request);

    @GET
    @Path("/da_getLoanList")
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanListResDto> getLoanList(@BeanParam LoanListReqDto request);

    @GET
    @Path("/da_getGlAccounts")
    @Produces(MediaType.APPLICATION_JSON)
    List<GlAccountResDto> getGlAccounts(@BeanParam GlAccountReqDto request);

    @GET
    @Path("/da_getLoanInfo")
    @Produces(MediaType.APPLICATION_JSON)
    List<LoanInfoResDto> getLoanInfo(@BeanParam LoanInfoReqDto request);
}
