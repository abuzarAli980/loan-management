import { ref } from "vue";
import {
  FsmAjax,
  useUseCaseViewManager,
  defineUseCaseLoader,
} from "@teresol-v2/usecase-hoc/utils";
import helper from "@teresol-v2/usecase-hoc/helper";
import MegaSet1000 from "@teresol-v2/mega-set1000";
import MegaSet1005 from "@teresol-v2/mega-set1005";

const hocName = "CRM_LN_UC4_INQUIRE_LOAN";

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

function hocSetup(props) {
  const hocConfig = {
    fsmUrl: props.fsmUrl,
    batchRequired: false,
    activityCode: hocName,
    subActivityCode: "",
  };
  const fsm = new FsmAjax(hocConfig);
  const loanNo = ref("");
  const loanYear = ref(String(new Date().getFullYear()));

  const filterConfig = ref({
    screenTitle: "Credit Management - Loan Inquiry",
    componentProps: {
      LoanNumberTextBox: {
        label: "Loan No.",
        LoanNumberTextBoxValue: loanNo,
        inputLength: 4,
        dataType: "numeric",
        isVisible: true,
        isDisabled: false,
        mandatory: true,
      },
      LoanYearTextBox: {
        label: "/",
        LoanYearTextBoxValue: loanYear,
        inputLength: 4,
        dataType: "numeric",
        isVisible: true,
        isDisabled: false,
        mandatory: true,
      },
      OkButton: { label: "Ok", isVisible: true, isDisabled: false },
      ExitButton: { label: "Exit", isVisible: true, isDisabled: false },
    },
  });

  const inquiryConfig = ref({
    screenTitle: "Credit Management - Loan Inquiry",
    componentProps: {},
  });

  function setInquiryData(loan) {
    const loanNoValue = displayText(loan.loanNo);
    const loanYearValue = displayText(loan.loanYear);
    const baseType = displayText(loan.baseType);
    const tenorType = displayText(loan.tenorType || "Days");
    const repaymentType = displayText(loan.repaymentType || "Lump Sum");

    inquiryConfig.value = {
      ...inquiryConfig.value,
      componentProps: {
        section1: { isVisible: true },
        section2: { isVisible: true },
        section3: { isVisible: true },
        section4: { isVisible: true },
        section5: { isVisible: true },
        section6: { isVisible: true },
        section7: { isVisible: true },
        LoanNoYearTextBox: {
          label: "Loan No. and Year",
          LoanNoYearTextBoxValue: `${loanNoValue} / ${loanYearValue}`,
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
        CancelButton: { label: "Cancel", isDisabled: true, isVisible: false },
        BackButton: { label: "Back", isDisabled: false, isVisible: true },
        ExitButton: { label: "Exit", isDisabled: false, isVisible: true },
      },
    };
  }

  async function inquireLoan() {
    const enteredLoanNo = String(loanNo.value || "").trim();
    const enteredLoanYear = String(loanYear.value || "").trim();
    if (!enteredLoanNo || !enteredLoanYear) {
      helper.alert("Please enter Loan No. and Year", "Message");
      return;
    }

    try {
      const response = await fsm.post("MS1000_OK_BTN", {
        loanNo: enteredLoanNo,
        loanYear: enteredLoanYear,
      });
      if (response?.mBoolean === true || !response?.loanData) {
        helper.alert(response?.errorMessage || "Loan record not found", "Message");
        return;
      }

      setInquiryData(response.loanData);
      activateView("MegaSet1005");
    } catch (error) {
      if (FsmAjax.isFsmError(error)) {
        helper.alert(error, "Message");
      } else {
        helper.alert(error, "Error");
      }
    }
  }

  async function exitUseCase(transition) {
    try {
      await fsm.post(transition);
      close(false);
    } catch (error) {
      if (FsmAjax.isFsmError(error)) {
        helper.alert(error, "Message");
      } else {
        helper.alert(error, "Error");
      }
    }
  }

  async function backToFilter() {
    try {
      await fsm.post("MS1005_BACK_BTN");
      activateView("MegaSet1000");
    } catch (error) {
      if (FsmAjax.isFsmError(error)) {
        helper.alert(error, "Message");
      } else {
        helper.alert(error, "Error");
      }
    }
  }

  const views = [
    {
      name: "MegaSet1000",
      title: filterConfig.value.screenTitle,
      component: MegaSet1000,
      props: { configObj: filterConfig },
      handlers: {
        "LoanNumberTextBox-onChange": (value) => {
          loanNo.value = value;
        },
        "LoanYearTextBox-onChange": (value) => {
          loanYear.value = value;
        },
        "OkButton-onClick": inquireLoan,
        "ExitButton-onClick": () => exitUseCase("MS1000_EXIT_BTN"),
      },
    },
    {
      name: "MegaSet1005",
      title: inquiryConfig.value.screenTitle,
      component: MegaSet1005,
      props: { configObj: inquiryConfig },
      handlers: {
        "BackButton-onClick": backToFilter,
        "ExitButton-onClick": () => exitUseCase("MS1005_EXIT_BTN"),
      },
    },
  ];

  const { activateView, close, render } = useUseCaseViewManager(
    hocConfig,
    views,
    (data) => {
      if (data?.branchDate) {
        loanYear.value = String(data.branchDate).slice(0, 4);
      }
      activateView("MegaSet1000");
    },
    (error, source) => helper.alert(error, `${source} - Error`)
  );

  return render;
}

const CRM_LN_UC4_INQUIRE_LOAN_Loader = defineUseCaseLoader(hocName, hocSetup);
export default CRM_LN_UC4_INQUIRE_LOAN_Loader;
