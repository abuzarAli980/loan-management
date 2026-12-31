"use strict";

// Pluggable backend adapter:
//   - XState machines ALWAYS call methods on this adapter (`backend.<method>()`).
//   - `BACKEND_MODE=capi` switches all UCs to live Quarkus CAPI.
//   - `AUTH_PROFILE_MODE=capi` switches Auth/Session (`/api/user-activities`,
//     `/api/session/sign-on`, `/api/session/sign-off`) independently.
//   - `STUB_USECASES=CRM_LM_UC1_ASSIGN_LIMIT,...` lets specific UCs stay on
//     `stubStore` while colleagues finish in-flight backend refactors.

const { stubStore } = require("./stubStore");
const { capiClient } = require("./capiClient");

function parseStubUseCases() {
  const raw = String(process.env.STUB_USECASES || "");
  return new Set(
    raw
      .split(",")
      .map((s) => s.trim())
      .filter(Boolean)
  );
}

function bindDomainMethods(domainSource, authSource, meta) {
  return {
    ...meta,

    // Auth & Session (Diagram 0)
    getUserProfile: (auth) => authSource.getUserProfile(auth),
    signOn: (auth) => authSource.signOn(auth),
    signOff: (auth) => authSource.signOff(auth),

    // Domain methods used by UseCase machines
    getInitContext: (ctx) => domainSource.getInitContext(ctx),
    setBranchDate: (ctx, nextDate) => domainSource.setBranchDate(ctx, nextDate),
    lookupCustomerForLimit: (ctx, customerNo) =>
      domainSource.lookupCustomerForLimit(ctx, customerNo),
    assignLimit: (ctx, customerNo, totalLimit) =>
      domainSource.assignLimit(ctx, customerNo, totalLimit),
    lookupAccountTitle: (ctx, accountNo) =>
      domainSource.lookupAccountTitle(ctx, accountNo),
    checkAccountLimit: (ctx, accountNo) =>
      domainSource.checkAccountLimit(ctx, accountNo),
    bookLoan: (ctx, payload) => domainSource.bookLoan(ctx, payload),
    fetchLoanForModify: (ctx, loanNo, loanYear) =>
      domainSource.fetchLoanForModify(ctx, loanNo, loanYear),
    parkModification: (ctx, loanNo, loanYear, changes) =>
      domainSource.parkModification(ctx, loanNo, loanYear, changes),
    fetchLoanForCancel: (ctx, loanNo, loanYear) =>
      domainSource.fetchLoanForCancel(ctx, loanNo, loanYear),
    parkCancellation: (ctx, loanNo, loanYear) =>
      domainSource.parkCancellation(ctx, loanNo, loanYear),
    inquireLoan: (ctx, loanNo, loanYear) =>
      domainSource.inquireLoan(ctx, loanNo, loanYear),
    getPendingLoans: (ctx, actionType) =>
      domainSource.getPendingLoans(ctx, actionType),
    getAuthLoanDetail: (ctx, loanNo, loanYear, actionType, listMeta) =>
      domainSource.getAuthLoanDetail(ctx, loanNo, loanYear, actionType, listMeta),
    decideAuthorization: (ctx, loanNo, loanYear, expectedOption, approved, viewedLoan) =>
      domainSource.decideAuthorization(
        ctx,
        loanNo,
        loanYear,
        expectedOption,
        approved,
        viewedLoan
      ),
  };
}

function createBackendAdapter() {
  const mode = (process.env.BACKEND_MODE || "stub").toLowerCase();
  const authMode = (process.env.AUTH_PROFILE_MODE || mode).toLowerCase();
  const stubUseCases = parseStubUseCases();

  const defaultDomain = mode === "capi" ? capiClient : stubStore;
  const authSource = authMode === "capi" ? capiClient : stubStore;

  const adapter = bindDomainMethods(defaultDomain, authSource, {
    mode,
    authMode,
    stubUseCases: Array.from(stubUseCases),
  });

  adapter.forUseCase = (useCaseId) => {
    const useStub = mode !== "capi" || stubUseCases.has(useCaseId);
    return bindDomainMethods(useStub ? stubStore : capiClient, authSource, {
      mode: useStub ? "stub" : "capi",
      authMode,
    });
  };

  return adapter;
}

module.exports = { createBackendAdapter };
