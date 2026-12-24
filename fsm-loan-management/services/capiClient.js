"use strict";

// Live Quarkus CAPI HTTP client (used when BACKEND_MODE=capi or AUTH_PROFILE_MODE=capi).
// Always forwards the authenticated user's Bearer JWT + X-LOGGING-ID header so
// Quarkus CAPI (`quarkus-oidc`) derives trusted userId & branchCode from IBM DB2.

const axios = require("axios");

function capiHeaders(auth) {
  return {
    "Content-Type": "application/json",
    ...(auth?.rawToken ? { Authorization: `Bearer ${auth.rawToken}` } : {}),
    ...(auth?.loggingId ? { "X-LOGGING-ID": auth.loggingId } : {}),
  };
}

function baseUrl() {
  return (process.env.CAPI_BASE_URL || "http://localhost:8081").replace(/\/$/, "");
}

const capiClient = {
  async getUserProfile(auth) {
    const res = await axios.get(`${baseUrl()}/api/user-activities`, {
      headers: capiHeaders(auth),
    });
    return res.data;
  },

  // Remaining endpoints will be wired as Quarkus CAPI controllers are implemented
  // in Phase 4+, using the exact same `capiHeaders(ctx.auth)` helper.
  async getInitContext(ctx) {
    const res = await axios.get(`${baseUrl()}/api/system/init-context`, {
      headers: capiHeaders(ctx.auth),
    });
    return res.data;
  },

  async inquireLoan(ctx, loanNo, loanYear) {
    const res = await axios.get(`${baseUrl()}/api/loans/${loanYear}/${loanNo}`, {
      headers: capiHeaders(ctx.auth),
    });
    return res.data;
  },
};

module.exports = { capiClient };
