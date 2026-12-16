import {
  INITIAL_CUSTOMERS,
  INITIAL_LOANS,
  MOCK_KIBOR_RATES,
  MOCK_BRANCHES,
} from "./mockLoanData";
import { getTodayIsoDate } from "./mockUsers";

const STORE_KEY = "bahl_loan_mock_db_v1";

function loadDb() {
  try {
    const raw = sessionStorage.getItem(STORE_KEY);
    if (raw) {
      const db = JSON.parse(raw);
      const newSamples = INITIAL_LOANS.filter(
        (loan) =>
          ["0005", "0006", "0007", "0008"].includes(loan.loanNo) &&
          !db.loans.some(
            (existing) =>
              existing.loanNo === loan.loanNo &&
              existing.loanYear === loan.loanYear
          )
      );
      const newCustomers = INITIAL_CUSTOMERS.filter(
        (customer) =>
          ["3001008112345600", "4001008112345600"].includes(
            customer.accountNo
          ) &&
          !db.customers.some(
            (existing) => existing.accountNo === customer.accountNo
          )
      );

      if (newSamples.length > 0 || newCustomers.length > 0) {
        db.loans.push(...JSON.parse(JSON.stringify(newSamples)));
        db.customers.push(...JSON.parse(JSON.stringify(newCustomers)));
        db.nextLoanSeq = Math.max(Number(db.nextLoanSeq) || 1, 9);
        saveDb(db);
      }

      return db;
    }
  } catch {
    // ignore storage errors
  }
  const initial = {
    branchDate: getTodayIsoDate(),
    nextLoanSeq: 9,
    nextVoucherSeq: 1235,
    nextTxnSeq: 1,
    customers: JSON.parse(JSON.stringify(INITIAL_CUSTOMERS)),
    loans: JSON.parse(JSON.stringify(INITIAL_LOANS)),
    pendingLimits: [],
  };
  saveDb(initial);
  return initial;
}

function saveDb(db) {
  sessionStorage.setItem(STORE_KEY, JSON.stringify(db));
}

function normalizeAcc(val) {
  return String(val || "").replace(/-/g, "").trim();
}

function findCustomerRecord(db, input, allowAccountPrefix = false) {
  const cleaned = normalizeAcc(input);
  const exactMatch = db.customers.find(
    (customer) =>
      normalizeAcc(customer.accountNo) === cleaned ||
      customer.customerNo === cleaned
  );
  if (exactMatch || !allowAccountPrefix || cleaned.length !== 13) {
    return exactMatch;
  }

  const prefixMatches = db.customers.filter((customer) =>
    normalizeAcc(customer.accountNo).startsWith(cleaned)
  );
  return prefixMatches.length === 1 ? prefixMatches[0] : undefined;
}

export const mockLoanStore = {
  reset() {
    sessionStorage.removeItem(STORE_KEY);
    return loadDb();
  },

  getInitContext() {
    const db = loadDb();
    return {
      branchDate: db.branchDate,
      branches: MOCK_BRANCHES,
      kiborRates: MOCK_KIBOR_RATES,
    };
  },

  findCustomer(input) {
    return findCustomerRecord(loadDb(), input);
  },

  findCustomerByAccountNumberWithoutBranchCode(input) {
    return findCustomerRecord(loadDb(), input, true);
  },

  updateCustomerLimit(accountNo, totalLimit) {
    const db = loadDb();
    const customer = findCustomerRecord(db, accountNo, true);
    if (!customer) return { mBoolean: true, errorMessage: "Customer not found" };
    if (customer.currencyCode !== "PKR") {
      return {
        mBoolean: true,
        errorMessage: "Only PKR Accounts are Allowed for Limit",
      };
    }
    if (!Number.isFinite(totalLimit) || totalLimit < 0) {
      return { mBoolean: true, errorMessage: "Please enter a valid limit" };
    }

    customer.totalLimit = totalLimit;
    saveDb(db);
    return { customerData: customer };
  },

  findLoan(loanNo, loanYear) {
    const db = loadDb();
    const no = String(loanNo || "").trim().padStart(4, "0");
    const yr = String(loanYear || "").trim();
    return db.loans.find((l) => l.loanNo === no && l.loanYear === yr);
  },

  hasPendingAuthorizations() {
    const db = loadDb();
    return (
      db.loans.some((l) => l.authStatus === "PENDING") ||
      db.pendingLimits.length > 0
    );
  },

  setBranchDate(nextIsoDate) {
    const db = loadDb();
    if (this.hasPendingAuthorizations()) {
      return { mBoolean: true, errorMessage: "Authorize Pending transaction" };
    }
    if (!nextIsoDate || nextIsoDate <= db.branchDate) {
      return {
        mBoolean: true,
        errorMessage: "Next date must always be greater than current date.",
      };
    }
    db.branchDate = nextIsoDate;
    saveDb(db);
    return { branchDate: db.branchDate };
  },

  bookLoan(payload) {
    const db = loadDb();
    const customer = this.findCustomer(payload.accountNo);
    const dealAmt = Number(String(payload.dealAmount || 0).replace(/,/g, ""));
    const loanNo = String(db.nextLoanSeq++).padStart(4, "0");
    const loanYear = db.branchDate.substring(0, 4);
    const voucherNo = `${String(db.nextVoucherSeq++).padStart(4, "0")} / ${loanYear}`;
    const txn1 = String(db.nextTxnSeq++);
    const txn2 = String(db.nextTxnSeq++);

    const newLoan = {
      loanNo,
      loanYear,
      status: "Active",
      authStatus: "PENDING",
      pendingAction: "BOOK",
      accountNo: customer?.accountNo || payload.accountNo,
      accountTitle: customer?.accountTitle || payload.accountTitle,
      accountCurrency: customer?.accountCurrency || "PAKISTANI RUPEES-586",
      assetGl: customer?.assetGl || "A01001011000",
      incomeGl: customer?.incomeGl || "I01001011000",
      totalLimit: customer?.totalLimit || 0,
      limitBalance: (customer?.totalLimit || 0) - (customer?.availedLimit || 0) - dealAmt,
      grantDate: db.branchDate,
      dealAmount: dealAmt,
      docRef1: payload.docRef1,
      docRef2: payload.docRef2,
      docRef3: payload.docRef3,
      remarks: payload.remarks,
      accrual: 0,
      noOfDays: Number(payload.noOfDays),
      maturityDate: payload.maturityDate,
      baseType: payload.baseType,
      baseRate: Number(payload.baseRate || 0),
      spreadRate: Number(payload.spreadRate || 0),
      applicableRate: Number(payload.applicableRate || 0),
      odRate: Number(payload.odRate || 0),
      profitAmount: Number(payload.profitAmount || 0),
      receivableAmount: Number(payload.receivableAmount || 0),
    };

    db.loans.push(newLoan);
    saveDb(db);

    const formattedAmt = dealAmt.toLocaleString("en-US", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    });

    return {
      loanNo,
      loanYear,
      loanData: newLoan,
      voucherRows: [
        {
          id: 1,
          transaction_code: "36036",
          voucher_no: voucherNo,
          transaction_no: txn1,
          account_no: newLoan.assetGl,
          account_title: "Financing",
          currency: "PKR",
          debit_amount: formattedAmt,
          credit_amount: "",
        },
        {
          id: 2,
          transaction_code: "86036",
          voucher_no: voucherNo,
          transaction_no: txn2,
          account_no: newLoan.accountNo,
          account_title: newLoan.accountTitle,
          currency: "PKR",
          debit_amount: "",
          credit_amount: formattedAmt,
        },
      ],
    };
  },

  parkModification(loanNo, loanYear, changes) {
    const db = loadDb();
    const loan = db.loans.find((l) => l.loanNo === loanNo && l.loanYear === loanYear);
    if (!loan) return { mBoolean: true, errorMessage: "Loan record not found" };
    const originalValues = {};
    for (const field of Object.keys(changes || {})) {
      originalValues[field] = {
        exists: Object.prototype.hasOwnProperty.call(loan, field),
        value: loan[field],
      };
    }
    Object.assign(loan, changes, {
      pendingOriginalValues: originalValues,
      authStatus: "PENDING",
      pendingAction: "MODIFY",
    });
    saveDb(db);
    return { loanData: loan, message: `Modification for Loan ${loanNo}/${loanYear} parked for Authorization.` };
  },

  parkCancellation(loanNo, loanYear) {
    const db = loadDb();
    const loan = db.loans.find((l) => l.loanNo === loanNo && l.loanYear === loanYear);
    if (!loan) return { mBoolean: true, errorMessage: "Loan record not found" };
    loan.authStatus = "PENDING";
    loan.pendingAction = "CANCEL";
    saveDb(db);
    return { loanData: loan, message: `Cancellation for Loan ${loanNo}/${loanYear} parked for Authorization.` };
  },

  getPendingByAction(actionType) {
    const db = loadDb();
    return db.loans
      .filter((l) => l.authStatus === "PENDING" && l.pendingAction === actionType)
      .map((l, idx) => ({
        id: `${l.loanYear}-${l.loanNo}`,
        transaction_no: String(idx + 1),
        loanNo: l.loanNo,
        loanYear: l.loanYear,
        ac_title: l.accountTitle,
        ac_no: l.accountNo,
        currency: "PKR",
        loanData: l,
      }));
  },

  decideAuthorization(loanNo, loanYear, approved) {
    const db = loadDb();
    const loan = db.loans.find((l) => l.loanNo === loanNo && l.loanYear === loanYear);
    if (!loan) return { mBoolean: true, errorMessage: "Record not found" };
    if (approved) {
      if (loan.pendingAction === "CANCEL") loan.status = "Cancelled";
      if (loan.pendingAction === "MODIFY") delete loan.pendingOriginalValues;
      loan.authStatus = "AUTHORIZED";
      loan.pendingAction = null;
    } else {
      if (loan.pendingAction === "BOOK") loan.status = "Cancelled";
      if (loan.pendingAction === "MODIFY" && loan.pendingOriginalValues) {
        for (const [field, original] of Object.entries(
          loan.pendingOriginalValues
        )) {
          if (original.exists) {
            loan[field] = original.value;
          } else {
            delete loan[field];
          }
        }
        delete loan.pendingOriginalValues;
      }
      loan.authStatus = "REJECTED";
      loan.pendingAction = null;
    }
    saveDb(db);
    return { loanData: loan };
  },
};