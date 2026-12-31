"use strict";

// Live Quarkus CAPI HTTP client (used when BACKEND_MODE=capi or AUTH_PROFILE_MODE=capi).
// Always forwards the authenticated user's Bearer JWT + X-LOGGING-ID header so
// Quarkus CAPI (`quarkus-oidc`) derives trusted identity from verified Keycloak tokens.

const axios = require("axios");
const { BusinessError } = require("./stubStore");
const {
  cleanDigits,
  padLoanNo,
  normalizeLoanYear,
  splitAccountNo,
  joinDocRef,
  toDbBaseType,
  formatAccountCurrency,
  extractBranchGlPair,
  mapBaseRatesToKiborMap,
  mapLoanDetailDtoToFe,
  localDateTimeNowIso,
  mapLoanListRowToFe,
  mapAuthLoanInfoToFe,
  mapVoucherEntriesToFe,
} = require("./capiMappers");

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
// Also treats a non-empty `errorMessage` as a business error in case a DTO omits @JsonProperty("mBoolean").
function unwrapCapi(data, { expectList = false, errorHttpStatus = 200 } = {}) {
  const first = Array.isArray(data) ? data[0] : data;
  const hasErrorFlag =
    first &&
    (first.mBoolean === true ||
      first.mboolean === true ||
      (typeof first.errorMessage === "string" && first.errorMessage.trim().length > 0));
  if (hasErrorFlag) {
    throw new BusinessError(
      first.errorMessage || first.message || "Backend request failed",
      errorHttpStatus
    );
  }
  return expectList ? (Array.isArray(data) ? data : data ? [data] : []) : first;
}

function rethrowCapiError(err, fallbackHttpStatus = 200) {
  if (err instanceof BusinessError) throw err;
  const status = err?.response?.status;
  const rawPayload = err?.response?.data;
  const payload = Array.isArray(rawPayload) ? rawPayload[0] : rawPayload;
  const msg =
    payload?.errorMessage ||
    payload?.message ||
    (typeof rawPayload === "string" && rawPayload.trim()) ||
    err?.message ||
    "CAPI request failed";
  throw new BusinessError(msg, status || fallbackHttpStatus);
}

async function fetchBranchGlPair(auth, branchCode) {
  try {
    const res = await axios.get(`${baseUrl()}/capi/auth_getGlAccounts`, {
      params: { branch_code: branchCode },
      headers: capiHeaders(auth),
    });
    const rows = unwrapCapi(res.data, { expectList: true });
    return extractBranchGlPair(rows);
  } catch {
    return { assetGl: "", incomeGl: "", assetIden: "A" };
  }
}

async function fetchKiborRatesMap(auth) {
  try {
    const res = await axios.get(`${baseUrl()}/capi/getAllBaseRate`, {
      headers: capiHeaders(auth),
    });
    const rows = unwrapCapi(res.data, { expectList: true });
    return mapBaseRatesToKiborMap(rows);
  } catch {
    return null;
  }
}

const capiClient = {
  // 0. Auth & Session endpoints (Diagram 0)
  async getUserProfile(auth) {
    try {
      const res = await axios.get(`${baseUrl()}/capi/user-activities`, {
        headers: capiHeaders(auth),
      });
      return unwrapCapi(res.data, { errorHttpStatus: 403 });
    } catch (err) {
      rethrowCapiError(err, 403);
    }
  },

  async signOn(auth) {
    try {
      const res = await axios.put(
        `${baseUrl()}/capi/session/sign-on`,
        {},
        { headers: capiHeaders(auth) }
      );
      return unwrapCapi(res.data, { errorHttpStatus: 403 });
    } catch (err) {
      rethrowCapiError(err, 403);
    }
  },

  async signOff(auth) {
    try {
      const res = await axios.put(
        `${baseUrl()}/capi/session/sign-off`,
        {},
        { headers: capiHeaders(auth) }
      );
      return unwrapCapi(res.data, { errorHttpStatus: 403 });
    } catch (err) {
      rethrowCapiError(err, 403);
    }
  },

  // Common INIT context (branchDate + branch dropdown + KIBOR rates for Book Loan)
  async getInitContext(ctx) {
    try {
      const branchCode = ctx.session.branchCode;
      const [dateRes, kiborRates] = await Promise.all([
        axios.get(`${baseUrl()}/capi/getSystemDate`, {
          params: { branchCode },
          headers: capiHeaders(ctx.auth),
        }),
        fetchKiborRatesMap(ctx.auth),
      ]);
      const dto = unwrapCapi(dateRes.data);
      const branchName = ctx.session.branchName || branchCode;
      return {
        branchDate: dto?.todayDate || ctx.session.branchDate,
        branches: [{ value: branchCode, option: `${branchCode} - ${branchName}` }],
        ...(kiborRates ? { kiborRates } : {}),
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  // 1. Set Date (CRM_SYS_UC0_SET_DATE)
  async setBranchDate(ctx, nextDate) {
    try {
      const { branchCode, userId } = ctx.session;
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

  // 2. Assign Limit (CRM_LM_UC1_ASSIGN_LIMIT)
  // Supports both 6-digit customerNo (per-customer FE) and 13-digit accountNo
  // depending on backend LimitAssignRequestDTO migration progress.
  async lookupCustomerForLimit(ctx, customerOrAccountNo) {
    try {
      const branchCode = ctx.session.branchCode;
      const digits = cleanDigits(customerOrAccountNo);
      const params =
        digits.length === 13
          ? { branchCode, ...splitAccountNo(digits) }
          : { branchCode, customerNo: digits };
      delete params.accountNo;

      const res = await axios.get(`${baseUrl()}/capi/getLimit`, {
        params,
        headers: capiHeaders(ctx.auth),
      });
      const dto = unwrapCapi(res.data);
      return {
        customerData: {
          branchCode,
          customerNo: digits.length === 13 ? digits.slice(4, 10) : digits,
          totalLimit: Number(dto?.limitAmount ?? 0),
          availedLimit: Number(dto?.utilizedLimit ?? 0),
          limitBalance: Number(dto?.outstandingLimit ?? 0),
        },
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async assignLimit(ctx, customerOrAccountNo, totalLimitRaw) {
    try {
      const branchCode = ctx.session.branchCode;
      const digits = cleanDigits(customerOrAccountNo);
      const limitAmount = Number(String(totalLimitRaw ?? "").replace(/,/g, "").trim());
      if (!Number.isFinite(limitAmount) || limitAmount <= 0) {
        throw new BusinessError("Please enter a valid limit");
      }

      const body =
        digits.length === 13
          ? { branchCode, ...splitAccountNo(digits), limitAmount }
          : { branchCode, customerNo: digits, limitAmount };
      delete body.accountNo;

      const res = await axios.put(`${baseUrl()}/capi/updateLimit`, body, {
        headers: capiHeaders(ctx.auth),
      });
      unwrapCapi(res.data);
      return {
        customerData: {
          branchCode,
          customerNo: digits.length === 13 ? digits.slice(4, 10) : digits,
          totalLimit: limitAmount,
        },
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  // 3. Book Loan (CRM_LN_UC1_BOOK_LOAN)
  async lookupAccountTitle(ctx, accountNo) {
    try {
      const branchCode = ctx.session.branchCode;
      const parts = splitAccountNo(accountNo);
      const res = await axios.get(`${baseUrl()}/capi/getAccountTitle`, {
        params: {
          branchCode,
          accountType: parts.accountType,
          customerNo: parts.customerNo,
          runNumber: parts.runNumber,
          checkDigit: parts.checkDigit,
        },
        headers: capiHeaders(ctx.auth),
      });
      const dto = unwrapCapi(res.data);
      return {
        accountTitle: dto?.accountTitle || "",
        currency: dto?.currency || "PKR",
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async checkAccountLimit(ctx, accountNo) {
    try {
      const branchCode = ctx.session.branchCode;
      const parts = splitAccountNo(accountNo);
      const accountParams = {
        branchCode,
        accountType: parts.accountType,
        customerNo: parts.customerNo,
        runNumber: parts.runNumber,
        checkDigit: parts.checkDigit,
      };

      const [titleRes, limitRes, glPair, dateRes] = await Promise.all([
        axios.get(`${baseUrl()}/capi/getAccountTitle`, {
          params: accountParams,
          headers: capiHeaders(ctx.auth),
        }),
        axios.get(`${baseUrl()}/capi/getLimitsInfo`, {
          params: accountParams,
          headers: capiHeaders(ctx.auth),
        }),
        fetchBranchGlPair(ctx.auth, branchCode),
        axios.get(`${baseUrl()}/capi/getSystemDate`, {
          params: { branchCode },
          headers: capiHeaders(ctx.auth),
        }),
      ]);

      const titleDto = unwrapCapi(titleRes.data);
      const limitDto = unwrapCapi(limitRes.data);
      const dateDto = unwrapCapi(dateRes.data);

      const totalLimit = Number(limitDto?.limitAmount ?? 0);
      const availedLimit = Number(limitDto?.utilizedLimit ?? 0);
      const limitBalance = Number(limitDto?.outstandingLimit ?? totalLimit - availedLimit);
      if (limitBalance <= 0) {
        throw new BusinessError("No limit Available");
      }

      return {
        customerData: {
          accountNo: parts.accountNo,
          accountTitle: titleDto?.accountTitle || "",
          currencyCode: titleDto?.currency || "PKR",
          accountCurrency: formatAccountCurrency(titleDto?.currency || "PKR"),
          assetGl: glPair.assetGl,
          incomeGl: glPair.incomeGl,
          totalLimit,
          availedLimit,
          limitBalance,
          grantDate: dateDto?.todayDate || ctx.session.branchDate,
        },
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async bookLoan(ctx, payload) {
    try {
      const { branchCode, userId } = ctx.session;
      const parts = splitAccountNo(payload.accountNo);
      const dealAmount = Number(String(payload.dealAmount ?? 0).replace(/,/g, ""));

      const res = await axios.post(
        `${baseUrl()}/capi/bookLoan`,
        {
          branchCode,
          userId,
          accountType: parts.accountType,
          customerNo: parts.customerNo,
          runNumber: parts.runNumber,
          checkDigit: parts.checkDigit,
          documentRefNo: joinDocRef(payload.docRef1, payload.docRef2, payload.docRef3),
          remarks: String(payload.remarks ?? "").trim(),
          dealAmount,
          noOfDays: Number(payload.noOfDays),
          baseType: toDbBaseType(payload.baseType),
          spreadRate: Number(payload.spreadRate ?? 0),
        },
        { headers: capiHeaders(ctx.auth) }
      );
      const dto = unwrapCapi(res.data);
      return {
        loanNo: dto?.loanNo,
        loanYear: String(dto?.loanYear ?? ""),
        voucherNo: dto?.voucherNo,
        message: dto?.message || "Loan booked, pending authorization",
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  // 4. Modify Loan (CRM_LN_UC2_MODIFY_LOAN)
  async fetchLoanForModify(ctx, loanNo, loanYear) {
    try {
      const branchCode = ctx.session.branchCode;
      const [res, glPair] = await Promise.all([
        axios.get(`${baseUrl()}/capi/getLoansInfo-LoanModify`, {
          params: {
            loan_no: padLoanNo(loanNo),
            loan_year: normalizeLoanYear(loanYear),
            branch_code: branchCode,
          },
          headers: capiHeaders(ctx.auth),
        }),
        fetchBranchGlPair(ctx.auth, branchCode),
      ]);
      const dto = unwrapCapi(res.data);
      return { loanData: mapLoanDetailDtoToFe(dto, glPair) };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async parkModification(ctx, loanNo, loanYear, changes = {}) {
    try {
      const { branchCode, userId, branchDate } = ctx.session;
      const no = padLoanNo(loanNo);
      const yr = Number(normalizeLoanYear(loanYear));
      const res = await axios.post(
        `${baseUrl()}/capi/postLoansInfo-LoanModify`,
        {
          current_date: branchDate,
          loan_no: no,
          loan_year: yr,
          branch_code: branchCode,
          document_ref_no: joinDocRef(changes.docRef1, changes.docRef2, changes.docRef3),
          remarks: String(changes.remarks ?? "").trim(),
          no_of_days: Number(changes.noOfDays),
          modify_created_by: userId,
        },
        { headers: capiHeaders(ctx.auth) }
      );
      unwrapCapi(res.data);
      return {
        message: `Modification for Loan ${no}/${yr} parked for Authorization.`,
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  // 5. Cancel Loan (CRM_LN_UC3_CANCEL_LOAN)
  async fetchLoanForCancel(ctx, loanNo, loanYear) {
    try {
      const branchCode = ctx.session.branchCode;
      const [res, glPair] = await Promise.all([
        axios.get(`${baseUrl()}/capi/getLoansInfo-LoanCancel`, {
          params: {
            loan_no: padLoanNo(loanNo),
            loan_year: normalizeLoanYear(loanYear),
            branch_code: branchCode,
          },
          headers: capiHeaders(ctx.auth),
        }),
        fetchBranchGlPair(ctx.auth, branchCode),
      ]);
      const dto = unwrapCapi(res.data);
      return { loanData: mapLoanDetailDtoToFe(dto, glPair) };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async parkCancellation(ctx, loanNo, loanYear) {
    try {
      const { branchCode, userId } = ctx.session;
      const no = padLoanNo(loanNo);
      const yr = Number(normalizeLoanYear(loanYear));
      const res = await axios.post(
        `${baseUrl()}/capi/postLoansInfo-LoanCancel`,
        {
          loan_no: no,
          loan_year: yr,
          branch_code: branchCode,
          post_by: userId,
        },
        { headers: capiHeaders(ctx.auth) }
      );
      unwrapCapi(res.data);
      return {
        message: `Cancellation for Loan ${no}/${yr} parked for Authorization.`,
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  // 6. Inquire Loan (CRM_LN_UC4_INQUIRE_LOAN)
  async inquireLoan(ctx, loanNo, loanYear) {
    try {
      const branchCode = ctx.session.branchCode;
      const [res, glPair] = await Promise.all([
        axios.get(`${baseUrl()}/capi/getLoansInfo-LoanInquire`, {
          params: {
            loan_no: padLoanNo(loanNo),
            loan_year: normalizeLoanYear(loanYear),
            branch_code: branchCode,
          },
          headers: capiHeaders(ctx.auth),
        }),
        fetchBranchGlPair(ctx.auth, branchCode),
      ]);
      const dto = unwrapCapi(res.data);
      return { loanData: mapLoanDetailDtoToFe(dto, glPair) };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  // 7-9. Authorization Queues (CRM_AU_UC1_AUTH_BOOK / UC2_AUTH_MODIFY / UC3_AUTH_CANCEL)
  async getPendingLoans(ctx, actionType) {
    try {
      const branchCode = ctx.session.branchCode;
      const res = await axios.get(`${baseUrl()}/capi/auth_getLoanList`, {
        params: {
          branch_code: branchCode,
          loan_option: actionType,
          auth_status: "PENDING",
        },
        headers: capiHeaders(ctx.auth),
      });

      const list = Array.isArray(res.data) ? res.data : res.data ? [res.data] : [];
      const first = list[0];
      if (first && (first.mBoolean === true || first.mboolean === true)) {
        const errMsg = String(first.errorMessage || "");
        // Empty pending queue is normal, not an error
        if (/no loan found/i.test(errMsg)) {
          return { transactions: [], listRowsByKey: {} };
        }
        throw new BusinessError(errMsg || "Unable to load pending loans");
      }

      const transactions = [];
      const listRowsByKey = {};
      for (const row of list) {
        if (!row || !row.loanNo) continue;
        const mapped = mapLoanListRowToFe(row, actionType);
        const key = `${mapped.loanNo}/${mapped.loanYear}`;
        listRowsByKey[key] = mapped._meta;
        const { _meta, ...publicRow } = mapped;
        transactions.push(publicRow);
      }

      return { transactions, listRowsByKey };
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async getAuthLoanDetail(ctx, loanNo, loanYear, actionType, listMeta = {}) {
    try {
      const branchCode = ctx.session.branchCode;
      const no = padLoanNo(loanNo);
      const yr = normalizeLoanYear(loanYear);
      const [infoRes, glPair] = await Promise.all([
        axios.get(`${baseUrl()}/capi/auth_getLoanInfo`, {
          params: {
            loan_no: no,
            loan_year: yr,
            branch_code: branchCode,
          },
          headers: capiHeaders(ctx.auth),
        }),
        fetchBranchGlPair(ctx.auth, branchCode),
      ]);
      const infoDto = unwrapCapi(infoRes.data);
      return mapAuthLoanInfoToFe(
        infoDto,
        { ...listMeta, branchCode },
        glPair,
        actionType
      );
    } catch (err) {
      rethrowCapiError(err);
    }
  },

  async decideAuthorization(ctx, loanNo, loanYear, expectedOption, approved, viewedLoan) {
    try {
      const { branchCode, userId } = ctx.session;
      const no = padLoanNo(loanNo);
      const yr = normalizeLoanYear(loanYear);
      const key = `${no}/${yr}`;

      if (!viewedLoan || `${viewedLoan.loanNo}/${viewedLoan.loanYear}` !== key) {
        throw new BusinessError("Please view the selected loan first");
      }

      const authAt = localDateTimeNowIso();
      const historyPayload = {
        loanNo: no,
        loanYear: yr,
        noOfDays: Number(viewedLoan.noOfDays),
        documentRefNo: viewedLoan.documentRefNo,
        remarks: viewedLoan.remarks,
        authBy: userId,
        authAt,
      };
      const financialPayload = {
        ...historyPayload,
        narration2: viewedLoan.narration2 || key,
        branchCode: viewedLoan.branchCode || branchCode,
        iden: viewedLoan.iden || "A",
        accountType: viewedLoan.accountType,
        customerNo: viewedLoan.customerNo,
        runNumber: viewedLoan.runNumber,
        checkDigit: viewedLoan.checkDigit,
        loanAmount: Number(viewedLoan.loanAmount),
      };

      if (expectedOption === "BOOK" && approved) {
        const res = await axios.put(
          `${baseUrl()}/capi/authorizeBookLoan`,
          {
            loanNo: no,
            loanYear: yr,
            authBy: userId,
            authAt,
            narration2: financialPayload.narration2,
            branchCode: financialPayload.branchCode,
            iden: financialPayload.iden,
            accountType: financialPayload.accountType,
            customerNo: financialPayload.customerNo,
            runNumber: financialPayload.runNumber,
            checkDigit: financialPayload.checkDigit,
            loanAmount: financialPayload.loanAmount,
          },
          { headers: capiHeaders(ctx.auth) }
        );
        const decision = unwrapCapi(res.data);

        // Fetch 2 voucher legs for MegaSet1007
        const voucherRes = await axios.get(`${baseUrl()}/capi/getVoucherEntries`, {
          params: { narration_2: financialPayload.narration2 },
          headers: capiHeaders(ctx.auth),
        });
        const voucherRows = mapVoucherEntriesToFe(voucherRes.data);
        return {
          message: decision?.message || "Loan authorization completed successfully",
          voucherRows,
        };
      }

      let endpoint = "";
      let body = historyPayload;
      if (expectedOption === "BOOK" && !approved) {
        endpoint = "/capi/rejectBookLoan";
        body = financialPayload;
      } else if (expectedOption === "MODIFY" && approved) {
        endpoint = "/capi/authorizeModifyLoan";
        body = historyPayload;
      } else if (expectedOption === "MODIFY" && !approved) {
        endpoint = "/capi/rejectModifyLoan";
        body = historyPayload;
      } else if (expectedOption === "CANCEL" && approved) {
        endpoint = "/capi/authorizeCancelLoan";
        body = financialPayload;
      } else if (expectedOption === "CANCEL" && !approved) {
        endpoint = "/capi/rejectCancelLoan";
        body = financialPayload;
      } else {
        throw new BusinessError(`Unsupported authorization action: ${expectedOption}`);
      }

      const res = await axios.put(`${baseUrl()}${endpoint}`, body, {
        headers: capiHeaders(ctx.auth),
      });
      const decision = unwrapCapi(res.data);
      return {
        message: decision?.message || "Authorization decision recorded successfully",
      };
    } catch (err) {
      rethrowCapiError(err);
    }
  },
};

module.exports = { capiClient, unwrapCapi };
