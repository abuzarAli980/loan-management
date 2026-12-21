function formatAmount(value) {
  if (value === null || value === undefined || value === "") return "";

  const number = Number(String(value).replace(/,/g, ""));
  if (!Number.isFinite(number)) return String(value);

  return number.toLocaleString("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
}

export function toPendingLoanTableRow(row) {
  const loan = row.loanData || {};
  const loanNo = row.loanNo || loan.loanNo || "";
  const loanYear = row.loanYear || loan.loanYear || "";
  const action = String(row.pendingAction || loan.pendingAction || "").toLowerCase();

  return {
    ...row,
    loanNoYear:
      row.loanNoYear || [loanNo, loanYear].filter(Boolean).join(" / "),
    ac_title: row.ac_title || row.accountTitle || loan.accountTitle || "",
    ac_no: row.ac_no || row.accountNo || loan.accountNo || "",
    currency:
      row.currency ||
      loan.currency ||
      loan.currencyCode ||
      loan.accountCurrency ||
      "",
    status: action
      ? `Pending ${action.charAt(0).toUpperCase()}${action.slice(1)}`
      : "",
    amount: formatAmount(row.amount ?? row.dealAmount ?? loan.dealAmount),
  };
}