import store from "../store";
import { mockLoanStore } from "./mockLoanStore";

const USE_CASE_REQUIRED_RIGHT = {
  CRM_SYS_UC0_SET_DATE: "SYSTEM:SET_DATE",
  CRM_LM_UC1_ASSIGN_LIMIT: "LIMIT:ASSIGN",
  CRM_LN_UC1_BOOK_LOAN: "LOAN:BOOK",
  CRM_LN_UC2_MODIFY_LOAN: "LOAN:MODIFY",
  CRM_LN_UC3_CANCEL_LOAN: "LOAN:CANCEL",
  CRM_LN_UC4_INQUIRE_LOAN: "LOAN:INQUIRE",
  CRM_AU_UC1_AUTH_BOOK: "LOAN:AUTH_BOOK",
  CRM_AU_UC2_AUTH_MODIFY: "LOAN:AUTH_MODIFY",
  CRM_AU_UC3_AUTH_CANCEL: "LOAN:AUTH_CANCEL",
};

function getSessionContext(data = {}) {
  const headers = store.getters.getHeaders || {};
  const branchCode = String(
    headers.loginBranch || data?.header?.loginBranch || "1001"
  ).padStart(4, "0");
  const userId = headers.loginUserId || data?.header?.loginUserId || "";
  return { branchCode, userId };
}

export function dispatchMockFsm(useCaseId, transition, data = {}) {
  console.log(`[MOCK FSM] ${useCaseId} -> ${transition}`, data);

  if (transition === "KILL" || transition.endsWith("_EXIT_BTN") || transition.endsWith("_BACK_BTN")) {
    return {};
  }

  // Layer 3: enforce user_rights on every UseCase call
  const requiredRight = USE_CASE_REQUIRED_RIGHT[useCaseId];
  if (requiredRight && !store.getters.hasRight(requiredRight)) {
    return {
      mBoolean: true,
      errorMessage: "You are not authorized to perform this activity",
    };
  }

  const session = getSessionContext(data);

  // Common lifecycle transitions
  if (transition === "INIT") {
    const ctx = mockLoanStore.getInitContext(session.branchCode);
    if (useCaseId === "CRM_AU_UC1_AUTH_BOOK") {
      return { ...ctx, transactions: mockLoanStore.getPendingByAction("BOOK", session.branchCode) };
    }
    if (useCaseId === "CRM_AU_UC2_AUTH_MODIFY") {
      return { ...ctx, transactions: mockLoanStore.getPendingByAction("MODIFY", session.branchCode) };
    }
    if (useCaseId === "CRM_AU_UC3_AUTH_CANCEL") {
      return { ...ctx, transactions: mockLoanStore.getPendingByAction("CANCEL", session.branchCode) };
    }
    return ctx;
  }

  // --- SET DATE ---
  if (useCaseId === "CRM_SYS_UC0_SET_DATE" && transition === "MS1000_OK_BTN") {
    return mockLoanStore.setBranchDate(data.nextDate, session.branchCode, session.userId);
  }

  // --- ASSIGN LIMIT ---
  if (useCaseId === "CRM_LM_UC1_ASSIGN_LIMIT" && transition === "MS1000_OK_BTN") {
    const cust = mockLoanStore.findCustomerByAccountNumberWithoutBranchCode(
      data.accountNo || data.customerNo,
      session.branchCode
    );
    if (!cust) return { mBoolean: true, errorMessage: "Customer not found" };
    if (cust.currencyCode !== "PKR") {
      return { mBoolean: true, errorMessage: "Only PKR Accounts are Allowed for Limit" };
    }
    return { customerData: cust };
  }
  if (useCaseId === "CRM_LM_UC1_ASSIGN_LIMIT" && transition === "MS1000_ADD_BTN") {
    const totalLimit = Number(
      String(data.totalLimit ?? "").replace(/,/g, "").trim()
    );
    return mockLoanStore.updateCustomerLimit(
      data.accountNo || data.customerNo,
      totalLimit,
      session.branchCode
    );
  }

  // --- BOOK LOAN ---
  if (useCaseId === "CRM_LN_UC1_BOOK_LOAN") {
    if (transition === "MS1000_ACCOUNT_NO_BLUR") {
      const cust = mockLoanStore.findCustomer(data.accountNo, session.branchCode);
      if (!cust) {
        return { mBoolean: true, errorMessage: "Account not found" };
      }
      return { accountTitle: cust.accountTitle };
    }
    if (transition === "MS1000_OK_BTN") {
      const cust = mockLoanStore.findCustomer(data.accountNo, session.branchCode);
      const remaining = cust && cust.hasLimit ? cust.totalLimit - cust.availedLimit : 0;
      if (!cust || !cust.hasLimit || remaining <= 0) {
        return { mBoolean: true, errorMessage: "No limit Available" };
      }
      return {
        customerData: {
          ...cust,
          limitBalance: remaining,
          grantDate: mockLoanStore.getBranchDate(session.branchCode),
        },
      };
    }
    if (transition === "MS1005_BOOK_BTN") {
      return mockLoanStore.bookLoan(data, session);
    }
  }

  if (useCaseId === "CRM_AU_UC1_AUTH_BOOK" && transition === "MS1007_OK_BTN") {
    return {};
  }

  // --- MODIFY LOAN ---
  if (useCaseId === "CRM_LN_UC2_MODIFY_LOAN") {
    if (transition === "MS1000_OK_BTN") {
      const loan = mockLoanStore.findLoan(data.loanNo, data.loanYear, session.branchCode);
      if (!loan) return { mBoolean: true, errorMessage: "Loan record not found" };
      if (loan.authStatus === "PENDING") {
        return {
          mBoolean: true,
          errorMessage: `Authorization is Pending against Loan No. ${loan.loanNo}/${loan.loanYear}`,
        };
      }
      if (loan.status === "PAID") return { mBoolean: true, errorMessage: "Loan is Paid" };
      if (loan.status === "CANCELLED") return { mBoolean: true, errorMessage: "Loan is Cancelled" };
      if (loan.status !== "ACTIVE") {
        return { mBoolean: true, errorMessage: `Loan status (${loan.status}) cannot be modified` };
      }
      return { loanData: loan };
    }
    if (transition === "MS1005_MODIFY_BTN") {
      return mockLoanStore.parkModification(data.loanNo, data.loanYear, data.changes, session);
    }
  }

  // --- CANCEL LOAN ---
  if (useCaseId === "CRM_LN_UC3_CANCEL_LOAN") {
    if (transition === "MS1000_OK_BTN") {
      const loan = mockLoanStore.findLoan(data.loanNo, data.loanYear, session.branchCode);
      if (!loan) return { mBoolean: true, errorMessage: "Loan record not found" };
      if (loan.status === "CANCELLED") {
        return { mBoolean: true, errorMessage: "Deal is already cancelled" };
      }
      const today = mockLoanStore.getBranchDate(session.branchCode);
      if (loan.grantDate !== today) {
        return {
          mBoolean: true,
          errorMessage: "Deal not booked today\nDeal cannot be cancelled",
        };
      }
      if (loan.status !== "NEW" || loan.authStatus !== "PENDING" || loan.loanOption !== "BOOK") {
        if (loan.loanOption === "CANCEL" && loan.authStatus === "PENDING") {
          return {
            mBoolean: true,
            errorMessage: `Authorization is Pending against Loan No. ${loan.loanNo}/${loan.loanYear}`,
          };
        }
        return { mBoolean: true, errorMessage: "Only unauthorized transaction can be cancel" };
      }
      return { loanData: loan };
    }
    if (transition === "MS1005_CANCEL_BTN") {
      return mockLoanStore.parkCancellation(data.loanNo, data.loanYear, session);
    }
  }

  // --- INQUIRE LOAN ---
  if (useCaseId === "CRM_LN_UC4_INQUIRE_LOAN" && transition === "MS1000_OK_BTN") {
    const loan = mockLoanStore.findLoan(data.loanNo, data.loanYear, session.branchCode);
    if (!loan) return { mBoolean: true, errorMessage: "Loan record not found" };
    if (loan.authStatus === "PENDING") {
      return {
        mBoolean: true,
        errorMessage: `Authorization is Pending against Loan No. ${loan.loanNo}/${loan.loanYear}`,
      };
    }
    return { loanData: loan };
  }

  // --- AUTHORIZATION (BOOK / MODIFY / CANCEL) ---
  if (useCaseId.startsWith("CRM_AU_")) {
    if (transition === "MS1006_VIEW_BTN") {
      const loan = mockLoanStore.findLoan(data.loanNo, data.loanYear, session.branchCode);
      if (!loan || loan.authStatus !== "PENDING") {
        return { mBoolean: true, errorMessage: "Record is no longer pending authorization." };
      }
      return { loanData: loan };
    }
    if (transition === "MS1006_AUTHORIZE_BTN") {
      return mockLoanStore.decideAuthorization(data.loanNo, data.loanYear, true, session);
    }
    if (transition === "MS1006_REJECT_BTN") {
      return mockLoanStore.decideAuthorization(data.loanNo, data.loanYear, false, session);
    }
  }

  return {};
}
