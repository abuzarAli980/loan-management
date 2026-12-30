import {
  INITIAL_CUSTOMERS,
  INITIAL_LOANS,
  MOCK_KIBOR_RATES,
  MOCK_BRANCHES,
} from "./mockLoanData";
import { toPendingLoanTableRow } from "../utilities/loanAuthorization";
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
          ["3001008112345", "4001008112345"].includes(
            customer.accountNo
          ) &&
          !db.customers.some(
            (existing) => existing.accountNo === customer.accountNo
          )
      );
      const customerNumbersChanged = db.customers.some((customer) => {
        const initialCustomer = INITIAL_CUSTOMERS.find(
          (initial) => initial.accountNo === customer.accountNo
        );
        if (!initialCustomer || customer.customerNo === initialCustomer.customerNo) {
          return false;
        }
        customer.customerNo = initialCustomer.customerNo;
        return true;
      });

      if (
        newSamples.length > 0 ||
        newCustomers.length > 0 ||
        customerNumbersChanged
      ) {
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

function findCustomerRecord(db, input) {
  const cleaned = normalizeAcc(input);
  return db.customers.find(
    (customer) =>
      normalizeAcc(customer.accountNo) === cleaned ||
      customer.customerNo === cleaned
  );
}

function createLoanVoucherRows(db, loan) {
  const voucherNo = `${String(db.nextVoucherSeq++).padStart(4, "0")} / ${loan.loanYear}`;
  const formattedAmount = Number(loan.dealAmount || 0).toLocaleString("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
  const firstTransactionNo = String(db.nextTxnSeq++);
  const secondTransactionNo = String(db.nextTxnSeq++);

  return [
    {
      id: 1,
      transaction_code: "36036",
      voucher_no: voucherNo,
      transaction_no: firstTransactionNo,
      account_no: loan.assetGl,
      account_title: "Financing",
      currency: "PKR",
      debit_amount: formattedAmount,
      credit_amount: "",
    },
    {
      id: 2,
      transaction_code: "86036",
      voucher_no: voucherNo,
      transaction_no: secondTransactionNo,
      account_no: loan.accountNo,
      account_title: loan.accountTitle,
      currency: "PKR",
      debit_amount: "",
      credit_amount: formattedAmount,
    },
  ];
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

  findCustomerByCustomerNo(input) {
    const cleaned = normalizeAcc(input);
    return loadDb().customers.find((customer) => customer.customerNo === cleaned);
  },

  updateCustomerLimit(customerNo, totalLimit) {
    const db = loadDb();
    const cleaned = normalizeAcc(customerNo);
    const customer = db.customers.find(
      (record) => record.customerNo === cleaned
    );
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

    return { loanNo, loanYear, loanData: newLoan };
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
      .map((l) =>
        toPendingLoanTableRow({
          id: `${l.loanYear}-${l.loanNo}`,
          loanNo: l.loanNo,
          loanYear: l.loanYear,
          accountTitle: l.accountTitle,
          accountNo: l.accountNo,
          currency: "PKR",
          pendingAction: l.pendingAction,
          dealAmount: l.dealAmount,
          loanData: l,
        })
      );
  },

  decideAuthorization(loanNo, loanYear, approved) {
    const db = loadDb();
    const loan = db.loans.find((l) => l.loanNo === loanNo && l.loanYear === loanYear);
    if (!loan) return { mBoolean: true, errorMessage: "Record not found" };
    let voucherRows;
    if (approved) {
      if (loan.pendingAction === "BOOK") {
        voucherRows = loan.voucherRows || createLoanVoucherRows(db, loan);
        loan.voucherRows = voucherRows;
      }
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
    return { loanData: loan, ...(voucherRows ? { voucherRows } : {}) };
  },
};