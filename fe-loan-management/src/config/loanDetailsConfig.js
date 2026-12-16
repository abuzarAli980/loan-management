function displayText(value) {
  return value == null ? "" : String(value);
}

function displayAmount(value) {
  if (value == null || value === "") return "";
  const amount = Number(String(value).replace(/,/g, ""));
  return Number.isFinite(amount)
    ? amount.toLocaleString("en-PK", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
      })
    : String(value);
}

function displayRate(value) {
  if (value == null || value === "") return "";
  const rate = Number(value);
  return Number.isFinite(rate) ? rate.toFixed(2) : String(value);
}

function displayDate(value) {
  if (!value) return "";
  const date = String(value);
  const isoDate = date.match(/^(\d{4})-(\d{2})-(\d{2})$/);
  return isoDate ? `${isoDate[3]}/${isoDate[2]}/${isoDate[1]}` : date;
}

function readOnlyField(label, value, valueKey) {
  return {
    label,
    isDisabled: true,
    isVisible: true,
    [valueKey]: value,
  };
}

export function createLoanDetailsConfig(loan, { showCancelButton = false } = {}) {
  const loanNo = displayText(loan.loanNo);
  const loanYear = displayText(loan.loanYear);
  const baseType = displayText(loan.baseType);
  const tenorType = displayText(loan.tenorType || "Days");
  const repaymentType = displayText(loan.repaymentType || "Lump Sum");

  return {
    section1: { isVisible: true },
    section2: { isVisible: true },
    section3: { isVisible: true },
    section4: { isVisible: true },
    section5: { isVisible: true },
    section6: { isVisible: true },
    section7: { isVisible: true },
    LoanNoYearTextBox: {
      label: "Loan No. and Year",
      LoanNoYearTextBoxValue: `${loanNo} / ${loanYear}`,
      isVisible: true,
    },
    StatusTextBox: {
      label: "Status",
      StatusTextBoxValue: displayText(loan.status),
      isVisible: true,
    },
    AccountNoTextBox: readOnlyField("A/C No.", loan.accountNo, "AccountNoTextBoxValue"),
    AccountTitleTextBox: readOnlyField("A/C Title", loan.accountTitle, "AccountTitleTextBoxValue"),
    AccountCurrencyTextBox: readOnlyField("A/C Currency", loan.accountCurrency, "AccountCurrencyTextBoxValue"),
    AssetGlTextBox: readOnlyField("Asset GL", loan.assetGl, "AssetGlTextBoxValue"),
    TotalLimitAmountTextBox: readOnlyField("Total Limit Amount", displayAmount(loan.totalLimit), "TotalLimitAmountTextBoxValue"),
    IncomeGlTextBox: readOnlyField("Income GL", loan.incomeGl, "IncomeGlTextBoxValue"),
    LimitBalanceTextBox: readOnlyField("Limit Balance", displayAmount(loan.limitBalance), "LimitBalanceTextBoxValue"),
    GrantDateTextBox: readOnlyField("Grant Date", displayDate(loan.grantDate), "GrantDateTextBoxValue"),
    DealAmountTextBox: readOnlyField("Deal Amount", displayAmount(loan.dealAmount), "DealAmountTextBoxValue"),
    DocRefPart1TextBox: readOnlyField("Document Ref. No.", loan.docRef1, "DocRefPart1TextBoxValue"),
    DocRefPart2TextBox: readOnlyField("", loan.docRef2, "DocRefPart2TextBoxValue"),
    DocRefPart3TextBox: readOnlyField("", loan.docRef3, "DocRefPart3TextBoxValue"),
    RemarksTextBox: readOnlyField("Remarks", loan.remarks, "RemarksTextBoxValue"),
    AccrualTextBox: readOnlyField("Accrual", displayAmount(loan.accrual), "AccrualTextBoxValue"),
    RepaymentRadioButton: {
      isDisabled: true,
      isVisible: true,
      RepaymentRadioButtonValue: repaymentType,
      radioGroup: [{ value: repaymentType, label: repaymentType, isDisabled: true }],
    },
    TenorRadioButton: {
      isDisabled: true,
      isVisible: true,
      TenorRadioButtonValue: tenorType,
      radioGroup: [{ value: tenorType, label: tenorType, isDisabled: true }],
    },
    NoOfDaysTextBox: readOnlyField("No. of Days", loan.noOfDays, "NoOfDaysTextBoxValue"),
    MaturityDateTextBox: readOnlyField("Mat Dt", displayDate(loan.maturityDate), "MaturityDateTextBoxValue"),
    BaseDropDown: {
      dropDownLabel: "Base",
      isDisabled: true,
      isVisible: true,
      BaseDropDownValue: baseType,
      BaseDropDownList: [
        { value: "FIXED RATE", option: "FIXED RATE" },
        { value: "1 Month KIBOR", option: "1 Month KIBOR" },
        { value: "3 Month KIBOR", option: "3 Month KIBOR" },
        { value: "6 Month KIBOR", option: "6 Month KIBOR" },
      ],
    },
    BaseRateTextBox: readOnlyField("Base Rate", displayRate(loan.baseRate), "BaseRateTextBoxValue"),
    SpreadRateTextBox: readOnlyField("Spread Rate", displayRate(loan.spreadRate), "SpreadRateTextBoxValue"),
    ApplicableRateTextBox: readOnlyField("Applicable Rate", displayRate(loan.applicableRate), "ApplicableRateTextBoxValue"),
    ProfitAmountTextBox: readOnlyField("Profit Amount", displayAmount(loan.profitAmount), "ProfitAmountTextBoxValue"),
    ReceivableAmountTextBox: readOnlyField("Receivable Amt. at mat.", displayAmount(loan.receivableAmount), "ReceivableAmountTextBoxValue"),
    BookButton: { label: "Book", isDisabled: true, isVisible: false },
    ModifyButton: { label: "Modify", isDisabled: true, isVisible: false },
    CancelButton: {
      label: "Cancel",
      isDisabled: !showCancelButton,
      isVisible: showCancelButton,
    },
    BackButton: { label: "Back", isDisabled: false, isVisible: true },
    ExitButton: { label: "Exit", isDisabled: false, isVisible: true },
  };
}
