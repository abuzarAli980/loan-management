"use strict";

// Pure mapping helpers translating between Vue MegaSet payloads and Quarkus CAPI DTOs.
// Keeps schema/field-naming quirks isolated here so XState machines remain clean.

const { BusinessError } = require("./stubStore");

const DISPLAY_TO_DB_BASE_TYPE = {
  "FIXED RATE": "FIXED_RATE",
  FIXED_RATE: "FIXED_RATE",
  "1 Month KIBOR": "1M_KIBOR",
  "1M_KIBOR": "1M_KIBOR",
  "3 Month KIBOR": "3M_KIBOR",
  "3M_KIBOR": "3M_KIBOR",
  "6 Month KIBOR": "6M_KIBOR",
  "6M_KIBOR": "6M_KIBOR",
};

const DB_TO_DISPLAY_BASE_TYPE = {
  FIXED_RATE: "FIXED RATE",
  "1M_KIBOR": "1 Month KIBOR",
  "3M_KIBOR": "3 Month KIBOR",
  "6M_KIBOR": "6 Month KIBOR",
};

function cleanDigits(value) {
  return String(value ?? "").replace(/\D/g, "").trim();
}

function padLoanNo(loanNo) {
  const digits = cleanDigits(loanNo);
  if (!digits || digits.length > 4) {
    throw new BusinessError("Loan number must be 1 to 4 digits.");
  }
  return digits.padStart(4, "0");
}

function normalizeLoanYear(loanYear) {
  const digits = cleanDigits(loanYear);
  if (!/^\d{4}$/.test(digits)) {
    throw new BusinessError("Loan year must be 4 digits.");
  }
  return digits;
}

// Splits a 13-digit account number (without branch code) into DB2 4-part account columns:
//   accountType(4) + customerNo(6) + runNumber(2) + checkDigit(1)
function splitAccountNo(accountNo) {
  const digits = cleanDigits(accountNo);
  if (digits.length !== 13) {
    throw new BusinessError("Account number must be exactly 13 digits (without branch code).");
  }
  return {
    accountNo: digits,
    accountType: digits.slice(0, 4),
    customerNo: digits.slice(4, 10),
    runNumber: digits.slice(10, 12),
    checkDigit: digits.slice(12, 13),
  };
}

function splitDocRef(docRef) {
  const raw = String(docRef ?? "").trim();
  return {
    docRef1: raw.slice(0, 4),
    docRef2: raw.slice(4, 8),
    docRef3: raw.slice(8, 12),
  };
}

function joinDocRef(docRef1, docRef2, docRef3) {
  return `${String(docRef1 ?? "").trim()}${String(docRef2 ?? "").trim()}${String(docRef3 ?? "").trim()}`;
}

function toDbBaseType(baseType) {
  const key = String(baseType ?? "").trim();
  return DISPLAY_TO_DB_BASE_TYPE[key] || key;
}

function toDisplayBaseType(baseType) {
  const key = String(baseType ?? "").trim();
  return DB_TO_DISPLAY_BASE_TYPE[key] || key;
}

function formatAccountCurrency(currency) {
  const code = String(currency ?? "").trim().toUpperCase();
  if (code === "PKR") return "PAKISTANI RUPEES-586";
  if (code === "USD") return "US DOLLAR-840";
  return currency || "PAKISTANI RUPEES-586";
}

function formatGlCode(gl) {
  if (!gl) return "";
  return `${gl.iden || ""}${gl.mainHead || ""}${gl.subHead1 || ""}${gl.subHead2 || ""}${gl.runNumber || ""}${gl.checkDigit || ""}`;
}

function extractBranchGlPair(glRows) {
  const list = Array.isArray(glRows) ? glRows : [];
  const asset = list.find((g) => String(g.iden || "").toUpperCase() === "A");
  const income = list.find((g) => String(g.iden || "").toUpperCase() === "I");
  return {
    assetGl: formatGlCode(asset),
    incomeGl: formatGlCode(income),
    assetIden: asset?.iden || "A",
  };
}

function mapBaseRatesToKiborMap(rows) {
  const map = { "FIXED RATE": "" };
  for (const row of Array.isArray(rows) ? rows : []) {
    if (!row || row.mBoolean === true || row.mboolean === true) continue;
    const displayKey = toDisplayBaseType(row.baseType);
    if (displayKey && displayKey !== "FIXED RATE" && row.rateValue != null) {
      map[displayKey] = Number(row.rateValue).toFixed(2);
    }
  }
  return map;
}

function normalizeIsoDate(val) {
  if (!val) return "";
  const str = String(val);
  const match = /^(\d{4}-\d{2}-\d{2})/.exec(str);
  return match ? match[1] : str;
}

function mapLoanDetailDtoToFe(dto, glPair = {}) {
  const { docRef1, docRef2, docRef3 } = splitDocRef(dto?.docRef ?? dto?.documentRefNo);
  const currencyCode = String(dto?.accountCurrency || dto?.currency || "PKR").toUpperCase();
  return {
    loanNo: String(dto?.loanNo ?? ""),
    loanYear: String(dto?.loanYear ?? ""),
    status: String(dto?.status ?? dto?.loanStatus ?? ""),
    authStatus: dto?.authStatus ? String(dto.authStatus) : "AUTHORIZED",
    loanOption: String(dto?.loanOption ?? ""),
    accountNo: String(dto?.accountNo ?? ""),
    accountTitle: String(dto?.accountTitle ?? ""),
    currency: currencyCode,
    accountCurrency: formatAccountCurrency(currencyCode),
    assetGl: glPair.assetGl || "",
    incomeGl: glPair.incomeGl || "",
    totalLimit: Number(dto?.totalLimit ?? dto?.limitAmount ?? 0),
    limitBalance: Number(dto?.limitBalance ?? dto?.outstandingAmount ?? 0),
    grantDate: normalizeIsoDate(dto?.grantDate),
    dealAmount: Number(dto?.dealAmount ?? 0),
    docRef1,
    docRef2,
    docRef3,
    remarks: String(dto?.remarks ?? ""),
    accrual: Number(dto?.accrual ?? dto?.accrualMarkup ?? 0),
    noOfDays: Number(dto?.noOfDays ?? 0),
    maturityDate: normalizeIsoDate(dto?.maturityDate),
    baseType: toDisplayBaseType(dto?.baseType),
    baseRate: Number(dto?.baseRate ?? dto?.rateValue ?? 0),
    spreadRate: Number(dto?.spreadRate ?? 0),
    applicableRate: Number(dto?.applicableRate ?? 0),
    profitAmount: Number(dto?.profitAmount ?? 0),
    receivableAmount: Number(dto?.receivableAmount ?? 0),
  };
}

function formatMoney(val) {
  return Math.abs(Number(val || 0)).toLocaleString("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
}

function localDateTimeNowIso() {
  const now = new Date();
  const pad = (n) => String(n).padStart(2, "0");
  return (
    `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}` +
    `T${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
  );
}

function mapLoanListRowToFe(row, expectedOption) {
  const loanNo = String(row?.loanNo ?? "").padStart(4, "0");
  const loanYear = String(row?.loanYear ?? "");
  const accountNo =
    `${row?.accountType || ""}${row?.customerNo || ""}${row?.runNumber || ""}${row?.checkDigit || ""}`;
  const optionLower = String(expectedOption || "").toLowerCase();
  const statusLabel = optionLower
    ? `Pending ${optionLower.charAt(0).toUpperCase()}${optionLower.slice(1)}`
    : "";

  return {
    id: `${loanYear}-${loanNo}`,
    loanNo,
    loanYear,
    loanNoYear: `${loanNo} / ${loanYear}`,
    ac_title: String(row?.accountTitle ?? ""),
    ac_no: accountNo,
    currency: String(row?.currency ?? "PKR").toUpperCase(),
    amount: formatMoney(row?.dealAmount),
    status: statusLabel,
    pendingAction: expectedOption,
    dealAmount: Number(row?.dealAmount ?? 0),
    _meta: {
      branchCode: String(row?.branchCode ?? ""),
      accountType: String(row?.accountType ?? ""),
      customerNo: String(row?.customerNo ?? ""),
      runNumber: String(row?.runNumber ?? ""),
      checkDigit: String(row?.checkDigit ?? ""),
      accountNo,
      accountTitle: String(row?.accountTitle ?? ""),
      currency: String(row?.currency ?? "PKR").toUpperCase(),
      dealAmount: Number(row?.dealAmount ?? 0),
      authStatus: String(row?.authStatus ?? "PENDING"),
    },
  };
}

function mapAuthLoanInfoToFe(infoDto, listMeta = {}, glPair = {}, expectedOption = "BOOK") {
  const loanNo = String(infoDto?.loanNo ?? "").padStart(4, "0");
  const loanYear = String(infoDto?.loanYear ?? "");
  const documentRefNo = String(infoDto?.documentRefNo ?? infoDto?.docRef ?? "").trim();
  const { docRef1, docRef2, docRef3 } = splitDocRef(documentRefNo);
  const currencyCode = String(listMeta.currency || "PKR").toUpperCase();
  const dealAmount = Number(infoDto?.dealAmount ?? listMeta.dealAmount ?? 0);
  const loanStatus = expectedOption === "MODIFY" ? "ACTIVE" : "NEW";

  const loanData = {
    loanNo,
    loanYear,
    status: loanStatus,
    authStatus: listMeta.authStatus || "PENDING",
    loanOption: expectedOption,
    accountNo: listMeta.accountNo || "",
    accountTitle: listMeta.accountTitle || "",
    currency: currencyCode,
    accountCurrency: formatAccountCurrency(currencyCode),
    assetGl: glPair.assetGl || "",
    incomeGl: glPair.incomeGl || "",
    totalLimit: Number(infoDto?.limitAmount ?? 0),
    limitBalance: Number(infoDto?.outstandingAmount ?? 0),
    grantDate: normalizeIsoDate(infoDto?.grantDate),
    dealAmount,
    docRef1,
    docRef2,
    docRef3,
    remarks: String(infoDto?.remarks ?? ""),
    accrual: Number(infoDto?.accrualMarkup ?? 0),
    noOfDays: Number(infoDto?.noOfDays ?? 0),
    maturityDate: normalizeIsoDate(infoDto?.maturityDate),
    baseType: toDisplayBaseType(infoDto?.baseType),
    baseRate: Number(infoDto?.rateValue ?? 0),
    spreadRate: Number(infoDto?.spreadRate ?? 0),
    applicableRate: Number(infoDto?.applicableRate ?? 0),
    profitAmount: Number(infoDto?.profitAmount ?? 0),
    receivableAmount: Number(infoDto?.receivableAmount ?? 0),
  };

  const viewedLoan = {
    loanNo,
    loanYear,
    narration2: `${loanNo}/${loanYear}`,
    branchCode: listMeta.branchCode || "",
    iden: glPair.assetIden || "A",
    accountType: listMeta.accountType || "",
    customerNo: listMeta.customerNo || "",
    runNumber: listMeta.runNumber || "",
    checkDigit: listMeta.checkDigit || "",
    loanAmount: dealAmount,
    noOfDays: Number(infoDto?.noOfDays ?? 0),
    documentRefNo,
    remarks: String(infoDto?.remarks ?? "").trim(),
  };

  return { loanData, viewedLoan };
}

function mapVoucherEntriesToFe(entries) {
  return (Array.isArray(entries) ? entries : [])
    .slice()
    .sort((a, b) => Number(a?.tran_no ?? 0) - Number(b?.tran_no ?? 0))
    .map((entry, idx) => {
      const isGlLeg = Boolean(entry?.gl_iden);
      const accountNo = isGlLeg
        ? `${entry.gl_iden || ""}${entry.gl_main_head || ""}${entry.gl_sub_head_1 || ""}${entry.gl_sub_head_2 || ""}${entry.gl_run_number || ""}${entry.gl_check_digit || ""}`
        : `${entry.account_type || ""}${entry.customer_no || ""}${entry.run_number || ""}${entry.check_digit || ""}`;
      const amount = Number(entry?.deal_amount ?? 0);
      return {
        id: idx + 1,
        transaction_code: String(entry?.tran_code ?? ""),
        voucher_no: `${entry?.voucher_no ?? ""} / ${entry?.voucher_year ?? ""}`,
        transaction_no: String(entry?.tran_no ?? idx + 1),
        account_no: accountNo,
        account_title: String(isGlLeg ? entry?.gl_title ?? "" : entry?.account_title ?? ""),
        currency: String(entry?.currency ?? "PKR"),
        debit_amount: amount < 0 ? formatMoney(amount) : "",
        credit_amount: amount > 0 ? formatMoney(amount) : "",
      };
    });
}

module.exports = {
  cleanDigits,
  padLoanNo,
  normalizeLoanYear,
  splitAccountNo,
  splitDocRef,
  joinDocRef,
  toDbBaseType,
  toDisplayBaseType,
  formatAccountCurrency,
  formatGlCode,
  extractBranchGlPair,
  mapBaseRatesToKiborMap,
  normalizeIsoDate,
  mapLoanDetailDtoToFe,
  formatMoney,
  localDateTimeNowIso,
  mapLoanListRowToFe,
  mapAuthLoanInfoToFe,
  mapVoucherEntriesToFe,
};
