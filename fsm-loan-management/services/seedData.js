"use strict";

// Canonical seed fixtures aligned 1-to-1 with:
//   abuzar/p_poolm_poolparam_uc1_invst_linkng/db.txt
//   abuzar/p_poolm_poolparam_uc1_invst_linkng/seed_db.txt

const MAKER_RIGHTS = [
  "LIMIT:ASSIGN",
  "LOAN:BOOK",
  "LOAN:MODIFY",
  "LOAN:CANCEL",
  "LOAN:INQUIRE",
];

const CHECKER_RIGHTS = [
  "LOAN:INQUIRE",
  "LOAN:AUTH_BOOK",
  "LOAN:AUTH_MODIFY",
  "LOAN:AUTH_CANCEL",
  "SYSTEM:SET_DATE",
];

const BRANCHES = [
  { value: "1001", option: "1001 - I.I. Chundrigar Road Main Branch" },
  { value: "1002", option: "1002 - Clifton Block 4 Branch" },
];

const USERS = [
  {
    userId: "maker01",
    userName: "Ahmed Raza",
    branchCode: "1001",
    branchName: "I.I. Chundrigar Road Main Branch",
    userGroup: "MAKER",
    status: "ACTIVE",
    lastSignOnDate: "2026-12-21",
    allActivities: MAKER_RIGHTS,
  },
  {
    userId: "checker01",
    userName: "Sana Tariq",
    branchCode: "1001",
    branchName: "I.I. Chundrigar Road Main Branch",
    userGroup: "CHECKER",
    status: "ACTIVE",
    lastSignOnDate: "2026-12-20",
    allActivities: CHECKER_RIGHTS,
  },
  {
    userId: "maker02",
    userName: "Bilal Siddiqui",
    branchCode: "1002",
    branchName: "Clifton Block 4 Branch",
    userGroup: "MAKER",
    status: "ACTIVE",
    lastSignOnDate: null,
    allActivities: MAKER_RIGHTS,
  },
  {
    userId: "checker02",
    userName: "Ayesha Mahmood",
    branchCode: "1002",
    branchName: "Clifton Block 4 Branch",
    userGroup: "CHECKER",
    status: "ACTIVE",
    lastSignOnDate: "2026-12-20",
    allActivities: CHECKER_RIGHTS,
  },
  {
    userId: "maker03",
    userName: "Usman Khalid",
    branchCode: "1002",
    branchName: "Clifton Block 4 Branch",
    userGroup: "MAKER",
    status: "INACTIVE",
    lastSignOnDate: "2026-12-10",
    allActivities: [],
  },
];

const INITIAL_SYSTEM_DATES = {
  "1001": { tDate: "2026-12-21", nDate: "2026-12-22", yDate: "2026-12-20", updatedBy: "checker01" },
  "1002": { tDate: "2026-12-21", nDate: "2026-12-22", yDate: "2026-12-20", updatedBy: "checker02" },
};

const KIBOR_RATES = {
  "FIXED RATE": "14.00",
  "1 Month KIBOR": "11.50",
  "3 Month KIBOR": "11.25",
  "6 Month KIBOR": "11.00",
};

const INITIAL_GL_ACCOUNTS = [
  { branchCode: "1001", glCode: "A01001011000", iden: "A", glTitle: "Financing", currency: "PKR", balance: -150000.0, shadowDebit: 270000.0, shadowCredit: 0.0 },
  { branchCode: "1001", glCode: "I02001011000", iden: "I", glTitle: "Markup Income", currency: "PKR", balance: 0.0, shadowDebit: 0.0, shadowCredit: 0.0 },
  { branchCode: "1002", glCode: "A01001011000", iden: "A", glTitle: "Financing", currency: "PKR", balance: 0.0, shadowDebit: 0.0, shadowCredit: 0.0 },
  { branchCode: "1002", glCode: "I02001011000", iden: "I", glTitle: "Markup Income", currency: "PKR", balance: 0.0, shadowDebit: 0.0, shadowCredit: 0.0 },
];

const INITIAL_CUSTOMERS = [
  { branchCode: "1001", accountNo: "0081123456000", customerNo: "0081123456000", accountTitle: "ABC Company", currencyCode: "PKR", accountCurrency: "PAKISTANI RUPEES-586", assetGl: "A01001011000", incomeGl: "I02001011000", ledgerBalance: 600000.0, shadowDebit: 0.0, shadowCredit: 250000.0, limitNo: "0001", limitYear: 2026, hasLimit: true, totalLimit: 1000000.0, availedLimit: 350000.0, status: "ACTIVE" },
  { branchCode: "1001", accountNo: "0081234567001", customerNo: "0081234567001", accountTitle: "Kamran Ahmed", currencyCode: "PKR", accountCurrency: "PAKISTANI RUPEES-586", assetGl: "A01001011000", incomeGl: "I02001011000", ledgerBalance: 200000.0, shadowDebit: 0.0, shadowCredit: 20000.0, limitNo: "0002", limitYear: 2026, hasLimit: true, totalLimit: 500000.0, availedLimit: 70000.0, status: "ACTIVE" },
  { branchCode: "1001", accountNo: "0081345678002", customerNo: "0081345678002", accountTitle: "Indus Textiles", currencyCode: "PKR", accountCurrency: "PAKISTANI RUPEES-586", assetGl: "A01001011000", incomeGl: "I02001011000", ledgerBalance: 1000000.0, shadowDebit: 0.0, shadowCredit: 0.0, limitNo: null, limitYear: null, hasLimit: false, totalLimit: 0.0, availedLimit: 0.0, status: "ACTIVE" },
  { branchCode: "1001", accountNo: "0092123456013", customerNo: "0092123456013", accountTitle: "ABC Company USD", currencyCode: "USD", accountCurrency: "US DOLLAR-840", assetGl: "A01001011000", incomeGl: "I02001011000", ledgerBalance: 25000.0, shadowDebit: 0.0, shadowCredit: 0.0, limitNo: null, limitYear: null, hasLimit: false, totalLimit: 0.0, availedLimit: 0.0, status: "ACTIVE" },
  { branchCode: "1002", accountNo: "0081456789004", customerNo: "0081456789004", accountTitle: "Hina Farooq", currencyCode: "PKR", accountCurrency: "PAKISTANI RUPEES-586", assetGl: "A01001011000", incomeGl: "I02001011000", ledgerBalance: 300000.0, shadowDebit: 0.0, shadowCredit: 0.0, limitNo: "0003", limitYear: 2026, hasLimit: true, totalLimit: 400000.0, availedLimit: 0.0, status: "ACTIVE" },
];

const INITIAL_LOANS = [
  { loanNo: "0001", loanYear: "2026", branchCode: "1001", status: "ACTIVE", authStatus: "AUTHORIZED", loanOption: "BOOK", pendingAction: null, accountNo: "0081123456000", accountTitle: "ABC Company", accountCurrency: "PAKISTANI RUPEES-586", currency: "PKR", assetGl: "A01001011000", incomeGl: "I02001011000", limitNo: "0001", limitYear: 2026, totalLimit: 1000000.0, limitBalance: 650000.0, grantDate: "2026-12-11", dealAmount: 100000.0, docRef1: "DOCA", docRef2: "2026", docRef3: "0001", remarks: "Working capital facility Q4", accrual: 363.01, noOfDays: 90, maturityDate: "2027-03-11", baseType: "3 Month KIBOR", baseRate: 11.25, spreadRate: 2.0, applicableRate: 13.25, profitAmount: 3267.12, receivableAmount: 103267.12, createdBy: "maker01", createdAt: "2026-12-11T10:00:00", authBy: "checker01", authAt: "2026-12-11T10:30:00", voucherNo: "1001", voucherYear: 2026 },
  { loanNo: "0002", loanYear: "2026", branchCode: "1001", status: "ACTIVE", authStatus: "PENDING", loanOption: "MODIFY", pendingAction: "MODIFY", accountNo: "0081234567001", accountTitle: "Kamran Ahmed", accountCurrency: "PAKISTANI RUPEES-586", currency: "PKR", assetGl: "A01001011000", incomeGl: "I02001011000", limitNo: "0002", limitYear: 2026, totalLimit: 500000.0, limitBalance: 430000.0, grantDate: "2026-12-16", dealAmount: 50000.0, docRef1: "DOCB", docRef2: "2026", docRef3: "0002", remarks: "Tenor extended to 45 days per request", accrual: 102.74, noOfDays: 45, maturityDate: "2027-01-30", baseType: "FIXED RATE", baseRate: 14.0, spreadRate: 1.0, applicableRate: 15.0, profitAmount: 924.66, receivableAmount: 50924.66, createdBy: "maker01", createdAt: "2026-12-21T09:45:00", authBy: null, authAt: null, voucherNo: "1002", voucherYear: 2026 },
  { loanNo: "0003", loanYear: "2026", branchCode: "1001", status: "CANCELLED", authStatus: "AUTHORIZED", loanOption: "CANCEL", pendingAction: null, accountNo: "0081123456000", accountTitle: "ABC Company", accountCurrency: "PAKISTANI RUPEES-586", currency: "PKR", assetGl: "A01001011000", incomeGl: "I02001011000", limitNo: "0001", limitYear: 2026, totalLimit: 1000000.0, limitBalance: 650000.0, grantDate: "2026-12-18", dealAmount: 15000.0, docRef1: "DOCA", docRef2: "2026", docRef3: "0003", remarks: "Entered under wrong tenor; cancelled same day", accrual: 0.0, noOfDays: 30, maturityDate: "2027-01-17", baseType: "1 Month KIBOR", baseRate: 11.5, spreadRate: 0.5, applicableRate: 12.0, profitAmount: 147.95, receivableAmount: 15147.95, createdBy: "maker01", createdAt: "2026-12-18T14:10:00", authBy: "checker01", authAt: "2026-12-18T14:20:00", voucherNo: "1003", voucherYear: 2026 },
  { loanNo: "0004", loanYear: "2026", branchCode: "1001", status: "NEW", authStatus: "PENDING", loanOption: "BOOK", pendingAction: "BOOK", accountNo: "0081123456000", accountTitle: "ABC Company", accountCurrency: "PAKISTANI RUPEES-586", currency: "PKR", assetGl: "A01001011000", incomeGl: "I02001011000", limitNo: "0001", limitYear: 2026, totalLimit: 1000000.0, limitBalance: 650000.0, grantDate: "2026-12-21", dealAmount: 250000.0, docRef1: "DOCA", docRef2: "2026", docRef3: "0004", remarks: "Inventory restocking financing", accrual: 0.0, noOfDays: 60, maturityDate: "2027-02-19", baseType: "6 Month KIBOR", baseRate: 11.0, spreadRate: 1.5, applicableRate: 12.5, profitAmount: 5136.99, receivableAmount: 255136.99, createdBy: "maker01", createdAt: "2026-12-21T09:15:00", authBy: null, authAt: null, voucherNo: "1004", voucherYear: 2026 },
  { loanNo: "0005", loanYear: "2026", branchCode: "1001", status: "NEW", authStatus: "PENDING", loanOption: "CANCEL", pendingAction: "CANCEL", accountNo: "0081234567001", accountTitle: "Kamran Ahmed", accountCurrency: "PAKISTANI RUPEES-586", currency: "PKR", assetGl: "A01001011000", incomeGl: "I02001011000", limitNo: "0002", limitYear: 2026, totalLimit: 500000.0, limitBalance: 430000.0, grantDate: "2026-12-21", dealAmount: 20000.0, docRef1: "DOCB", docRef2: "2026", docRef3: "0005", remarks: "Duplicate booking entry", accrual: 0.0, noOfDays: 30, maturityDate: "2027-01-20", baseType: "1 Month KIBOR", baseRate: 11.5, spreadRate: 2.5, applicableRate: 14.0, profitAmount: 230.14, receivableAmount: 20230.14, createdBy: "maker01", createdAt: "2026-12-21T10:15:00", authBy: null, authAt: null, voucherNo: "1005", voucherYear: 2026 },
];

const INITIAL_LOAN_HISTORY = [
  { loanNo: "0001", loanYear: "2026", seqNo: 1, noOfDays: 90, docRef1: "DOCA", docRef2: "2026", docRef3: "0001", remarks: "Working capital facility Q4", loanOption: "BOOK", loanStatus: "NEW", authStatus: "PENDING", createdBy: "maker01", createdAt: "2026-12-11T10:00:00", authBy: null, authAt: null },
  { loanNo: "0001", loanYear: "2026", seqNo: 2, noOfDays: 90, docRef1: "DOCA", docRef2: "2026", docRef3: "0001", remarks: "Working capital facility Q4", loanOption: "BOOK", loanStatus: "ACTIVE", authStatus: "AUTHORIZED", createdBy: "maker01", createdAt: "2026-12-11T10:00:00", authBy: "checker01", authAt: "2026-12-11T10:30:00" },
  { loanNo: "0002", loanYear: "2026", seqNo: 1, noOfDays: 30, docRef1: "DOCB", docRef2: "2026", docRef3: "0002", remarks: "Short term personal bridge loan", loanOption: "BOOK", loanStatus: "NEW", authStatus: "PENDING", createdBy: "maker01", createdAt: "2026-12-16T11:00:00", authBy: null, authAt: null },
  { loanNo: "0002", loanYear: "2026", seqNo: 2, noOfDays: 30, docRef1: "DOCB", docRef2: "2026", docRef3: "0002", remarks: "Short term personal bridge loan", loanOption: "BOOK", loanStatus: "ACTIVE", authStatus: "AUTHORIZED", createdBy: "maker01", createdAt: "2026-12-16T11:00:00", authBy: "checker01", authAt: "2026-12-16T11:20:00" },
  { loanNo: "0002", loanYear: "2026", seqNo: 3, noOfDays: 45, docRef1: "DOCB", docRef2: "2026", docRef3: "0002", remarks: "Tenor extended to 45 days per request", loanOption: "MODIFY", loanStatus: "ACTIVE", authStatus: "PENDING", createdBy: "maker01", createdAt: "2026-12-21T09:45:00", authBy: null, authAt: null },
  { loanNo: "0003", loanYear: "2026", seqNo: 1, noOfDays: 30, docRef1: "DOCA", docRef2: "2026", docRef3: "0003", remarks: "Short term supplier advance", loanOption: "BOOK", loanStatus: "NEW", authStatus: "PENDING", createdBy: "maker01", createdAt: "2026-12-18T14:00:00", authBy: null, authAt: null },
  { loanNo: "0003", loanYear: "2026", seqNo: 2, noOfDays: 30, docRef1: "DOCA", docRef2: "2026", docRef3: "0003", remarks: "Entered under wrong tenor; cancelled same day", loanOption: "CANCEL", loanStatus: "NEW", authStatus: "PENDING", createdBy: "maker01", createdAt: "2026-12-18T14:10:00", authBy: null, authAt: null },
  { loanNo: "0003", loanYear: "2026", seqNo: 3, noOfDays: 30, docRef1: "DOCA", docRef2: "2026", docRef3: "0003", remarks: "Entered under wrong tenor; cancelled same day", loanOption: "CANCEL", loanStatus: "CANCELLED", authStatus: "AUTHORIZED", createdBy: "maker01", createdAt: "2026-12-18T14:10:00", authBy: "checker01", authAt: "2026-12-18T14:20:00" },
  { loanNo: "0004", loanYear: "2026", seqNo: 1, noOfDays: 60, docRef1: "DOCA", docRef2: "2026", docRef3: "0004", remarks: "Inventory restocking financing", loanOption: "BOOK", loanStatus: "NEW", authStatus: "PENDING", createdBy: "maker01", createdAt: "2026-12-21T09:15:00", authBy: null, authAt: null },
  { loanNo: "0005", loanYear: "2026", seqNo: 1, noOfDays: 30, docRef1: "DOCB", docRef2: "2026", docRef3: "0005", remarks: "Duplicate booking entry", loanOption: "BOOK", loanStatus: "NEW", authStatus: "PENDING", createdBy: "maker01", createdAt: "2026-12-21T10:05:00", authBy: null, authAt: null },
  { loanNo: "0005", loanYear: "2026", seqNo: 2, noOfDays: 30, docRef1: "DOCB", docRef2: "2026", docRef3: "0005", remarks: "Duplicate booking entry", loanOption: "CANCEL", loanStatus: "NEW", authStatus: "PENDING", createdBy: "maker01", createdAt: "2026-12-21T10:15:00", authBy: null, authAt: null },
];

const INITIAL_TRANSACTIONS = [
  { voucherYear: 2026, voucherNo: "1001", tranNo: 1, tranCode: "36036", branchCode: "1001", accountNo: null, glCode: "A01001011000", title: "Financing", amount: -100000.0, currency: "PKR", narration1: "DOCA20260001", narration2: "0001/2026", narration3: "Loan disbursement debit", status: "AUTHORIZED", postDate: "2026-12-11", postBy: "maker01", authBy: "checker01", authDate: "2026-12-11" },
  { voucherYear: 2026, voucherNo: "1001", tranNo: 2, tranCode: "86036", branchCode: "1001", accountNo: "0081123456000", glCode: null, title: "ABC Company", amount: 100000.0, currency: "PKR", narration1: "DOCA20260001", narration2: "0001/2026", narration3: "Loan disbursement credit", status: "AUTHORIZED", postDate: "2026-12-11", postBy: "maker01", authBy: "checker01", authDate: "2026-12-11" },
  { voucherYear: 2026, voucherNo: "1002", tranNo: 1, tranCode: "36036", branchCode: "1001", accountNo: null, glCode: "A01001011000", title: "Financing", amount: -50000.0, currency: "PKR", narration1: "DOCB20260002", narration2: "0002/2026", narration3: "Loan disbursement debit", status: "AUTHORIZED", postDate: "2026-12-16", postBy: "maker01", authBy: "checker01", authDate: "2026-12-16" },
  { voucherYear: 2026, voucherNo: "1002", tranNo: 2, tranCode: "86036", branchCode: "1001", accountNo: "0081234567001", glCode: null, title: "Kamran Ahmed", amount: 50000.0, currency: "PKR", narration1: "DOCB20260002", narration2: "0002/2026", narration3: "Loan disbursement credit", status: "AUTHORIZED", postDate: "2026-12-16", postBy: "maker01", authBy: "checker01", authDate: "2026-12-16" },
  { voucherYear: 2026, voucherNo: "1003", tranNo: 1, tranCode: "36036", branchCode: "1001", accountNo: null, glCode: "A01001011000", title: "Financing", amount: -15000.0, currency: "PKR", narration1: "DOCA20260003", narration2: "0003/2026", narration3: "Loan disbursement debit", status: "CANCELLED", postDate: "2026-12-18", postBy: "maker01", authBy: "checker01", authDate: "2026-12-18" },
  { voucherYear: 2026, voucherNo: "1003", tranNo: 2, tranCode: "86036", branchCode: "1001", accountNo: "0081123456000", glCode: null, title: "ABC Company", amount: 15000.0, currency: "PKR", narration1: "DOCA20260003", narration2: "0003/2026", narration3: "Loan disbursement credit", status: "CANCELLED", postDate: "2026-12-18", postBy: "maker01", authBy: "checker01", authDate: "2026-12-18" },
  { voucherYear: 2026, voucherNo: "1004", tranNo: 1, tranCode: "36036", branchCode: "1001", accountNo: null, glCode: "A01001011000", title: "Financing", amount: -250000.0, currency: "PKR", narration1: "DOCA20260004", narration2: "0004/2026", narration3: "Loan disbursement debit", status: "PENDING", postDate: "2026-12-21", postBy: "maker01", authBy: null, authDate: null },
  { voucherYear: 2026, voucherNo: "1004", tranNo: 2, tranCode: "86036", branchCode: "1001", accountNo: "0081123456000", glCode: null, title: "ABC Company", amount: 250000.0, currency: "PKR", narration1: "DOCA20260004", narration2: "0004/2026", narration3: "Loan disbursement credit", status: "PENDING", postDate: "2026-12-21", postBy: "maker01", authBy: null, authDate: null },
  { voucherYear: 2026, voucherNo: "1005", tranNo: 1, tranCode: "36036", branchCode: "1001", accountNo: null, glCode: "A01001011000", title: "Financing", amount: -20000.0, currency: "PKR", narration1: "DOCB20260005", narration2: "0005/2026", narration3: "Loan disbursement debit", status: "PENDING", postDate: "2026-12-21", postBy: "maker01", authBy: null, authDate: null },
  { voucherYear: 2026, voucherNo: "1005", tranNo: 2, tranCode: "86036", branchCode: "1001", accountNo: "0081234567001", glCode: null, title: "Kamran Ahmed", amount: 20000.0, currency: "PKR", narration1: "DOCB20260005", narration2: "0005/2026", narration3: "Loan disbursement credit", status: "PENDING", postDate: "2026-12-21", postBy: "maker01", authBy: null, authDate: null },
];

module.exports = {
  BRANCHES,
  USERS,
  INITIAL_SYSTEM_DATES,
  KIBOR_RATES,
  INITIAL_GL_ACCOUNTS,
  INITIAL_CUSTOMERS,
  INITIAL_LOANS,
  INITIAL_LOAN_HISTORY,
  INITIAL_TRANSACTIONS,
};
