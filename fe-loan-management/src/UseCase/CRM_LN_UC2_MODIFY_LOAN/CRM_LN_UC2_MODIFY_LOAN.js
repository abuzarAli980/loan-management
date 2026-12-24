import { ref } from "vue";
import { useRoute } from "vue-router";
import { useStore } from "vuex";
import {
  FsmAjax,
  useUseCaseViewManager,
  defineUseCaseLoader,
} from "@teresol-v2/usecase-hoc/utils";
import helper from "@teresol-v2/usecase-hoc/helper";

import MegaSet1000 from "@teresol-v2/mega-set1000";
import MegaSet1005 from "@teresol-v2/mega-set1005";
import { getSessionFooter, formatIsoToDisplay } from "../../utilities/sessionFooter";

const hocName = "CRM_LN_UC2_MODIFY_LOAN";

function formatMoney(num) {
  const safe = Number.isFinite(num) ? num : 0;
  return safe.toLocaleString("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
}

function addDaysIso(isoDate, days) {
  if (!isoDate || !days) return isoDate || "";
  const [y, m, d] = isoDate.split("-").map(Number);
  if (!y || !m || !d) return isoDate;
  const dt = new Date(y, m - 1, d);
  dt.setDate(dt.getDate() + Number(days));
  const yy = dt.getFullYear();
  const mm = String(dt.getMonth() + 1).padStart(2, "0");
  const dd = String(dt.getDate()).padStart(2, "0");
  return `${yy}-${mm}-${dd}`;
}

function hocSetup(props) {
  const store = useStore();
  const route = useRoute();

  const hocConfig = {
    fsmUrl: props.fsmUrl,
    batchRequired: false,
    activityCode: "LNMOD",
    subActivityCode: "",
  };

  const fsm = new FsmAjax(hocConfig);

  async function switchScreen(viewName, title) {
    route.meta.title = title;
    await activateView(viewName);
  }

  // --------------------------------------------------------------------------
  // SCREEN 1: MegaSet1000 (SS UTIL 130 Set 4 — CM Loan Modify Filter)
  // --------------------------------------------------------------------------
  const ms1000 = {
    loanNo: ref(""),
    loanYear: ref(""),
    okBtnDisabled: ref(true),

    updateOkButton() {
      ms1000.okBtnDisabled.value =
        ms1000.loanNo.value.trim().length === 0 ||
        ms1000.loanYear.value.trim().length < 4;
    },

    onLoanNoInput(val) {
      ms1000.loanNo.value = String(val ?? "").trim();
      ms1000.updateOkButton();
    },

    onLoanYearInput(val) {
      ms1000.loanYear.value = String(val ?? "").trim();
      ms1000.updateOkButton();
    },

    async onOkClick() {
      try {
        const response = await fsm.post("MS1000_OK_BTN", {
          loanNo: ms1000.loanNo.value,
          loanYear: ms1000.loanYear.value,
        });

        if (response?.mBoolean) {
          await helper.alert(response.errorMessage || "Unable to open loan.", "Message");
          return;
        }

        ms1005.populateFromLoan(response.loanData);
        await switchScreen("MegaSet1005", "Credit Management - Loan Modify");
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          await helper.alert(error, "Message");
        } else {
          await helper.alert(error, "Error");
        }
      }
    },

    async onExitClick() {
      try {
        await fsm.post("MS1000_EXIT_BTN", {});
        close(false);
      } catch (error) {
        await helper.alert(error, "Error");
      }
    },
  };

  // --------------------------------------------------------------------------
  // SCREEN 2: MegaSet1005 (Modify Loan Main Screen — No OD Rate)
  // --------------------------------------------------------------------------
  const ms1005 = {
    // Raw baseline values for recalculation & dirty checking
    rawLoanNo: "",
    rawLoanYear: "",
    rawDealAmount: 0,
    rawApplicableRate: 0,
    grantDateIso: "",
    maturityDateIso: "",
    originalSnapshot: null,

    // Header (section1)
    loanNoYear: ref(""),
    status: ref(""),

    // Disabled display fields
    accountNo: ref(""),
    accountTitle: ref(""),
    accountCurrency: ref("PAKISTANI RUPEES-586"),
    assetGl: ref(""),
    incomeGl: ref(""),
    totalLimit: ref("0.00"),
    limitBalance: ref("0.00"),
    grantDate: ref(""),
    dealAmount: ref("0.00"),
    accrual: ref("0.00"),
    maturityDate: ref(""),
    baseType: ref("FIXED RATE"),
    baseRate: ref("0.00"),
    spreadRate: ref("0.00"),
    applicableRate: ref("0.00"),
    profitAmount: ref("0.00"),
    receivableAmount: ref("0.00"),

    // Editable fields (only these 5 inputs can change)
    docRef1: ref(""),
    docRef2: ref(""),
    docRef3: ref(""),
    remarks: ref(""),
    noOfDays: ref(""),

    modifyBtnDisabled: ref(true),

    populateFromLoan(loan = {}) {
      ms1005.rawLoanNo = loan.loanNo || "";
      ms1005.rawLoanYear = loan.loanYear || "";
      ms1005.rawDealAmount = Number(loan.dealAmount || 0);
      ms1005.rawApplicableRate = Number(loan.applicableRate || 0);
      ms1005.grantDateIso = loan.grantDate || "";
      ms1005.maturityDateIso = loan.maturityDate || "";

      ms1005.loanNoYear.value = `${ms1005.rawLoanNo} / ${ms1005.rawLoanYear}`;
      ms1005.status.value = loan.status || "";

      ms1005.accountNo.value = loan.accountNo || "";
      ms1005.accountTitle.value = loan.accountTitle || "";
      ms1005.accountCurrency.value = loan.accountCurrency || "PAKISTANI RUPEES-586";
      ms1005.assetGl.value = loan.assetGl || "";
      ms1005.incomeGl.value = loan.incomeGl || "";
      ms1005.totalLimit.value = formatMoney(Number(loan.totalLimit || 0));
      ms1005.limitBalance.value = formatMoney(Number(loan.limitBalance || 0));
      ms1005.grantDate.value = formatIsoToDisplay(ms1005.grantDateIso);
      ms1005.dealAmount.value = formatMoney(ms1005.rawDealAmount);
      ms1005.accrual.value = formatMoney(Number(loan.accrual || 0));
      ms1005.maturityDate.value = formatIsoToDisplay(ms1005.maturityDateIso);
      ms1005.baseType.value = loan.baseType || "FIXED RATE";
      ms1005.baseRate.value = Number(loan.baseRate || 0).toFixed(2);
      ms1005.spreadRate.value = Number(loan.spreadRate || 0).toFixed(2);
      ms1005.applicableRate.value = ms1005.rawApplicableRate.toFixed(2);
      ms1005.profitAmount.value = formatMoney(Number(loan.profitAmount || 0));
      ms1005.receivableAmount.value = formatMoney(Number(loan.receivableAmount || 0));

      ms1005.docRef1.value = loan.docRef1 || "";
      ms1005.docRef2.value = loan.docRef2 || "";
      ms1005.docRef3.value = loan.docRef3 || "";
      ms1005.remarks.value = loan.remarks || "";
      ms1005.noOfDays.value = String(loan.noOfDays ?? "");

      // Snapshot original editable fields so Modify enables only on actual change
      ms1005.originalSnapshot = {
        docRef1: ms1005.docRef1.value,
        docRef2: ms1005.docRef2.value,
        docRef3: ms1005.docRef3.value,
        remarks: ms1005.remarks.value,
        noOfDays: ms1005.noOfDays.value,
      };
      ms1005.modifyBtnDisabled.value = true;
    },

    onDocRef1Input(val) {
      ms1005.docRef1.value = String(val ?? "").trim();
      ms1005.updateModifyButton();
    },

    onDocRef2Input(val) {
      ms1005.docRef2.value = String(val ?? "").trim();
      ms1005.updateModifyButton();
    },

    onDocRef3Input(val) {
      ms1005.docRef3.value = String(val ?? "").trim();
      ms1005.updateModifyButton();
    },

    onRemarksInput(val) {
      ms1005.remarks.value = String(val ?? "");
      ms1005.updateModifyButton();
    },

    onNoOfDaysInput(val) {
      ms1005.noOfDays.value = String(val ?? "").trim();
      ms1005.updateModifyButton();
    },

    async onNoOfDaysBlur(val) {
      const cleaned = String(val ?? "").trim();
      ms1005.noOfDays.value = cleaned;
      if (!cleaned) {
        ms1005.updateModifyButton();
        return;
      }

      const days = Number(cleaned);
      if (!Number.isInteger(days) || days <= 0) {
        await helper.alert("No. of Days cannot be 0.", "Message");
        ms1005.noOfDays.value = "";
        ms1005.updateModifyButton();
        return;
      }

      ms1005.maturityDateIso = addDaysIso(ms1005.grantDateIso, days);
      ms1005.maturityDate.value = formatIsoToDisplay(ms1005.maturityDateIso);

      const profit = Number(
        (((ms1005.rawDealAmount * (ms1005.rawApplicableRate / 100)) / 365) * days).toFixed(2)
      );
      const receivable = Number((ms1005.rawDealAmount + profit).toFixed(2));
      ms1005.profitAmount.value = formatMoney(profit);
      ms1005.receivableAmount.value = formatMoney(receivable);

      ms1005.updateModifyButton();
    },

    updateModifyButton() {
      if (!ms1005.originalSnapshot) return;
      const orig = ms1005.originalSnapshot;
      const days = Number(ms1005.noOfDays.value);

      const hasChanged =
        ms1005.docRef1.value !== orig.docRef1 ||
        ms1005.docRef2.value !== orig.docRef2 ||
        ms1005.docRef3.value !== orig.docRef3 ||
        ms1005.remarks.value !== orig.remarks ||
        ms1005.noOfDays.value !== orig.noOfDays;

      const stillValid =
        ms1005.docRef1.value.length > 0 &&
        ms1005.docRef2.value.length > 0 &&
        ms1005.docRef3.value.length > 0 &&
        ms1005.remarks.value.trim().length > 0 &&
        Number.isInteger(days) &&
        days > 0;

      ms1005.modifyBtnDisabled.value = !(hasChanged && stillValid);
    },

    async onModifyClick() {
      try {
        const profitNum = Number(ms1005.profitAmount.value.replace(/,/g, ""));
        const receivableNum = Number(ms1005.receivableAmount.value.replace(/,/g, ""));

        const response = await fsm.post("MS1005_MODIFY_BTN", {
          loanNo: ms1005.rawLoanNo,
          loanYear: ms1005.rawLoanYear,
          changes: {
            docRef1: ms1005.docRef1.value,
            docRef2: ms1005.docRef2.value,
            docRef3: ms1005.docRef3.value,
            remarks: ms1005.remarks.value.trim(),
            noOfDays: Number(ms1005.noOfDays.value),
            maturityDate: ms1005.maturityDateIso,
            profitAmount: profitNum,
            receivableAmount: receivableNum,
          },
        });

        if (response?.mBoolean) {
          await helper.alert(response.errorMessage || "Unable to modify loan.", "Message");
          await ms1005.onBackClick();
          return;
        }

        await helper.alert(
          response?.message ||
            `Modification for Loan ${ms1005.rawLoanNo}/${ms1005.rawLoanYear} parked for Authorization.`,
          "Message"
        );
        close(false); // Routes back to CreditManagement (1003)
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          await helper.alert(error, "Message");
          await ms1005.onBackClick();
        } else {
          await helper.alert(error, "Error");
        }
      }
    },

    async onBackClick() {
      try {
        await fsm.post("MS1005_BACK_BTN", {});
        await switchScreen("MegaSet1000", "Credit Management - Loan Modify");
      } catch (error) {
        await helper.alert(error, "Error");
      }
    },

    async onExitClick() {
      try {
        await fsm.post("MS1005_EXIT_BTN", {});
        close(false);
      } catch (error) {
        await helper.alert(error, "Error");
      }
    },
  };

  // --------------------------------------------------------------------------
  // CONFIG OBJECTS
  // --------------------------------------------------------------------------
  const megaSet1000Config = ref({
    screenTitle: "Credit Management - Loan Modify",
    ...getSessionFooter(store),
    componentProps: {
      BranchDropDown: { isVisible: false, BranchDropDownList: [] },
      CurrentDatePicker: { isVisible: false, CurrentDatePickerValue: "" },
      NextDatePicker: { isVisible: false, NextDatePickerValue: "" },
      AccountNoTextBox: { isVisible: false, AccountNoTextBoxValue: "" },
      AcTitleTextBox: { isVisible: false, AcTitleTextBoxValue: "" },

      LoanNumberTextBox: {
        label: "Loan No.",
        isVisible: true,
        isDisabled: false,
        mandatory: true,
        inputLength: 4,
        dataType: "numeric",
        LoanNumberTextBoxValue: ms1000.loanNo,
      },
      LoanYearTextBox: {
        label: "/",
        isVisible: true,
        isDisabled: false,
        mandatory: true,
        LoanYearTextBoxValue: ms1000.loanYear,
      },
      OkButton: {
        label: "Ok",
        isVisible: true,
        isDisabled: ms1000.okBtnDisabled,
      },
      ExitButton: {
        label: "Exit",
        isVisible: true,
        isDisabled: false,
      },
    },
  });

  const megaSet1005Config = ref({
    screenTitle: "Credit Management - Loan Modify",
    ...getSessionFooter(store),
    componentProps: {
      section1: { isVisible: true },
      section2: { isVisible: true },
      section3: { isVisible: true },
      section4: { isVisible: true },
      section5: { isVisible: true },
      section6: { isVisible: true },
      section7: { isVisible: true },

      LoanNoYearTextBox: { label: "Loan No. and Year", isVisible: true, LoanNoYearTextBoxValue: ms1005.loanNoYear },
      StatusTextBox: { label: "Status", isVisible: true, StatusTextBoxValue: ms1005.status },

      AccountNoTextBox: { label: "A/C No.", isVisible: true, isDisabled: true, AccountNoTextBoxValue: ms1005.accountNo },
      AccountTitleTextBox: { label: "A/C Title", isVisible: true, isDisabled: true, AccountTitleTextBoxValue: ms1005.accountTitle },
      AccountCurrencyTextBox: { label: "A/C Currency", isVisible: true, isDisabled: true, AccountCurrencyTextBoxValue: ms1005.accountCurrency },

      AssetGlTextBox: { label: "Asset GL", isVisible: true, isDisabled: true, AssetGlTextBoxValue: ms1005.assetGl },
      TotalLimitAmountTextBox: { label: "Total Limit Amount", isVisible: true, isDisabled: true, TotalLimitAmountTextBoxValue: ms1005.totalLimit },
      IncomeGlTextBox: { label: "Income GL", isVisible: true, isDisabled: true, IncomeGlTextBoxValue: ms1005.incomeGl },
      LimitBalanceTextBox: { label: "Limit Balance", isVisible: true, isDisabled: true, LimitBalanceTextBoxValue: ms1005.limitBalance },

      GrantDateTextBox: { label: "Grant Date", isVisible: true, isDisabled: true, GrantDateTextBoxValue: ms1005.grantDate },
      DealAmountTextBox: { label: "Deal Amount", isVisible: true, isDisabled: true, DealAmountTextBoxValue: ms1005.dealAmount },
      DocRefPart1TextBox: { label: "Document Ref. No.", isVisible: true, isDisabled: false, DocRefPart1TextBoxValue: ms1005.docRef1 },
      DocRefPart2TextBox: { label: "", isVisible: true, isDisabled: false, DocRefPart2TextBoxValue: ms1005.docRef2 },
      DocRefPart3TextBox: { label: "", isVisible: true, isDisabled: false, DocRefPart3TextBoxValue: ms1005.docRef3 },
      RemarksTextBox: { label: "Remarks", isVisible: true, isDisabled: false, RemarksTextBoxValue: ms1005.remarks },
      AccrualTextBox: { label: "Accrual", isVisible: true, isDisabled: true, AccrualTextBoxValue: ms1005.accrual },

      RepaymentRadioButton: {
        isVisible: true,
        isDisabled: true,
        bottomMargin: 0,
        radioDisplay: "block",
        RepaymentRadioButtonValue: "Lump Sum",
        radioGroup: [{ value: "Lump Sum", label: "Lump Sum", isDisabled: true }],
      },
      TenorRadioButton: {
        isVisible: true,
        isDisabled: true,
        bottomMargin: 0,
        radioDisplay: "block",
        TenorRadioButtonValue: "Days",
        radioGroup: [{ value: "Days", label: "Days", isDisabled: true }],
      },
      NoOfDaysTextBox: { label: "No. of Days", isVisible: true, isDisabled: false, NoOfDaysTextBoxValue: ms1005.noOfDays },
      MaturityDateTextBox: { label: "Mat Dt", isVisible: true, isDisabled: true, MaturityDateTextBoxValue: ms1005.maturityDate },

      BaseDropDown: {
        dropDownLabel: "Base",
        isVisible: true,
        isDisabled: true,
        BaseDropDownValue: ms1005.baseType,
        BaseDropDownList: [
          { value: "FIXED RATE", option: "FIXED RATE" },
          { value: "1 Month KIBOR", option: "1 Month KIBOR" },
          { value: "3 Month KIBOR", option: "3 Month KIBOR" },
          { value: "6 Month KIBOR", option: "6 Month KIBOR" },
        ],
      },
      BaseRateTextBox: { label: "Base Rate", isVisible: true, isDisabled: true, BaseRateTextBoxValue: ms1005.baseRate },
      SpreadRateTextBox: { label: "Spread Rate", isVisible: true, isDisabled: true, SpreadRateTextBoxValue: ms1005.spreadRate },
      ApplicableRateTextBox: { label: "Applicable Rate", isVisible: true, isDisabled: true, ApplicableRateTextBoxValue: ms1005.applicableRate },

      ProfitAmountTextBox: { label: "Profit Amount", isVisible: true, isDisabled: true, ProfitAmountTextBoxValue: ms1005.profitAmount },
      ReceivableAmountTextBox: { label: "Receivable Amt. at mat.", isVisible: true, isDisabled: true, ReceivableAmountTextBoxValue: ms1005.receivableAmount },

      BookButton: { label: "Book", isVisible: false, isDisabled: true },
      ModifyButton: { label: "Modify", isVisible: true, isDisabled: ms1005.modifyBtnDisabled },
      CancelButton: { label: "Cancel", isVisible: false, isDisabled: true },
      BackButton: { label: "Back", isVisible: true, isDisabled: false },
      ExitButton: { label: "Exit", isVisible: true, isDisabled: false },
    },
  });

  // --------------------------------------------------------------------------
  // EVENT HANDLER MAPS
  // --------------------------------------------------------------------------
  const MegaSet1000Handlers = {
    "LoanNumberTextBox-onKeyUp": (val) => ms1000.onLoanNoInput(val),
    "LoanNumberTextBox-onChange": (val) => ms1000.onLoanNoInput(val),
    "LoanNumberTextBox-onBlur": (val) => ms1000.onLoanNoInput(val),
    "LoanYearTextBox-onKeyUp": (val) => ms1000.onLoanYearInput(val),
    "LoanYearTextBox-onChange": (val) => ms1000.onLoanYearInput(val),
    "LoanYearTextBox-onBlur": (val) => ms1000.onLoanYearInput(val),
    "OkButton-onClick": () => ms1000.onOkClick(),
    "ExitButton-onClick": () => ms1000.onExitClick(),
  };

  const MegaSet1005Handlers = {
    "DocRefPart1TextBox-onKeyUp": (val) => ms1005.onDocRef1Input(val),
    "DocRefPart1TextBox-onChange": (val) => ms1005.onDocRef1Input(val),
    "DocRefPart1TextBox-onBlur": (val) => ms1005.onDocRef1Input(val),
    "DocRefPart2TextBox-onKeyUp": (val) => ms1005.onDocRef2Input(val),
    "DocRefPart2TextBox-onChange": (val) => ms1005.onDocRef2Input(val),
    "DocRefPart2TextBox-onBlur": (val) => ms1005.onDocRef2Input(val),
    "DocRefPart3TextBox-onKeyUp": (val) => ms1005.onDocRef3Input(val),
    "DocRefPart3TextBox-onChange": (val) => ms1005.onDocRef3Input(val),
    "DocRefPart3TextBox-onBlur": (val) => ms1005.onDocRef3Input(val),
    "RemarksTextBox-onKeyUp": (val) => ms1005.onRemarksInput(val),
    "RemarksTextBox-onChange": (val) => ms1005.onRemarksInput(val),
    "RemarksTextBox-onBlur": (val) => ms1005.onRemarksInput(val),
    "NoOfDaysTextBox-onKeyUp": (val) => ms1005.onNoOfDaysInput(val),
    "NoOfDaysTextBox-onChange": (val) => ms1005.onNoOfDaysInput(val),
    "NoOfDaysTextBox-onBlur": (val) => ms1005.onNoOfDaysBlur(val),
    "ModifyButton-onClick": () => ms1005.onModifyClick(),
    "BackButton-onClick": () => ms1005.onBackClick(),
    "ExitButton-onClick": () => ms1005.onExitClick(),
  };

  // --------------------------------------------------------------------------
  // VIEW MANAGER
  // --------------------------------------------------------------------------
  const views = [
    {
      name: "MegaSet1000",
      title: megaSet1000Config.value.screenTitle,
      component: MegaSet1000,
      props: { configObj: megaSet1000Config },
      handlers: MegaSet1000Handlers,
    },
    {
      name: "MegaSet1005",
      title: megaSet1005Config.value.screenTitle,
      component: MegaSet1005,
      props: { configObj: megaSet1005Config },
      handlers: MegaSet1005Handlers,
    },
  ];

  const { activateView, close, render } = useUseCaseViewManager(
    hocConfig,
    views,
    onInitialized,
    onError
  );

  async function onInitialized() {
    await switchScreen("MegaSet1000", "Credit Management - Loan Modify");
  }

  function onError(error, source) {
    helper.alert(error, `${source} - Error`);
  }

  return render;
}

const UseCaseLoader = defineUseCaseLoader(hocName, hocSetup);
export default UseCaseLoader;