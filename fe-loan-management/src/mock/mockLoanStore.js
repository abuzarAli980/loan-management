import {
  INITIAL_CUSTOMERS,
  INITIAL_GL_ACCOUNTS,
  INITIAL_LOANS,
  INITIAL_LOAN_HISTORY,
  INITIAL_SYSTEM_DATES,
  INITIAL_TRANSACTIONS,
  MOCK_KIBOR_RATES,
  MOCK_BRANCHES,
} from "./mockLoanData";
import { toPendingLoanTableRow } from "../utilities/loanAuthorization";

const STORE_KEY = "bahl_loan_mock_db_v2_seed";

function deepClone(obj) {
  return JSON.parse(JSON.stringify(obj));
}

function round2(n) {
  return Number(Number(n || 0).toFixed(2));
}

function addDaysIso(isoDate, days) {
  const [y, m, d] = String(isoDate).split("-").map(Number);
  const dt = new Date(y, m - 1, d + Number(days));
  const yy = dt.getFullYear();
  const mm = String(dt.getMonth() + 1).padStart(2, "0");
  const dd = String(dt.getDate()).padStart(2, "0");
  return `${yy}-${mm}-${dd}`;
}

function normalizeAcc(val) {
  return String(val || "").replace(/-/g, "").trim();
}

function formatMoney(val) {
  return Math.abs(Number(val || 0)).toLocaleString("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
}

function loadDb() {
  try {
    const raw = sessionStorage.getItem(STORE_KEY);
    if (raw) {
      return JSON.parse(raw);
    }
  } catch {
    // ignore storage errors
  }
  const initial = {
    systemDates: deepClone(INITIAL_SYSTEM_DATES),
    nextLoanSeq: 6,
    nextVoucherSeq: 1006,
    nextLimitSeq: 4,
    glAccounts: deepClone(INITIAL_GL_ACCOUNTS),
    customers: deepClone(INITIAL_CUSTOMERS),
    loans: deepClone(INITIAL_LOANS),
    loanHistory: deepClone(INITIAL_LOAN_HISTORY),
    transactions: deepClone(INITIAL_TRANSACTIONS),
  };
  saveDb(initial);
  return initial;
}

function saveDb(db) {
  sessionStorage.setItem(STORE_KEY, JSON.stringify(db));
}

function getBranchDate(db, branchCode = "1001") {
  const brn = String(branchCode || "1001").padStart(4, "0");
  return db.systemDates[brn]?.tDate || "2026-12-21";
}

function findAssetGl(db, branchCode) {
  return db.glAccounts.find(
    (g) => g.branchCode === branchCode && g.iden === "A" && g.currency === "PKR"
  );
}

function findCustomerRecord(db, input, branchCode) {
  const cleaned = normalizeAcc(input);
  const branchCustomers = db.customers.filter(
    (customer) => !branchCode || customer.branchCode === branchCode
  );
  const exact = branchCustomers.find(
    (customer) =>
      normalizeAcc(customer.accountNo) === cleaned ||
      customer.customerNo === cleaned
  );
  if (exact) return exact;

  // Support 6-digit per-customer lookup (preferring PKR account when customer has both PKR & USD)
  if (/^\d{6}$/.test(cleaned)) {
    const matches = branchCustomers.filter(
      (customer) => normalizeAcc(customer.accountNo).slice(4, 10) === cleaned
    );
    return matches.find((c) => c.currencyCode === "PKR") || matches[0];
  }
  return undefined;
}

function nextHistorySeq(db, loanNo, loanYear) {
  const rows = db.loanHistory.filter(
    (h) => h.loanNo === loanNo && h.loanYear === loanYear
  );
  return rows.length > 0 ? Math.max(...rows.map((r) => r.seqNo)) + 1 : 1;
}

function appendHistory(db, loan, actor) {
  const now = new Date().toISOString().slice(0, 19);
  db.loanHistory.push({
    loanNo: loan.loanNo,
    loanYear: loan.loanYear,
    seqNo: nextHistorySeq(db, loan.loanNo, loan.loanYear),
    noOfDays: loan.noOfDays,
    docRef1: loan.docRef1,
    docRef2: loan.docRef2,
    docRef3: loan.docRef3,
    remarks: loan.remarks,
    loanOption: loan.loanOption,
    loanStatus: loan.status,
    authStatus: loan.authStatus,
    createdBy: loan.createdBy || actor,
    createdAt: loan.createdAt || now,
    authBy: loan.authBy || null,
    authAt: loan.authAt || null,
  });
}

function toVoucherTableRows(txns) {
  return txns
    .slice()
    .sort((a, b) => a.tranNo - b.tranNo)
    .map((t, idx) => ({
      id: idx + 1,
      transaction_code: t.tranCode,
      voucher_no: `${t.voucherNo} / ${t.voucherYear}`,
      transaction_no: String(t.tranNo),
      account_no: t.tranCode === "36036" ? t.glCode : t.accountNo,
      account_title: t.title,
      currency: t.currency,
      debit_amount: t.amount < 0 ? formatMoney(t.amount) : "",
      credit_amount: t.amount > 0 ? formatMoney(t.amount) : "",
    }));
}

export const mockLoanStore = {
  reset() {
    sessionStorage.removeItem(STORE_KEY);
    return loadDb();
  },

  getBranchDate(branchCode = "1001") {
    return getBranchDate(loadDb(), branchCode);
  },

  getInitContext(branchCode = "1001") {
    const db = loadDb();
    const brn = String(branchCode || "1001").padStart(4, "0");
    const branchList = MOCK_BRANCHES.filter((b) => b.value === brn);
    return {
      branchDate: getBranchDate(db, brn),
      branches: branchList.length > 0 ? branchList : MOCK_BRANCHES,
      kiborRates: MOCK_KIBOR_RATES,
    };
  },

  findCustomer(input, branchCode) {
    return findCustomerRecord(loadDb(), input, branchCode);
  },

  findCustomerByAccountNumberWithoutBranchCode(input, branchCode) {
    return findCustomerRecord(loadDb(), input, branchCode);
  },

  updateCustomerLimit(accountNo, totalLimit, branchCode) {
    const db = loadDb();
    const customer = findCustomerRecord(db, accountNo, branchCode);
    if (!customer) return { mBoolean: true, errorMessage: "Customer not found" };
    if (customer.currencyCode !== "PKR") {
      return {
        mBoolean: true,
        errorMessage: "Only PKR Accounts are Allowed for Limit",
      };
    }
    if (!Number.isFinite(totalLimit) || totalLimit <= 0) {
      return { mBoolean: true, errorMessage: "Please enter a valid limit" };
    }
    if (totalLimit < customer.availedLimit) {
      return {
        mBoolean: true,
        errorMessage: `Limit cannot be less than utilized limit (${formatMoney(
          customer.availedLimit
        )}).`,
      };
    }

    if (!customer.hasLimit) {
      customer.limitNo = String(db.nextLimitSeq++).padStart(4, "0");
      customer.limitYear = Number(getBranchDate(db, branchCode).slice(0, 4));
      customer.hasLimit = true;
    }
    customer.totalLimit = round2(totalLimit);
    saveDb(db);
    return { customerData: customer };
  },

  findLoan(loanNo, loanYear, branchCode) {
    const db = loadDb();
    const no = String(loanNo || "").trim().padStart(4, "0");
    const yr = String(loanYear || "").trim();
    const loan = db.loans.find(
      (l) =>
        l.loanNo === no &&
        l.loanYear === yr &&
        (!branchCode || l.branchCode === branchCode)
    );
    if (!loan) return undefined;
    const customer = findCustomerRecord(db, loan.accountNo, loan.branchCode);
    if (customer) {
      return {
        ...loan,
        totalLimit: customer.totalLimit,
        limitBalance: round2(customer.totalLimit - customer.availedLimit),
      };
    }
    return loan;
  },

  hasPendingAuthorizations(branchCode) {
    const db = loadDb();
    return db.loans.some(
      (l) =>
        l.authStatus === "PENDING" &&
        (!branchCode || l.branchCode === branchCode)
    );
  },

  setBranchDate(nextIsoDate, branchCode, userId) {
    const db = loadDb();
    const brn = String(branchCode || "1001").padStart(4, "0");
    const currentDate = getBranchDate(db, brn);

    if (this.hasPendingAuthorizations(brn)) {
      return { mBoolean: true, errorMessage: "Authorize Pending transaction" };
    }
    if (!nextIsoDate || nextIsoDate <= currentDate) {
      return {
        mBoolean: true,
        errorMessage: "Next date must always be greater than current date.",
      };
    }

    db.systemDates[brn] = {
      yDate: currentDate,
      tDate: nextIsoDate,
      nDate: addDaysIso(nextIsoDate, 1),
      updatedBy: userId || "checker01",
    };
    saveDb(db);
    return { branchDate: nextIsoDate };
  },

  bookLoan(payload, { branchCode = "1001", userId = "maker01" } = {}) {
    const db = loadDb();
    const customer = findCustomerRecord(db, payload.accountNo, branchCode);
    if (!customer) {
      return { mBoolean: true, errorMessage: "Account not found in your branch" };
    }
    if (!customer.hasLimit || customer.totalLimit - customer.availedLimit <= 0) {
      return { mBoolean: true, errorMessage: "No limit Available" };
    }

    const dealAmt = round2(Number(String(payload.dealAmount || 0).replace(/,/g, "")));
    const remaining = round2(customer.totalLimit - customer.availedLimit);
    if (dealAmt <= 0 || dealAmt > remaining) {
      return { mBoolean: true, errorMessage: "Deal Amount cannot exceed Limit Balance." };
    }

    const branchDate = getBranchDate(db, branchCode);
    const loanNo = String(db.nextLoanSeq++).padStart(4, "0");
    const loanYear = branchDate.substring(0, 4);
    const voucherNo = String(db.nextVoucherSeq++).padStart(4, "0");
    const voucherYear = Number(loanYear);
    const now = new Date().toISOString().slice(0, 19);

    // Reserve credit limit & park amounts in shadow balances (seed_db.txt flow)
    customer.availedLimit = round2(customer.availedLimit + dealAmt);
    customer.shadowCredit = round2(customer.shadowCredit + dealAmt);
    const assetGl = findAssetGl(db, branchCode);
    if (assetGl) {
      assetGl.shadowDebit = round2(assetGl.shadowDebit + dealAmt);
    }

    const docRefFull = `${payload.docRef1 || ""}${payload.docRef2 || ""}${payload.docRef3 || ""}`;
    const newLoan = {
      loanNo,
      loanYear,
      branchCode,
      status: "NEW",
      authStatus: "PENDING",
      loanOption: "BOOK",
      pendingAction: "BOOK",
      accountNo: customer.accountNo,
      accountTitle: customer.accountTitle,
      accountCurrency: customer.accountCurrency,
      currency: customer.currencyCode,
      assetGl: customer.assetGl,
      incomeGl: customer.incomeGl,
      limitNo: customer.limitNo,
      limitYear: customer.limitYear,
      totalLimit: customer.totalLimit,
      limitBalance: round2(customer.totalLimit - customer.availedLimit),
      grantDate: branchDate,
      dealAmount: dealAmt,
      docRef1: payload.docRef1,
      docRef2: payload.docRef2,
      docRef3: payload.docRef3,
      remarks: payload.remarks,
      accrual: 0.0,
      noOfDays: Number(payload.noOfDays),
      maturityDate: payload.maturityDate,
      baseType: payload.baseType,
      baseRate: Number(payload.baseRate || 0),
      spreadRate: Number(payload.spreadRate || 0),
      applicableRate: Number(payload.applicableRate || 0),
      profitAmount: round2(payload.profitAmount),
      receivableAmount: round2(payload.receivableAmount),
      createdBy: userId,
      createdAt: now,
      authBy: null,
      authAt: null,
      voucherNo,
      voucherYear,
    };

    db.loans.push(newLoan);
    appendHistory(db, newLoan, userId);

    // Insert 2 PENDING transaction rows (36036 debit GL, 86036 credit customer)
    db.transactions.push(
      {
        voucherYear,
        voucherNo,
        tranNo: 1,
        tranCode: "36036",
        branchCode,
        accountNo: null,
        glCode: assetGl?.glCode || customer.assetGl,
        title: assetGl?.glTitle || "Financing",
        amount: -dealAmt,
        currency: customer.currencyCode,
        narration1: docRefFull,
        narration2: `${loanNo}/${loanYear}`,
        narration3: "Loan disbursement debit",
        status: "PENDING",
        postDate: branchDate,
        postBy: userId,
        authBy: null,
        authDate: null,
      },
      {
        voucherYear,
        voucherNo,
        tranNo: 2,
        tranCode: "86036",
        branchCode,
        accountNo: customer.accountNo,
        glCode: null,
        title: customer.accountTitle,
        amount: dealAmt,
        currency: customer.currencyCode,
        narration1: docRefFull,
        narration2: `${loanNo}/${loanYear}`,
        narration3: "Loan disbursement credit",
        status: "PENDING",
        postDate: branchDate,
        postBy: userId,
        authBy: null,
        authDate: null,
      }
    );

    saveDb(db);
    return { loanNo, loanYear, loanData: newLoan };
  },

  parkModification(loanNo, loanYear, changes, { branchCode, userId = "maker01" } = {}) {
    const db = loadDb();
    const loan = db.loans.find(
      (l) =>
        l.loanNo === loanNo &&
        l.loanYear === loanYear &&
        (!branchCode || l.branchCode === branchCode)
    );
    if (!loan) return { mBoolean: true, errorMessage: "Loan record not found" };
    if (loan.authStatus === "PENDING") {
      return {
        mBoolean: true,
        errorMessage: `Authorization is Pending against Loan No. ${loan.loanNo}/${loan.loanYear}`,
      };
    }
    if (loan.status !== "ACTIVE") {
      return { mBoolean: true, errorMessage: `Loan is ${loan.status}` };
    }

    const now = new Date().toISOString().slice(0, 19);
    Object.assign(loan, {
      docRef1: changes.docRef1,
      docRef2: changes.docRef2,
      docRef3: changes.docRef3,
      remarks: changes.remarks,
      noOfDays: Number(changes.noOfDays),
      maturityDate: changes.maturityDate,
      profitAmount: round2(changes.profitAmount),
      receivableAmount: round2(changes.receivableAmount),
      loanOption: "MODIFY",
      pendingAction: "MODIFY",
      authStatus: "PENDING",
      createdBy: userId,
      createdAt: now,
      authBy: null,
      authAt: null,
    });
    appendHistory(db, loan, userId);
    saveDb(db);
    return {
      loanData: loan,
      message: `Modification for Loan ${loanNo}/${loanYear} parked for Authorization.`,
    };
  },

  parkCancellation(loanNo, loanYear, { branchCode, userId = "maker01" } = {}) {
    const db = loadDb();
    const loan = db.loans.find(
      (l) =>
        l.loanNo === loanNo &&
        l.loanYear === loanYear &&
        (!branchCode || l.branchCode === branchCode)
    );
    if (!loan) return { mBoolean: true, errorMessage: "Loan record not found" };
    if (loan.status === "CANCELLED") {
      return { mBoolean: true, errorMessage: "Deal is already cancelled" };
    }
    const today = getBranchDate(db, loan.branchCode);
    if (loan.grantDate !== today) {
      return {
        mBoolean: true,
        errorMessage: "Deal not booked today\nDeal cannot be cancelled",
      };
    }
    if (loan.status !== "NEW" || loan.authStatus !== "PENDING" || loan.loanOption !== "BOOK") {
      return { mBoolean: true, errorMessage: "Only unauthorized transaction can be cancel" };
    }

    const now = new Date().toISOString().slice(0, 19);
    loan.loanOption = "CANCEL";
    loan.pendingAction = "CANCEL";
    loan.authStatus = "PENDING";
    loan.createdBy = userId;
    loan.createdAt = now;
    loan.authBy = null;
    loan.authAt = null;
    // Shadows and PENDING transaction rows remain held until checker authorizes cancel
    appendHistory(db, loan, userId);
    saveDb(db);
    return {
      loanData: loan,
      message: `Cancellation for Loan ${loanNo}/${loanYear} parked for Authorization.`,
    };
  },

  getPendingByAction(actionType, branchCode) {
    const db = loadDb();
    return db.loans
      .filter(
        (l) =>
          l.authStatus === "PENDING" &&
          l.loanOption === actionType &&
          (!branchCode || l.branchCode === branchCode)
      )
      .map((l) => {
        const customer = findCustomerRecord(db, l.accountNo, l.branchCode);
        const enriched = customer
          ? {
              ...l,
              totalLimit: customer.totalLimit,
              limitBalance: round2(customer.totalLimit - customer.availedLimit),
            }
          : l;
        return toPendingLoanTableRow({
          id: `${l.loanYear}-${l.loanNo}`,
          loanNo: l.loanNo,
          loanYear: l.loanYear,
          accountTitle: l.accountTitle,
          accountNo: l.accountNo,
          currency: l.currency || "PKR",
          pendingAction: l.loanOption,
          dealAmount: l.dealAmount,
          loanData: enriched,
        });
      });
  },

  decideAuthorization(loanNo, loanYear, approved, { branchCode, userId } = {}) {
    const db = loadDb();
    const loan = db.loans.find((l) => l.loanNo === loanNo && l.loanYear === loanYear);
    if (!loan) return { mBoolean: true, errorMessage: "Record not found" };

    if (branchCode && loan.branchCode !== branchCode) {
      return {
        mBoolean: true,
        errorMessage: "Cannot authorize a loan from another branch.",
      };
    }
    if (userId && loan.createdBy && loan.createdBy.toLowerCase() === userId.toLowerCase()) {
      return {
        mBoolean: true,
        errorMessage: "Maker cannot authorize or reject their own request.",
      };
    }
    if (loan.authStatus !== "PENDING") {
      return { mBoolean: true, errorMessage: "Record is no longer pending authorization." };
    }

    const branchDate = getBranchDate(db, loan.branchCode);
    const now = new Date().toISOString().slice(0, 19);
    const customer = findCustomerRecord(db, loan.accountNo, loan.branchCode);
    const assetGl = findAssetGl(db, loan.branchCode);
    const loanTxns = db.transactions.filter(
      (t) =>
        t.voucherNo === loan.voucherNo &&
        Number(t.voucherYear) === Number(loan.voucherYear)
    );

    let voucherRows;

    if (loan.loanOption === "BOOK") {
      if (approved) {
        // Move shadows to balances and mark transactions AUTHORIZED
        if (assetGl) {
          assetGl.shadowDebit = round2(Math.max(0, assetGl.shadowDebit - loan.dealAmount));
          assetGl.balance = round2(assetGl.balance - loan.dealAmount);
        }
        if (customer) {
          customer.shadowCredit = round2(Math.max(0, customer.shadowCredit - loan.dealAmount));
          customer.ledgerBalance = round2(customer.ledgerBalance + loan.dealAmount);
        }
        loanTxns.forEach((t) => {
          t.status = "AUTHORIZED";
          t.authBy = userId || "checker01";
          t.authDate = branchDate;
        });
        loan.status = "ACTIVE";
        loan.authStatus = "AUTHORIZED";
        loan.pendingAction = null;
        loan.authBy = userId || "checker01";
        loan.authAt = now;
        voucherRows = toVoucherTableRows(loanTxns);
      } else {
        // Reject Book: CANCELLED / REJECTED, release shadows & utilized limit
        if (assetGl) {
          assetGl.shadowDebit = round2(Math.max(0, assetGl.shadowDebit - loan.dealAmount));
        }
        if (customer) {
          customer.shadowCredit = round2(Math.max(0, customer.shadowCredit - loan.dealAmount));
          customer.availedLimit = round2(Math.max(0, customer.availedLimit - loan.dealAmount));
        }
        loanTxns.forEach((t) => {
          t.status = "REJECTED";
          t.authBy = userId || "checker01";
          t.authDate = branchDate;
        });
        loan.status = "CANCELLED";
        loan.authStatus = "REJECTED";
        loan.pendingAction = null;
        loan.authBy = userId || "checker01";
        loan.authAt = now;
      }
      appendHistory(db, loan, userId || "checker01");
    } else if (loan.loanOption === "MODIFY") {
      if (approved) {
        loan.authStatus = "AUTHORIZED";
        loan.pendingAction = null;
        loan.authBy = userId || "checker01";
        loan.authAt = now;
        appendHistory(db, loan, userId || "checker01");
      } else {
        // Reject Modify: revert from last AUTHORIZED cm_loan_history snapshot
        const lastAuth = db.loanHistory
          .filter(
            (h) =>
              h.loanNo === loan.loanNo &&
              h.loanYear === loan.loanYear &&
              h.authStatus === "AUTHORIZED"
          )
          .sort((a, b) => b.seqNo - a.seqNo)[0];

        if (lastAuth) {
          const days = Number(lastAuth.noOfDays);
          const profit = round2(
            ((loan.dealAmount * (loan.applicableRate / 100)) / 365) * days
          );
          loan.noOfDays = days;
          loan.docRef1 = lastAuth.docRef1;
          loan.docRef2 = lastAuth.docRef2;
          loan.docRef3 = lastAuth.docRef3;
          loan.remarks = lastAuth.remarks;
          loan.maturityDate = addDaysIso(loan.grantDate, days);
          loan.profitAmount = profit;
          loan.receivableAmount = round2(loan.dealAmount + profit);
        }

        // Log rejection snapshot, then restore loan to ACTIVE / AUTHORIZED
        db.loanHistory.push({
          loanNo: loan.loanNo,
          loanYear: loan.loanYear,
          seqNo: nextHistorySeq(db, loan.loanNo, loan.loanYear),
          noOfDays: loan.noOfDays,
          docRef1: loan.docRef1,
          docRef2: loan.docRef2,
          docRef3: loan.docRef3,
          remarks: loan.remarks,
          loanOption: "MODIFY",
          loanStatus: "ACTIVE",
          authStatus: "REJECTED",
          createdBy: loan.createdBy,
          createdAt: loan.createdAt,
          authBy: userId || "checker01",
          authAt: now,
        });

        loan.loanOption = "BOOK";
        loan.status = "ACTIVE";
        loan.authStatus = "AUTHORIZED";
        loan.pendingAction = null;
        loan.authBy = userId || "checker01";
        loan.authAt = now;
      }
    } else if (loan.loanOption === "CANCEL") {
      if (approved) {
        if (assetGl) {
          assetGl.shadowDebit = round2(Math.max(0, assetGl.shadowDebit - loan.dealAmount));
        }
        if (customer) {
          customer.shadowCredit = round2(Math.max(0, customer.shadowCredit - loan.dealAmount));
          customer.availedLimit = round2(Math.max(0, customer.availedLimit - loan.dealAmount));
        }
        loanTxns.forEach((t) => {
          t.status = "CANCELLED";
          t.authBy = userId || "checker01";
          t.authDate = branchDate;
        });
        loan.status = "CANCELLED";
        loan.authStatus = "AUTHORIZED";
        loan.pendingAction = null;
        loan.authBy = userId || "checker01";
        loan.authAt = now;
        appendHistory(db, loan, userId || "checker01");
      } else {
        // Reject Cancel: log rejection, then restore to BOOK / NEW / PENDING (shadows stay held)
        db.loanHistory.push({
          loanNo: loan.loanNo,
          loanYear: loan.loanYear,
          seqNo: nextHistorySeq(db, loan.loanNo, loan.loanYear),
          noOfDays: loan.noOfDays,
          docRef1: loan.docRef1,
          docRef2: loan.docRef2,
          docRef3: loan.docRef3,
          remarks: loan.remarks,
          loanOption: "CANCEL",
          loanStatus: "NEW",
          authStatus: "REJECTED",
          createdBy: loan.createdBy,
          createdAt: loan.createdAt,
          authBy: userId || "checker01",
          authAt: now,
        });

        loan.loanOption = "BOOK";
        loan.status = "NEW";
        loan.authStatus = "PENDING";
        loan.pendingAction = "BOOK";
        loan.authBy = null;
        loan.authAt = null;
      }
    }

    saveDb(db);
    return { loanData: loan, ...(voucherRows ? { voucherRows } : {}) };
  },
};
