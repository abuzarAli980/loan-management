package com.teresol.core.api.services;
import com.teresol.core.api.dto.AuthorizeLoanDtos.*;

import java.util.List;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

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
}
