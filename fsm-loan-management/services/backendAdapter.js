"use strict";

// Pluggable backend adapter:
//   - XState machines ALWAYS call methods on this adapter (`backend.<method>()`).
//   - Flipping `BACKEND_MODE=capi` (or `AUTH_PROFILE_MODE=capi` for Login first)
//     switches from in-memory `stubStore` to live Quarkus CAPI with zero changes
//     to any XState machine or the Vue frontend.

const { stubStore } = require("./stubStore");
const { capiClient } = require("./capiClient");

function createBackendAdapter() {
  const mode = (process.env.BACKEND_MODE || "stub").toLowerCase();
  const authMode = (process.env.AUTH_PROFILE_MODE || mode).toLowerCase();

  const domainSource = mode === "capi" ? capiClient : stubStore;
  const authSource = authMode === "capi" ? capiClient : stubStore;

  return {
    mode,
    authMode,

    // Auth / Login profile (can switch to live Quarkus CAPI + DB2 independently in Phase 4)
    getUserProfile: (auth) => authSource.getUserProfile(auth),

    // Domain methods used by the 9 UseCase machines
    getInitContext: (ctx) => domainSource.getInitContext(ctx),
    setBranchDate: (ctx, nextDate) => domainSource.setBranchDate(ctx, nextDate),
    lookupCustomerForLimit: (ctx, accountNo) => domainSource.lookupCustomerForLimit(ctx, accountNo),
    assignLimit: (ctx, accountNo, totalLimit) => domainSource.assignLimit(ctx, accountNo, totalLimit),
    lookupAccountTitle: (ctx, accountNo) => domainSource.lookupAccountTitle(ctx, accountNo),
    checkAccountLimit: (ctx, accountNo) => domainSource.checkAccountLimit(ctx, accountNo),
    bookLoan: (ctx, payload) => domainSource.bookLoan(ctx, payload),
    fetchLoanForModify: (ctx, loanNo, loanYear) => domainSource.fetchLoanForModify(ctx, loanNo, loanYear),
    parkModification: (ctx, loanNo, loanYear, changes) =>
      domainSource.parkModification(ctx, loanNo, loanYear, changes),
    fetchLoanForCancel: (ctx, loanNo, loanYear) => domainSource.fetchLoanForCancel(ctx, loanNo, loanYear),
    parkCancellation: (ctx, loanNo, loanYear) => domainSource.parkCancellation(ctx, loanNo, loanYear),
    inquireLoan: (ctx, loanNo, loanYear) => domainSource.inquireLoan(ctx, loanNo, loanYear),
    getPendingLoans: (ctx, actionType) => domainSource.getPendingLoans(ctx, actionType),
    decideAuthorization: (ctx, loanNo, loanYear, expectedOption, approved) =>
      domainSource.decideAuthorization(ctx, loanNo, loanYear, expectedOption, approved),
  };
}

module.exports = { createBackendAdapter };
