package com.teresol.core.api.services;
import com.teresol.core.api.dto.AuthorizeLoanDtos.*;

import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RequestScoped
public class AuthService {
    @Inject
    @RestClient
    LoanDataAccessClient loanDataAccessClientObj;

    public List<LoanListResDto> getLoanList(
            LoanListReqDto request) {
        return loanDataAccessClientObj.getLoanList(request);
    }

    public List<GlAccountResDto> getGlAccounts(
            GlAccountReqDto request) {
        return loanDataAccessClientObj.getGlAccounts(request);
    }

    public List<LoanInfoResDto> getLoanInfo(
            LoanInfoReqDto request) {
        return loanDataAccessClientObj.getLoanInfo(request);
    }

    public Response authorizeBookLoan(AuthBookReqDto request) {
        return forward(loanDataAccessClientObj.authorizeBookLoan(request));
    }

    public Response authorizeModifyLoan(AuthModifyReqDto request) {
        return forward(loanDataAccessClientObj.authorizeModifyLoan(request));
    }

    public Response authorizeCancelLoan(AuthCancelLoanReqDto request) {
        return forward(loanDataAccessClientObj.authorizeCancelLoan(request));
    }

    public Response rejectBookLoan(RejectBookLoanReqDto request) {
        return forward(loanDataAccessClientObj.rejectBookLoan(request));
    }

    public Response rejectModifyLoan(RejectModifyLoanReqDto request) {
        return forward(loanDataAccessClientObj.rejectModifyLoan(request));
    }

    public Response rejectCancelLoan(RejectCancelLoanReqDto request) {
        return forward(loanDataAccessClientObj.rejectCancelLoan(request));
    }

    private Response forward(Response dataAccessResponse) {
        try (Response response = dataAccessResponse) {
            Response.ResponseBuilder result = Response.status(response.getStatus());
            if (response.hasEntity()) {
                result.entity(response.readEntity(byte[].class))
                        .type(response.getMediaType() == null
                                ? MediaType.TEXT_PLAIN_TYPE
                                : response.getMediaType());
            }
            return result.build();
        }
    }
}
