import { mockLoanStore } from "./mockLoanStore";

export function dispatchMockFsm(useCaseId, transition, data = {}) {
  console.log(`[MOCK FSM] ${useCaseId} -> ${transition}`, data);

  // Common lifecycle transitions
  if (transition === "INIT") {
    const ctx = mockLoanStore.getInitContext();
    if (useCaseId === "CRM_AU_UC1_AUTH_BOOK") {
      return { ...ctx, transactions: mockLoanStore.getPendingByAction("BOOK") };
    }
    if (useCaseId === "CRM_AU_UC2_AUTH_MODIFY") {
      return { ...ctx, transactions: mockLoanStore.getPendingByAction("MODIFY") };
    }
    if (useCaseId === "CRM_AU_UC3_AUTH_CANCEL") {
      return { ...ctx, transactions: mockLoanStore.getPendingByAction("CANCEL") };
    }
    return ctx;
  }

  if (transition === "KILL" || transition.endsWith("_EXIT_BTN") || transition.endsWith("_BACK_BTN")) {
    return {};
  }

  // --- SET DATE ---
  if (useCaseId === "CRM_SYS_UC0_SET_DATE" && transition === "MS1000_OK_BTN") {
    return mockLoanStore.setBranchDate(data.nextDate);
  }

  // --- ASSIGN LIMIT ---
  if (useCaseId === "CRM_LM_UC1_ASSIGN_LIMIT" && transition === "MS1000_OK_BTN") {
    const cust = mockLoanStore.findCustomerByAccountNumberWithoutBranchCode(
      data.accountNo || data.customerNo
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
      totalLimit
    );
  }

  // --- BOOK LOAN ---
  if (useCaseId === "CRM_LN_UC1_BOOK_LOAN") {
    if (transition === "MS1000_ACCOUNT_NO_BLUR") {
      const cust = mockLoanStore.findCustomer(data.accountNo);
      if (!cust) {
        return { mBoolean: true, errorMessage: "Account not found" };
      }
      return { accountTitle: cust.accountTitle };
    }
    if (transition === "MS1000_OK_BTN") {
      const cust = mockLoanStore.findCustomer(data.accountNo);
      const remaining = cust ? cust.totalLimit - cust.availedLimit : 0;
      if (!cust || remaining <= 0) {
        return { mBoolean: true, errorMessage: "No limit Available" };
      }
      return {
        customerData: {
          ...cust,
          limitBalance: remaining,
          grantDate: mockLoanStore.getInitContext().branchDate,
        },
      };
    }
    if (transition === "MS1005_BOOK_BTN") {
      return mockLoanStore.bookLoan(data);
    }
  }

  if (
    useCaseId === "CRM_AU_UC1_AUTH_BOOK" &&
    transition === "MS1007_OK_BTN"
  ) {
    return {};
  }

  // --- MODIFY LOAN ---
  if (useCaseId === "CRM_LN_UC2_MODIFY_LOAN") {
    if (transition === "MS1000_OK_BTN") {
      const loan = mockLoanStore.findLoan(data.loanNo, data.loanYear);
      if (!loan) return { mBoolean: true, errorMessage: "Loan record not found" };
      if (loan.authStatus === "PENDING") {
        return {
          mBoolean: true,
          errorMessage: `Authorization is Pending against Loan No. ${loan.loanNo}/${loan.loanYear}`,
        };
      }
      if (loan.status === "Paid") return { mBoolean: true, errorMessage: "Loan is Paid" };
      if (loan.status === "Cancelled") return { mBoolean: true, errorMessage: "Loan is Cancelled" };
      return { loanData: loan };
    }
    if (transition === "MS1005_MODIFY_BTN") {
      return mockLoanStore.parkModification(data.loanNo, data.loanYear, data.changes);
    }
  }

  // --- CANCEL LOAN ---
  if (useCaseId === "CRM_LN_UC3_CANCEL_LOAN") {
    if (transition === "MS1000_OK_BTN") {
      const loan = mockLoanStore.findLoan(data.loanNo, data.loanYear);
      if (!loan) return { mBoolean: true, errorMessage: "Loan record not found" };
      if (loan.status === "Cancelled") {
        return { mBoolean: true, errorMessage: "Deal is already cancelled" };
      }
      const today = mockLoanStore.getInitContext().branchDate;
      if (loan.grantDate !== today) {
        return {
          mBoolean: true,
          errorMessage: "Deal not booked today\nDeal cannot be cancelled",
        };
      }
      if (loan.authStatus === "AUTHORIZED") {
        return { mBoolean: true, errorMessage: "Only unauthorized transaction can be cancel" };
      }
      return { loanData: loan };
    }
    if (transition === "MS1005_CANCEL_BTN") {
      return mockLoanStore.parkCancellation(data.loanNo, data.loanYear);
    }
  }

  // --- INQUIRE LOAN ---
  if (useCaseId === "CRM_LN_UC4_INQUIRE_LOAN" && transition === "MS1000_OK_BTN") {
    const loan = mockLoanStore.findLoan(data.loanNo, data.loanYear);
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
    if (transition === "MS1006_AUTHORIZE_BTN") {
      return mockLoanStore.decideAuthorization(data.loanNo, data.loanYear, true);
    }
    if (transition === "MS1006_REJECT_BTN") {
      return mockLoanStore.decideAuthorization(data.loanNo, data.loanYear, false);
    }
  }

  return {};
}