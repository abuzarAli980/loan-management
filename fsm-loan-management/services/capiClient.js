"use strict";

// Live Quarkus CAPI HTTP client (used when BACKEND_MODE=capi or AUTH_PROFILE_MODE=capi).
// Always forwards the authenticated user's Bearer JWT + X-LOGGING-ID header so
// Quarkus CAPI (`quarkus-oidc`) derives trusted userId & branchCode from IBM DB2.

const axios = require("axios");
const { BusinessError } = require("./stubStore");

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

function addDaysIso(isoDate, days) {
  const [y, m, d] = String(isoDate).split("-").map(Number);
  const dt = new Date(y, m - 1, d + Number(days));
  const yy = dt.getFullYear();
  const mm = String(dt.getMonth() + 1).padStart(2, "0");
  const dd = String(dt.getDate()).padStart(2, "0");
  return `${yy}-${mm}-${dd}`;
}

// Normalizes Teresol CAPI responses (single DTO or List<DTO>, `mBoolean` or `mboolean`).
// Throws BusinessError if CAPI signals a business error so XState `onError` handles it.
function unwrapCapi(data, { expectList = false } = {}) {
  const first = Array.isArray(data) ? data[0] : data;
  if (first && (first.mBoolean === true || first.mboolean === true)) {
    throw new BusinessError(first.errorMessage || first.message || "Backend request failed");
  }
  return expectList ? (Array.isArray(data) ? data : data ? [data] : []) : first;
}

function rethrowCapiError(err) {
  if (err instanceof BusinessError) throw err;
  const status = err?.response?.status;
  const payload = err?.response?.data;
  const msg =
    payload?.errorMessage ||
    payload?.message ||
    (typeof payload === "string" && payload.trim()) ||
    err?.message ||
    "CAPI request failed";
  throw new BusinessError(msg, status || 200);
}

const capiClient = {
  async getUserProfile(auth) {
    try {
      const res = await axios.get(`${baseUrl()}/capi/user-activities`, {
        headers: capiHeaders(auth),
      });
      return unwrapCapi(res.data);
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async getInitContext(ctx) {
    try {
      const branchCode = ctx.session.branchCode;
      const res = await axios.get(`${baseUrl()}/capi/getSystemDate`, {
        params: { branchCode },
        headers: capiHeaders(ctx.auth),
      });
      const dto = unwrapCapi(res.data);
      const branchName = ctx.session.branchName || branchCode;
      return {
        branchDate: dto?.todayDate || ctx.session.branchDate,
        branches: [{ value: branchCode, option: `${branchCode} - ${branchName}` }],
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async setBranchDate(ctx, nextDate) {
    try {
      const { branchCode, userId } = ctx.session;
      // Fetch live current date first so yesterdayDate < todayDate < nextDate holds
      const currentRes = await axios.get(`${baseUrl()}/capi/getSystemDate`, {
        params: { branchCode },
        headers: capiHeaders(ctx.auth),
      });
      const currentDto = unwrapCapi(currentRes.data);
      const currentDate = currentDto?.todayDate || ctx.session.branchDate;

      if (!nextDate || nextDate <= currentDate) {
        throw new BusinessError("Next date must always be greater than current date.");
      }

      const res = await axios.put(
        `${baseUrl()}/capi/updateSystemDate`,
        {
          branchCode,
          yesterdayDate: currentDate,
          todayDate: nextDate,
          nextDate: addDaysIso(nextDate, 1),
          updatedBy: userId,
        },
        { headers: capiHeaders(ctx.auth) }
      );
      unwrapCapi(res.data);
      return { branchDate: nextDate };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async inquireLoan(ctx, loanNo, loanYear) {
    try {
      const res = await axios.get(`${baseUrl()}/capi/loans/${loanYear}/${loanNo}`, {
        headers: capiHeaders(ctx.auth),
      });
      return { loanData: unwrapCapi(res.data) };
    } catch (err) {
      rethrowCapiError(err);
    }
  },
};

module.exports = { capiClient, unwrapCapi };
