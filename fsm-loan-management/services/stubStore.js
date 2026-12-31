"use strict";

// In-memory stub backend (BACKEND_MODE=stub) implementing every method needed by
// all 9 XState machines, strictly following db.txt + seed_db.txt rules.
// Every method is async and throws `BusinessError` on validation/business failure
// so XState `invoke` transitions cleanly to `onError`.

const seed = require("./seedData");

class BusinessError extends Error {
  constructor(message, httpStatus = 200) {
    super(message);
    this.name = "BusinessError";
    this.httpStatus = httpStatus;
  }
}

function deepClone(obj) {
  return JSON.parse(JSON.stringify(obj));
}

function round2(n) {
  return Number(Number(n || 0).toFixed(2));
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

function addDaysIso(isoDate, days) {
  const [y, m, d] = String(isoDate).split("-").map(Number);
  const dt = new Date(y, m - 1, d + Number(days));
  const yy = dt.getFullYear();
  const mm = String(dt.getMonth() + 1).padStart(2, "0");
  const dd = String(dt.getDate()).padStart(2, "0");
  return `${yy}-${mm}-${dd}`;
}

// Live in-memory DB state (reset on server restart)
const db = {
  systemDates: deepClone(seed.INITIAL_SYSTEM_DATES),
  nextLoanSeq: 6,
  nextVoucherSeq: 1006,
  nextLimitSeq: 4,
  glAccounts: deepClone(seed.INITIAL_GL_ACCOUNTS),
  customers: deepClone(seed.INITIAL_CUSTOMERS),
  loans: deepClone(seed.INITIAL_LOANS),
  loanHistory: deepClone(seed.INITIAL_LOAN_HISTORY),
  transactions: deepClone(seed.INITIAL_TRANSACTIONS),
};

function getBranchDate(branchCode) {
  return db.systemDates[branchCode]?.tDate || "2026-12-21";
}

function findAssetGl(branchCode) {
  return db.glAccounts.find(
    (g) => g.branchCode === branchCode && g.iden === "A" && g.currency === "PKR"
  );
}

function findCustomer(accountOrCustomerNo, branchCode) {
  const cleaned = normalizeAcc(accountOrCustomerNo);
  const branchCustomers = db.customers.filter((c) => c.branchCode === branchCode);
  const exact = branchCustomers.find(
    (c) => normalizeAcc(c.accountNo) === cleaned || c.customerNo === cleaned
  );
  if (exact) return exact;

  // Support 6-digit per-customer lookup (preferring PKR account if customer has both PKR & USD)
  if (/^\d{6}$/.test(cleaned)) {
    const matches = branchCustomers.filter(
      (c) => normalizeAcc(c.accountNo).slice(4, 10) === cleaned
    );
    return matches.find((c) => c.currencyCode === "PKR") || matches[0];
  }
  return undefined;
}

function findLoanInBranch(loanNo, loanYear, branchCode) {
  const no = String(loanNo || "").trim().padStart(4, "0");
  const yr = String(loanYear || "").trim();
  return db.loans.find(
    (l) => l.loanNo === no && l.loanYear === yr && l.branchCode === branchCode
  );
}

function enrichLoanWithLimit(loan) {
  const customer = findCustomer(loan.accountNo, loan.branchCode);
  if (!customer) return { ...loan };
  return {
    ...loan,
    totalLimit: customer.totalLimit,
    limitBalance: round2(customer.totalLimit - customer.availedLimit),
  };
}

function nextHistorySeq(loanNo, loanYear) {
  const rows = db.loanHistory.filter(
    (h) => h.loanNo === loanNo && h.loanYear === loanYear
  );
  return rows.length > 0 ? Math.max(...rows.map((r) => r.seqNo)) + 1 : 1;
}

function appendHistory(loan, actor) {
  const now = new Date().toISOString().slice(0, 19);
  db.loanHistory.push({
    loanNo: loan.loanNo,
    loanYear: loan.loanYear,
    seqNo: nextHistorySeq(loan.loanNo, loan.loanYear),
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

function toPendingRow(loan) {
  const enriched = enrichLoanWithLimit(loan);
  const action = String(loan.loanOption || "").toLowerCase();
  return {
    id: `${loan.loanYear}-${loan.loanNo}`,
    loanNo: loan.loanNo,
    loanYear: loan.loanYear,
    loanNoYear: `${loan.loanNo} / ${loan.loanYear}`,
    ac_title: loan.accountTitle,
    ac_no: loan.accountNo,
    currency: loan.currency || "PKR",
    amount: formatMoney(loan.dealAmount),
    status: action ? `Pending ${action.charAt(0).toUpperCase()}${action.slice(1)}` : "",
    pendingAction: loan.loanOption,
    dealAmount: loan.dealAmount,
    loanData: enriched,
  };
}

function toVoucherRows(txns) {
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

const stubStore = {
  // 1. User session profile & user_rights (GET /api/user-activities + requireRight)
  async getUserProfile(auth) {
    const username = String(auth?.username || "").toLowerCase();
    const user = seed.USERS.find((u) => u.userId.toLowerCase() === username);
    if (!user) {
      throw new BusinessError("User profile not found", 403);
    }
    if (user.status !== "ACTIVE") {
      throw new BusinessError("User account is inactive", 403);
    }
    return {
      branchCode: user.branchCode,
      branchName: user.branchName,
      userId: user.userId,
      branchDate: getBranchDate(user.branchCode),
      lastSignOnDate: user.lastSignOnDate,
      allActivities: [...user.allActivities],
    };
  },

  async signOn(auth) {
    const username = String(auth?.username || "").toLowerCase();
    const user = seed.USERS.find((u) => u.userId.toLowerCase() === username);
    if (!user) throw new BusinessError("User profile not found", 403);
    if (user.status !== "ACTIVE") throw new BusinessError("User account is inactive", 403);
    const now = new Date().toISOString().replace("T", " ").slice(0, 19);
    user.signOnStatus = "LOGGED_IN";
    user.lastSignOnDate = now;
    return {
      userId: user.userId,
      signOnStatus: "LOGGED_IN",
      lastSignOnDate: now,
      message: "Sign-on recorded successfully",
    };
  },

  async signOff(auth) {
    const username = String(auth?.username || "").toLowerCase();
    const user = seed.USERS.find((u) => u.userId.toLowerCase() === username);
    if (!user) throw new BusinessError("User profile not found", 403);
    user.signOnStatus = "LOGGED_OUT";
    return {
      userId: user.userId,
      signOnStatus: "LOGGED_OUT",
      lastSignOnDate: user.lastSignOnDate,
      message: "Sign-off recorded successfully",
    };
  },

  // 2. Common INIT context for any UseCase
  async getInitContext(ctx) {
    const branchCode = ctx.session.branchCode;
    return {
      branchDate: getBranchDate(branchCode),
      branches: seed.BRANCHES.filter((b) => b.value === branchCode),
      kiborRates: seed.KIBOR_RATES,
    };
  },

  // 3. Set Date (CRM_SYS_UC0_SET_DATE)
  async setBranchDate(ctx, nextDate) {
    const { branchCode, userId } = ctx.session;
    const currentDate = getBranchDate(branchCode);
    const hasPending = db.loans.some(
      (l) => l.branchCode === branchCode && l.authStatus === "PENDING"
    );
    if (hasPending) {
      throw new BusinessError("Authorize Pending transaction");
    }
    if (!nextDate || nextDate <= currentDate) {
      throw new BusinessError("Next date must always be greater than current date.");
    }
    db.systemDates[branchCode] = {
      yDate: currentDate,
      tDate: nextDate,
      nDate: addDaysIso(nextDate, 1),
      updatedBy: userId,
    };
    return { branchDate: nextDate };
  },

  // 4. Assign Limit (CRM_LM_UC1_ASSIGN_LIMIT)
  async lookupCustomerForLimit(ctx, accountNo) {
    const customer = findCustomer(accountNo, ctx.session.branchCode);
    if (!customer) throw new BusinessError("Customer not found");
    if (customer.currencyCode !== "PKR") {
      throw new BusinessError("Only PKR Accounts are Allowed for Limit");
    }
    return { customerData: { ...customer } };
  },

  async assignLimit(ctx, accountNo, totalLimitRaw) {
    const { branchCode } = ctx.session;
    const customer = findCustomer(accountNo, branchCode);
    if (!customer) throw new BusinessError("Customer not found");
    if (customer.currencyCode !== "PKR") {
      throw new BusinessError("Only PKR Accounts are Allowed for Limit");
    }
    const totalLimit = Number(String(totalLimitRaw ?? "").replace(/,/g, "").trim());
    if (!Number.isFinite(totalLimit) || totalLimit <= 0) {
      throw new BusinessError("Please enter a valid limit");
    }
    if (totalLimit < customer.availedLimit) {
      throw new BusinessError(
        `Limit cannot be less than utilized limit (${formatMoney(customer.availedLimit)}).`
      );
    }
    if (!customer.hasLimit) {
      customer.limitNo = String(db.nextLimitSeq++).padStart(4, "0");
      customer.limitYear = Number(getBranchDate(branchCode).slice(0, 4));
      customer.hasLimit = true;
    }
    customer.totalLimit = round2(totalLimit);
    return { customerData: { ...customer } };
  },

  // 5. Book Loan (CRM_LN_UC1_BOOK_LOAN)
  async lookupAccountTitle(ctx, accountNo) {
    const customer = findCustomer(accountNo, ctx.session.branchCode);
    if (!customer) throw new BusinessError("Account not found");
    return { accountTitle: customer.accountTitle };
  },

  async checkAccountLimit(ctx, accountNo) {
    const { branchCode } = ctx.session;
    const customer = findCustomer(accountNo, branchCode);
    const remaining = customer && customer.hasLimit
      ? round2(customer.totalLimit - customer.availedLimit)
      : 0;
    if (!customer || !customer.hasLimit || remaining <= 0) {
      throw new BusinessError("No limit Available");
    }
    return {
      customerData: {
        ...customer,
        limitBalance: remaining,
        grantDate: getBranchDate(branchCode),
      },
    };
  },

  async bookLoan(ctx, payload) {
    const { branchCode, userId } = ctx.session;
    const customer = findCustomer(payload.accountNo, branchCode);
    if (!customer) throw new BusinessError("Account not found in your branch");
    const remaining = customer.hasLimit
      ? round2(customer.totalLimit - customer.availedLimit)
      : 0;
    const dealAmt = round2(Number(String(payload.dealAmount || 0).replace(/,/g, "")));
    if (!customer.hasLimit || dealAmt <= 0 || dealAmt > remaining) {
      throw new BusinessError("Deal Amount cannot exceed Limit Balance.");
    }

    const branchDate = getBranchDate(branchCode);
    const loanNo = String(db.nextLoanSeq++).padStart(4, "0");
    const loanYear = branchDate.slice(0, 4);
    const voucherNo = String(db.nextVoucherSeq++).padStart(4, "0");
    const voucherYear = Number(loanYear);
    const now = new Date().toISOString().slice(0, 19);

    customer.availedLimit = round2(customer.availedLimit + dealAmt);
    customer.shadowCredit = round2(customer.shadowCredit + dealAmt);
    const assetGl = findAssetGl(branchCode);
    if (assetGl) assetGl.shadowDebit = round2(assetGl.shadowDebit + dealAmt);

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
    appendHistory(newLoan, userId);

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

    return { loanNo, loanYear, loanData: { ...newLoan } };
  },

  // 6. Modify Loan (CRM_LN_UC2_MODIFY_LOAN)
  async fetchLoanForModify(ctx, loanNo, loanYear) {
    const loan = findLoanInBranch(loanNo, loanYear, ctx.session.branchCode);
    if (!loan) throw new BusinessError("Loan record not found");
    if (loan.authStatus === "PENDING") {
      throw new BusinessError(`Authorization is Pending against Loan No. ${loan.loanNo}/${loan.loanYear}`);
    }
    if (loan.status === "PAID") throw new BusinessError("Loan is Paid");
    if (loan.status === "CANCELLED") throw new BusinessError("Loan is Cancelled");
    if (loan.status !== "ACTIVE") {
      throw new BusinessError(`Loan status (${loan.status}) cannot be modified`);
    }
    return { loanData: enrichLoanWithLimit(loan) };
  },

  async parkModification(ctx, loanNo, loanYear, changes) {
    const { branchCode, userId } = ctx.session;
    const loan = findLoanInBranch(loanNo, loanYear, branchCode);
    if (!loan) throw new BusinessError("Loan record not found");
    if (loan.authStatus === "PENDING") {
      throw new BusinessError(`Authorization is Pending against Loan No. ${loan.loanNo}/${loan.loanYear}`);
    }
    if (loan.status !== "ACTIVE") throw new BusinessError(`Loan is ${loan.status}`);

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
    appendHistory(loan, userId);
    return {
      loanData: enrichLoanWithLimit(loan),
      message: `Modification for Loan ${loan.loanNo}/${loan.loanYear} parked for Authorization.`,
    };
  },

  // 7. Cancel Loan (CRM_LN_UC3_CANCEL_LOAN)
  async fetchLoanForCancel(ctx, loanNo, loanYear) {
    const { branchCode } = ctx.session;
    const loan = findLoanInBranch(loanNo, loanYear, branchCode);
    if (!loan) throw new BusinessError("Loan record not found");
    if (loan.status === "CANCELLED") throw new BusinessError("Deal is already cancelled");
    if (loan.grantDate !== getBranchDate(branchCode)) {
      throw new BusinessError("Deal not booked today\nDeal cannot be cancelled");
    }
    if (loan.status !== "NEW" || loan.authStatus !== "PENDING" || loan.loanOption !== "BOOK") {
      if (loan.loanOption === "CANCEL" && loan.authStatus === "PENDING") {
        throw new BusinessError(`Authorization is Pending against Loan No. ${loan.loanNo}/${loan.loanYear}`);
      }
      throw new BusinessError("Only unauthorized transaction can be cancel");
    }
    return { loanData: enrichLoanWithLimit(loan) };
  },

  async parkCancellation(ctx, loanNo, loanYear) {
    const { branchCode, userId } = ctx.session;
    const loan = findLoanInBranch(loanNo, loanYear, branchCode);
    if (!loan) throw new BusinessError("Loan record not found");
    await this.fetchLoanForCancel(ctx, loanNo, loanYear);

    const now = new Date().toISOString().slice(0, 19);
    loan.loanOption = "CANCEL";
    loan.pendingAction = "CANCEL";
    loan.authStatus = "PENDING";
    loan.createdBy = userId;
    loan.createdAt = now;
    loan.authBy = null;
    loan.authAt = null;
    appendHistory(loan, userId);
    return {
      loanData: enrichLoanWithLimit(loan),
      message: `Cancellation for Loan ${loan.loanNo}/${loan.loanYear} parked for Authorization.`,
    };
  },

  // 8. Inquire Loan (CRM_LN_UC4_INQUIRE_LOAN)
  async inquireLoan(ctx, loanNo, loanYear) {
    const loan = findLoanInBranch(loanNo, loanYear, ctx.session.branchCode);
    if (!loan) throw new BusinessError("Loan record not found");
    if (loan.authStatus === "PENDING") {
      throw new BusinessError(
        `Authorization is Pending against Loan No. ${loan.loanNo}/${loan.loanYear}`
      );
    }
    return { loanData: enrichLoanWithLimit(loan) };
  },

  // 9. Authorization queues (CRM_AU_UC1 / UC2 / UC3)
  async getPendingLoans(ctx, actionType) {
    const { branchCode } = ctx.session;
    const init = await this.getInitContext(ctx);
    const listRowsByKey = {};
    const transactions = db.loans
      .filter(
        (l) =>
          l.branchCode === branchCode &&
          l.authStatus === "PENDING" &&
          l.loanOption === actionType
      )
      .map((loan) => {
        const row = toPendingRow(loan);
        listRowsByKey[`${row.loanNo}/${row.loanYear}`] = {
          branchCode: loan.branchCode,
          accountNo: loan.accountNo,
          accountTitle: loan.accountTitle,
          currency: loan.currency || "PKR",
          dealAmount: loan.dealAmount,
          authStatus: loan.authStatus,
        };
        return row;
      });
    return { ...init, transactions, listRowsByKey };
  },

  async getAuthLoanDetail(ctx, loanNo, loanYear, actionType) {
    const { branchCode } = ctx.session;
    const loan = findLoanInBranch(loanNo, loanYear, branchCode);
    if (!loan || loan.authStatus !== "PENDING" || loan.loanOption !== actionType) {
      throw new BusinessError("Record is no longer pending authorization.");
    }
    const loanData = enrichLoanWithLimit(loan);
    return {
      loanData,
      viewedLoan: {
        loanNo: loan.loanNo,
        loanYear: loan.loanYear,
        narration2: `${loan.loanNo}/${loan.loanYear}`,
        branchCode: loan.branchCode,
        iden: "A",
        loanAmount: loan.dealAmount,
        noOfDays: loan.noOfDays,
        documentRefNo: `${loan.docRef1 || ""}${loan.docRef2 || ""}${loan.docRef3 || ""}`,
        remarks: loan.remarks || "",
      },
    };
  },

  async decideAuthorization(ctx, loanNo, loanYear, expectedOption, approved) {
    const { branchCode, userId } = ctx.session;
    const loan = findLoanInBranch(loanNo, loanYear, branchCode);
    if (!loan) throw new BusinessError("Record not found");
    if (loan.createdBy && loan.createdBy.toLowerCase() === userId.toLowerCase()) {
      throw new BusinessError("Maker cannot authorize or reject their own request.");
    }
    if (loan.authStatus !== "PENDING" || loan.loanOption !== expectedOption) {
      throw new BusinessError("Record is no longer pending authorization.");
    }

    const branchDate = getBranchDate(branchCode);
    const now = new Date().toISOString().slice(0, 19);
    const customer = findCustomer(loan.accountNo, branchCode);
    const assetGl = findAssetGl(branchCode);
    const loanTxns = db.transactions.filter(
      (t) =>
        t.voucherNo === loan.voucherNo &&
        Number(t.voucherYear) === Number(loan.voucherYear)
    );

    let voucherRows;

    if (expectedOption === "BOOK") {
      if (approved) {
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
          t.authBy = userId;
          t.authDate = branchDate;
        });
        loan.status = "ACTIVE";
        loan.authStatus = "AUTHORIZED";
        loan.pendingAction = null;
        loan.authBy = userId;
        loan.authAt = now;
        voucherRows = toVoucherRows(loanTxns);
      } else {
        if (assetGl) {
          assetGl.shadowDebit = round2(Math.max(0, assetGl.shadowDebit - loan.dealAmount));
        }
        if (customer) {
          customer.shadowCredit = round2(Math.max(0, customer.shadowCredit - loan.dealAmount));
          customer.availedLimit = round2(Math.max(0, customer.availedLimit - loan.dealAmount));
        }
        loanTxns.forEach((t) => {
          t.status = "REJECTED";
          t.authBy = userId;
          t.authDate = branchDate;
        });
        loan.status = "CANCELLED";
        loan.authStatus = "REJECTED";
        loan.pendingAction = null;
        loan.authBy = userId;
        loan.authAt = now;
      }
      appendHistory(loan, userId);
    } else if (expectedOption === "MODIFY") {
      if (approved) {
        loan.authStatus = "AUTHORIZED";
        loan.pendingAction = null;
        loan.authBy = userId;
        loan.authAt = now;
        appendHistory(loan, userId);
      } else {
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
          const profit = round2(((loan.dealAmount * (loan.applicableRate / 100)) / 365) * days);
          loan.noOfDays = days;
          loan.docRef1 = lastAuth.docRef1;
          loan.docRef2 = lastAuth.docRef2;
          loan.docRef3 = lastAuth.docRef3;
          loan.remarks = lastAuth.remarks;
          loan.maturityDate = addDaysIso(loan.grantDate, days);
          loan.profitAmount = profit;
          loan.receivableAmount = round2(loan.dealAmount + profit);
        }

        db.loanHistory.push({
          loanNo: loan.loanNo,
          loanYear: loan.loanYear,
          seqNo: nextHistorySeq(loan.loanNo, loan.loanYear),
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
          authBy: userId,
          authAt: now,
        });

        loan.loanOption = "BOOK";
        loan.status = "ACTIVE";
        loan.authStatus = "AUTHORIZED";
        loan.pendingAction = null;
        loan.authBy = userId;
        loan.authAt = now;
      }
    } else if (expectedOption === "CANCEL") {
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
          t.authBy = userId;
          t.authDate = branchDate;
        });
        loan.status = "CANCELLED";
        loan.authStatus = "AUTHORIZED";
        loan.pendingAction = null;
        loan.authBy = userId;
        loan.authAt = now;
        appendHistory(loan, userId);
      } else {
        db.loanHistory.push({
          loanNo: loan.loanNo,
          loanYear: loan.loanYear,
          seqNo: nextHistorySeq(loan.loanNo, loan.loanYear),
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
          authBy: userId,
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

    return { loanData: enrichLoanWithLimit(loan), ...(voucherRows ? { voucherRows } : {}) };
  },
};

module.exports = { stubStore, BusinessError };
