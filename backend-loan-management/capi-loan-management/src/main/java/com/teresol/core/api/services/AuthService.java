package com.teresol.core.api.services;
import com.teresol.core.api.dto.authorize.*;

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

    public List<LoanDecisionResDto> authorizeBookLoan(AuthBookReqDto request) {
        return loanDataAccessClientObj.authorizeBookLoan(request);
    }

    public List<VoucherEntryResDto> getVoucherEntries(VoucherEntryReqDto request) {
        return loanDataAccessClientObj.getVoucherEntries(request);
    }

    public List<LoanDecisionResDto> authorizeModifyLoan(AuthModifyReqDto request) {
        return loanDataAccessClientObj.authorizeModifyLoan(request);
    }

    public List<LoanDecisionResDto> authorizeCancelLoan(AuthCancelLoanReqDto request) {
        return loanDataAccessClientObj.authorizeCancelLoan(request);
    }

    public List<LoanDecisionResDto> rejectBookLoan(RejectBookLoanReqDto request) {
        return loanDataAccessClientObj.rejectBookLoan(request);
    }

    public List<LoanDecisionResDto> rejectModifyLoan(RejectModifyLoanReqDto request) {
        return loanDataAccessClientObj.rejectModifyLoan(request);
    }

    public List<LoanDecisionResDto> rejectCancelLoan(RejectCancelLoanReqDto request) {
        return loanDataAccessClientObj.rejectCancelLoan(request);
    }
}
