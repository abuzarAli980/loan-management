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
import MegaSet1007 from "@teresol-v2/mega-set1007";
import { getSessionFooter, formatIsoToDisplay } from "../../utilities/sessionFooter";

const hocName = "CRM_LN_UC1_BOOK_LOAN";

const DEFAULT_KIBOR_RATES = {
  "FIXED RATE": "",
  "1 Month KIBOR": "11.25",
  "3 Month KIBOR": "11.50",
  "6 Month KIBOR": "11.75",
};

const RATE_2_2_REGEX = /^\d{1,2}(\.\d{1,2})?$/;

function parseMoney(val) {
  const num = Number(String(val ?? "").replace(/,/g, "").trim());
  return Number.isFinite(num) ? num : 0;
}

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
    activityCode: "LNBOOK",
    subActivityCode: "",
  };

  const fsm = new FsmAjax(hocConfig);
  let kiborRates = { ...DEFAULT_KIBOR_RATES };

  async function switchScreen(viewName, title) {
    route.meta.title = title;
    await activateView(viewName);
  }

    // SCREEN 1: MegaSet1000 (SS UTIL 130 Set 3 — Book Loan Filter)
    // --------------------------------------------------------------------------
    const ms1000 = {
    accountNo: ref(""),
    accountTitle: ref(""),
    okBtnDisabled: ref(true),
    lastFetchedAccNo: "",

    onAccountNoInput(val) {
      const raw = String(val ?? "").trim();
      const digitsOnly = raw.replace(/\D/g, "");
      ms1000.accountNo.value = raw;

      if (digitsOnly.length === 13) {
        ms1000.okBtnDisabled.value = false;
      } else {
        ms1000.okBtnDisabled.value = true;
        ms1000.accountTitle.value = "";
        ms1000.lastFetchedAccNo = "";
      }
    },

    async onAccountNoBlur(val) {
      const raw = String(val ?? "").trim();
      const digitsOnly = raw.replace(/\D/g, "");
      ms1000.accountNo.value = raw;

      if (digitsOnly.length !== 13) {
        ms1000.accountTitle.value = "";
        ms1000.okBtnDisabled.value = true;
        ms1000.lastFetchedAccNo = "";
        return;
      }

      // Skip redundant fetch if user blurred the same 13-digit account again
      if (digitsOnly === ms1000.lastFetchedAccNo && ms1000.accountTitle.value) {
        ms1000.okBtnDisabled.value = false;
        return;
      }

      try {
        const response = await fsm.post("MS1000_ACCOUNT_NO_BLUR", {
          accountNo: digitsOnly,
        });

        if (response?.mBoolean) {
          await helper.alert(response.errorMessage || "Account not found", "Message");
          ms1000.accountTitle.value = "";
          ms1000.okBtnDisabled.value = true;
          ms1000.lastFetchedAccNo = "";
          return;
        }

        ms1000.accountTitle.value = response.accountTitle || "";
        ms1000.lastFetchedAccNo = digitsOnly;
        ms1000.okBtnDisabled.value = false;
      } catch (error) {
        ms1000.accountTitle.value = "";
        ms1000.okBtnDisabled.value = true;
        ms1000.lastFetchedAccNo = "";
        if (FsmAjax.isFsmError(error)) {
          await helper.alert(error, "Message");
        } else {
          await helper.alert(error, "Error");
        }
      }
    },

    async onOkClick() {
      const digitsOnly = ms1000.accountNo.value.replace(/\D/g, "");
      if (digitsOnly.length !== 13) return;

      try {
        const response = await fsm.post("MS1000_OK_BTN", {
          accountNo: digitsOnly,
        });

        if (response?.mBoolean) {
          await helper.alert(response.errorMessage || "No limit Available", "Message");
          ms1000.clearCustomer();
          return;
        }

        ms1005.populateFromCustomer(response.customerData);
        await switchScreen("MegaSet1005", "Credit Management - Book Loan");
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          await helper.alert(error, "Message");
          ms1000.clearCustomer();
        } else {
          await helper.alert(error, "Error");
        }
      }
    },

    clearCustomer() {
      ms1000.accountNo.value = "";
      ms1000.accountTitle.value = "";
      ms1000.okBtnDisabled.value = true;
      ms1000.lastFetchedAccNo = "";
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
  // SCREEN 2: MegaSet1005 (Book Loan Main Screen — No OD Rate)
  // --------------------------------------------------------------------------
  const ms1005 = {
    // Numeric tracking for validations/payloads
    rawLimitBalance: 0,
    grantDateIso: "",
    maturityDateIso: "",

    // Display-only refs
    accountNo: ref(""),
    accountTitle: ref(""),
    accountCurrency: ref("PAKISTANI RUPEES-586"),
    assetGl: ref(""),
    incomeGl: ref(""),
    totalLimit: ref("0.00"),
    limitBalance: ref("0.00"),
    grantDate: ref(""),
    accrual: ref("0.00"),
    maturityDate: ref(""),
    applicableRate: ref("0.00"),
    profitAmount: ref("0.00"),
    receivableAmount: ref("0.00"),

    // Editable mandatory refs
    dealAmount: ref(""),
    docRef1: ref(""),
    docRef2: ref(""),
    docRef3: ref(""),
    remarks: ref(""),
    noOfDays: ref(""),
    baseType: ref("FIXED RATE"),
    baseRate: ref(""),
    spreadRate: ref(""),

    bookBtnDisabled: ref(true),

    populateFromCustomer(c = {}) {
      const total = Number(c.totalLimit || 0);
      const availed = Number(c.availedLimit || 0);
      const balance = c.limitBalance != null ? Number(c.limitBalance) : total - availed;

      ms1005.rawLimitBalance = balance;
      ms1005.grantDateIso = c.grantDate || store.getters.getHeaders.loginBranchDate || "";
      ms1005.maturityDateIso = ms1005.grantDateIso;

      ms1005.accountNo.value = c.accountNo || "";
      ms1005.accountTitle.value = c.accountTitle || "";
      ms1005.accountCurrency.value = c.accountCurrency || "PAKISTANI RUPEES-586";
      ms1005.assetGl.value = c.assetGl || "";
      ms1005.incomeGl.value = c.incomeGl || "";
      ms1005.totalLimit.value = formatMoney(total);
      ms1005.limitBalance.value = formatMoney(balance);
      ms1005.grantDate.value = formatIsoToDisplay(ms1005.grantDateIso);
      ms1005.accrual.value = "0.00";
      ms1005.maturityDate.value = formatIsoToDisplay(ms1005.grantDateIso);

      // Reset editable fields
      ms1005.dealAmount.value = "";
      ms1005.docRef1.value = "";
      ms1005.docRef2.value = "";
      ms1005.docRef3.value = "";
      ms1005.remarks.value = "";
      ms1005.noOfDays.value = "";
      ms1005.baseType.value = "FIXED RATE";
      ms1005.baseRate.value = "";
      ms1005.spreadRate.value = "";
      ms1005.applicableRate.value = "0.00";
      ms1005.profitAmount.value = "0.00";
      ms1005.receivableAmount.value = "0.00";
      ms1005.bookBtnDisabled.value = true;
    },

    onDealAmountInput(val) {
      ms1005.dealAmount.value = String(val ?? "").trim();
      ms1005.recalculateTotals();
      ms1005.updateBookButton();
    },

    async onDealAmountBlur(val) {
      const cleaned = String(val ?? "").trim();
      ms1005.dealAmount.value = cleaned;
      if (!cleaned) {
        ms1005.recalculateTotals();
        ms1005.updateBookButton();
        return;
      }

      const amount = parseMoney(cleaned);
      if (amount <= 0) {
        await helper.alert("Deal Amount must be greater than 0.", "Message");
        ms1005.dealAmount.value = "";
      } else if (amount > ms1005.rawLimitBalance) {
        await helper.alert("Deal Amount cannot exceed Limit Balance.", "Message");
        ms1005.dealAmount.value = "";
      }
      ms1005.recalculateTotals();
      ms1005.updateBookButton();
    },

    onDocRef1Input(val) {
      ms1005.docRef1.value = String(val ?? "").trim();
      ms1005.updateBookButton();
    },

    onDocRef2Input(val) {
      ms1005.docRef2.value = String(val ?? "").trim();
      ms1005.updateBookButton();
    },

    onDocRef3Input(val) {
      ms1005.docRef3.value = String(val ?? "").trim();
      ms1005.updateBookButton();
    },

    onRemarksInput(val) {
      ms1005.remarks.value = String(val ?? "");
      ms1005.updateBookButton();
    },

    onNoOfDaysInput(val) {
      ms1005.noOfDays.value = String(val ?? "").trim();
      ms1005.updateBookButton();
    },

    async onNoOfDaysBlur(val) {
      const cleaned = String(val ?? "").trim();
      ms1005.noOfDays.value = cleaned;
      if (!cleaned) {
        ms1005.maturityDateIso = ms1005.grantDateIso;
        ms1005.maturityDate.value = formatIsoToDisplay(ms1005.grantDateIso);
        ms1005.recalculateTotals();
        ms1005.updateBookButton();
        return;
      }

      const days = Number(cleaned);
      if (!Number.isInteger(days) || days <= 0) {
        await helper.alert("No. of Days cannot be 0.", "Message");
        ms1005.noOfDays.value = "";
        ms1005.maturityDateIso = ms1005.grantDateIso;
        ms1005.maturityDate.value = formatIsoToDisplay(ms1005.grantDateIso);
        ms1005.recalculateTotals();
        ms1005.updateBookButton();
        return;
      }

      ms1005.maturityDateIso = addDaysIso(ms1005.grantDateIso, days);
      ms1005.maturityDate.value = formatIsoToDisplay(ms1005.maturityDateIso);
      ms1005.recalculateTotals();
      ms1005.updateBookButton();
    },

    onBaseChange(val) {
      ms1005.baseType.value = val;
      if (val && val !== "FIXED RATE" && kiborRates[val] != null) {
        ms1005.baseRate.value = String(kiborRates[val]);
      } else if (val === "FIXED RATE") {
        ms1005.baseRate.value = "";
      }
      ms1005.recalculateTotals();
      ms1005.updateBookButton();
    },

    onBaseRateInput(val) {
      ms1005.baseRate.value = String(val ?? "").trim();
      ms1005.recalculateTotals();
      ms1005.updateBookButton();
    },

    async onBaseRateBlur(val) {
      await ms1005.validateRateField(val, ms1005.baseRate, "Base Rate");
    },

    onSpreadRateInput(val) {
      ms1005.spreadRate.value = String(val ?? "").trim();
      ms1005.recalculateTotals();
      ms1005.updateBookButton();
    },

    async onSpreadRateBlur(val) {
      await ms1005.validateRateField(val, ms1005.spreadRate, "Spread Rate");
    },

    async validateRateField(rawVal, targetRef, label) {
      const cleaned = String(rawVal ?? "").trim();
      targetRef.value = cleaned;
      if (!cleaned) {
        ms1005.recalculateTotals();
        ms1005.updateBookButton();
        return;
      }

      if (!RATE_2_2_REGEX.test(cleaned)) {
        await helper.alert(
          `${label} must be up to 2 numeric digits and 2 decimals (XX.XX).`,
          "Message"
        );
        targetRef.value = "";
      } else {
        targetRef.value = Number(cleaned).toFixed(2);
      }

      ms1005.recalculateTotals();
      ms1005.updateBookButton();
    },

    recalculateTotals() {
      const base = Number(ms1005.baseRate.value) || 0;
      const spread = Number(ms1005.spreadRate.value) || 0;
      const applicable = Number((base + spread).toFixed(2));
      ms1005.applicableRate.value = applicable.toFixed(2);

      const amount = parseMoney(ms1005.dealAmount.value);
      const days = Number(ms1005.noOfDays.value) || 0;

      if (amount > 0 && days > 0 && applicable >= 0) {
        const profit = Number((((amount * (applicable / 100)) / 365) * days).toFixed(2));
        const receivable = Number((amount + profit).toFixed(2));
        ms1005.profitAmount.value = formatMoney(profit);
        ms1005.receivableAmount.value = formatMoney(receivable);
      } else {
        ms1005.profitAmount.value = "0.00";
        ms1005.receivableAmount.value = amount > 0 ? formatMoney(amount) : "0.00";
      }
    },

    updateBookButton() {
      const amount = parseMoney(ms1005.dealAmount.value);
      const days = Number(ms1005.noOfDays.value);

      const isValid =
        amount > 0 &&
        amount <= ms1005.rawLimitBalance &&
        ms1005.docRef1.value.length > 0 &&
        ms1005.docRef2.value.length > 0 &&
        ms1005.docRef3.value.length > 0 &&
        ms1005.remarks.value.trim().length > 0 &&
        Number.isInteger(days) &&
        days > 0 &&
        Boolean(ms1005.baseType.value) &&
        RATE_2_2_REGEX.test(ms1005.baseRate.value) &&
        RATE_2_2_REGEX.test(ms1005.spreadRate.value);

      ms1005.bookBtnDisabled.value = !isValid;
    },

    async onBookClick() {
      try {
        const response = await fsm.post("MS1005_BOOK_BTN", {
          accountNo: ms1005.accountNo.value,
          accountTitle: ms1005.accountTitle.value,
          dealAmount: parseMoney(ms1005.dealAmount.value),
          docRef1: ms1005.docRef1.value,
          docRef2: ms1005.docRef2.value,
          docRef3: ms1005.docRef3.value,
          remarks: ms1005.remarks.value.trim(),
          noOfDays: Number(ms1005.noOfDays.value),
          maturityDate: ms1005.maturityDateIso,
          baseType: ms1005.baseType.value,
          baseRate: Number(ms1005.baseRate.value),
          spreadRate: Number(ms1005.spreadRate.value),
          applicableRate: Number(ms1005.applicableRate.value),
          profitAmount: parseMoney(ms1005.profitAmount.value),
          receivableAmount: parseMoney(ms1005.receivableAmount.value),
        });

        if (response?.mBoolean) {
          await helper.alert(response.errorMessage || "Unable to book loan.", "Message");
          return;
        }

        // Populate MegaSet1007 rows BEFORE activating view (shallow reactive spread in 1007)
        await helper.alert(
        `Loan ${ms1007.generatedLoanRef.value} has been parked for Authorization.`,
        "Message"
        );
        close(false);
        // ms1007.setVoucherData(response);
        // await switchScreen("MegaSet1007", "Book Loan - Voucher");
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          await helper.alert(error, "Message");
        } else {
          await helper.alert(error, "Error");
        }
      }
    },

    async onBackClick() {
      try {
        await fsm.post("MS1005_BACK_BTN", {});
        await switchScreen("MegaSet1000", "Credit Management - Book Loan");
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
  // SCREEN 3: MegaSet1007 (Voucher Screen)
  // --------------------------------------------------------------------------
  const ms1007 = {
    generatedLoanRef: ref(""),

    setVoucherData(response = {}) {
      ms1007.generatedLoanRef.value = `${response.loanNo || "0000"}/${response.loanYear || ""}`;
      megaSet1007Config.value.componentProps.ExportVoucherTableView.tableData =
        response.voucherRows || [];
    },

    async onOkClick() {
      await helper.alert(
        `Loan ${ms1007.generatedLoanRef.value} has been parked for Authorization.`,
        "Message"
      );
      try {
        await fsm.post("MS1007_OK_BTN", {});
      } catch (error) {
        // ignore exit error
      }
      close(false); // Routes back to CreditManagement (1003)
    },

    async onPrintClick() {
      // Stays on 1007 until user clicks OK
      await helper.alert(
        `Voucher printed successfully.`,
        "Message"
      );
    },
  };

  // --------------------------------------------------------------------------
  // CONFIG OBJECTS
  // --------------------------------------------------------------------------
  const megaSet1000Config = ref({
    screenTitle: "Credit Management - Book Loan",
    ...getSessionFooter(store),
    componentProps: {
      BranchDropDown: { isVisible: false, BranchDropDownList: [] },
      CurrentDatePicker: { isVisible: false, CurrentDatePickerValue: "" },
      NextDatePicker: { isVisible: false, NextDatePickerValue: "" },
      LoanNumberTextBox: { isVisible: false, LoanNumberTextBoxValue: "" },
      LoanYearTextBox: { isVisible: false, LoanYearTextBoxValue: "" },

      AccountNoTextBox: {
        label: "Customer A/c No",
        isVisible: true,
        isDisabled: false,
        mandatory: true,
        AccountNoTextBoxValue: ms1000.accountNo,
      },
      AcTitleTextBox: {
        label: "A/C Title",
        isVisible: true,
        isDisabled: true,
        AcTitleTextBoxValue: ms1000.accountTitle,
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
    screenTitle: "Credit Management - Book Loan",
    ...getSessionFooter(store),
    componentProps: {
      section1: { isVisible: false },
      section2: { isVisible: true },
      section3: { isVisible: true },
      section4: { isVisible: true },
      section5: { isVisible: true },
      section6: { isVisible: true },
      section7: { isVisible: true },

      LoanNoYearTextBox: { label: "Loan No. and Year", isVisible: false, LoanNoYearTextBoxValue: "" },
      StatusTextBox: { label: "Status", isVisible: false, StatusTextBoxValue: "" },

      AccountNoTextBox: { label: "A/C No.", isVisible: true, isDisabled: true, AccountNoTextBoxValue: ms1005.accountNo },
      AccountTitleTextBox: { label: "A/C Title", isVisible: true, isDisabled: true, AccountTitleTextBoxValue: ms1005.accountTitle },
      AccountCurrencyTextBox: { label: "A/C Currency", isVisible: true, isDisabled: true, AccountCurrencyTextBoxValue: ms1005.accountCurrency },

      AssetGlTextBox: { label: "Asset GL", isVisible: true, isDisabled: true, AssetGlTextBoxValue: ms1005.assetGl },
      TotalLimitAmountTextBox: { label: "Total Limit Amount", isVisible: true, isDisabled: true, TotalLimitAmountTextBoxValue: ms1005.totalLimit },
      IncomeGlTextBox: { label: "Income GL", isVisible: true, isDisabled: true, IncomeGlTextBoxValue: ms1005.incomeGl },
      LimitBalanceTextBox: { label: "Limit Balance", isVisible: true, isDisabled: true, LimitBalanceTextBoxValue: ms1005.limitBalance },

      GrantDateTextBox: { label: "Grant Date", isVisible: true, isDisabled: true, GrantDateTextBoxValue: ms1005.grantDate },
      DealAmountTextBox: {
        label: "Deal Amount",
        isVisible: true,
        isDisabled: false,
        mandatory: true,
        placeholder: "0.00",
        DealAmountTextBoxValue: ms1005.dealAmount,
      },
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
        isDisabled: false,
        mandatory: true,
        BaseDropDownValue: ms1005.baseType,
        BaseDropDownList: [
          { value: "FIXED RATE", option: "FIXED RATE" },
          { value: "1 Month KIBOR", option: "1 Month KIBOR" },
          { value: "3 Month KIBOR", option: "3 Month KIBOR" },
          { value: "6 Month KIBOR", option: "6 Month KIBOR" },
        ],
      },
      BaseRateTextBox: { label: "Base Rate", isVisible: true, isDisabled: false, BaseRateTextBoxValue: ms1005.baseRate },
      SpreadRateTextBox: { label: "Spread Rate", isVisible: true, isDisabled: false, SpreadRateTextBoxValue: ms1005.spreadRate },
      ApplicableRateTextBox: { label: "Applicable Rate", isVisible: true, isDisabled: true, ApplicableRateTextBoxValue: ms1005.applicableRate },

      ProfitAmountTextBox: { label: "Profit Amount", isVisible: true, isDisabled: true, ProfitAmountTextBoxValue: ms1005.profitAmount },
      ReceivableAmountTextBox: { label: "Receivable Amt. at mat.", isVisible: true, isDisabled: true, ReceivableAmountTextBoxValue: ms1005.receivableAmount },

      BookButton: { label: "Book", isVisible: true, isDisabled: ms1005.bookBtnDisabled },
      ModifyButton: { label: "Modify", isVisible: false, isDisabled: true },
      CancelButton: { label: "Cancel", isVisible: false, isDisabled: true },
      BackButton: { label: "Back", isVisible: true, isDisabled: false },
      ExitButton: { label: "Exit", isVisible: true, isDisabled: false },
    },
  });

  const megaSet1007Config = ref({
    screenTitle: "Book Loan - Voucher",
    ...getSessionFooter(store),
    componentProps: {
      section1: { isVisible: true },
      ExportVoucherTableView: {
        isVisible: true,
        isDisabled: false,
        tableWidth: 250,
        tableHeight: "350px",
        tableData: [],
        tableColumns: [
          { prop: "transaction_code", label: "Transaction Code", align: "center", columnsWidth: "10" },
          { prop: "voucher_no", label: "Voucher No.", align: "center", columnsWidth: "10" },
          { prop: "transaction_no", label: "Transaction No.", align: "center", columnsWidth: "10" },
          { prop: "account_no", label: "Account No.", align: "center", columnsWidth: "10" },
          { prop: "account_title", label: "Account Title", align: "center", columnsWidth: "10" },
          { prop: "currency", label: "Currency", align: "center", columnsWidth: "10" },
          { prop: "debit_amount", label: "Debit Amount", align: "center", columnsWidth: "10" },
          { prop: "credit_amount", label: "Credit Amount", align: "center", columnsWidth: "10" },
        ],
      },
      OkButton: { label: "Ok", isVisible: true, isDisabled: false, nativeType: "button" },
      PrintButton: { label: "Print", isVisible: true, isDisabled: false, nativeType: "button" },
    },
  });

  // --------------------------------------------------------------------------
  // EVENT HANDLER MAPS
  // --------------------------------------------------------------------------
  const MegaSet1000Handlers = {
    "AccountNoTextBox-onKeyUp": (val) => ms1000.onAccountNoInput(val),
    "AccountNoTextBox-onChange": (val) => ms1000.onAccountNoInput(val),
    "AccountNoTextBox-onBlur": (val) => ms1000.onAccountNoBlur(val),
    "OkButton-onClick": () => ms1000.onOkClick(),
    "ExitButton-onClick": () => ms1000.onExitClick(),
  };

  const MegaSet1005Handlers = {
    "DealAmountTextBox-onKeyUp": (val) => ms1005.onDealAmountInput(val),
    "DealAmountTextBox-onChange": (val) => ms1005.onDealAmountInput(val),
    "DealAmountTextBox-onBlur": (val) => ms1005.onDealAmountBlur(val),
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
    "BaseDropDown-onChange": (val) => ms1005.onBaseChange(val),
    "BaseRateTextBox-onKeyUp": (val) => ms1005.onBaseRateInput(val),
    "BaseRateTextBox-onChange": (val) => ms1005.onBaseRateInput(val),
    "BaseRateTextBox-onBlur": (val) => ms1005.onBaseRateBlur(val),
    "SpreadRateTextBox-onKeyUp": (val) => ms1005.onSpreadRateInput(val),
    "SpreadRateTextBox-onChange": (val) => ms1005.onSpreadRateInput(val),
    "SpreadRateTextBox-onBlur": (val) => ms1005.onSpreadRateBlur(val),
    "BookButton-onClick": () => ms1005.onBookClick(),
    "BackButton-onClick": () => ms1005.onBackClick(),
    "ExitButton-onClick": () => ms1005.onExitClick(),
  };

  const MegaSet1007Handlers = {
    "OkButton-onClick": () => ms1007.onOkClick(),
    "PrintButton-onClick": () => ms1007.onPrintClick(),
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
    {
      name: "MegaSet1007",
      title: megaSet1007Config.value.screenTitle,
      component: MegaSet1007,
      props: { configObj: megaSet1007Config },
      handlers: MegaSet1007Handlers,
    },
  ];

  const { activateView, close, render } = useUseCaseViewManager(
    hocConfig,
    views,
    onInitialized,
    onError
  );

  async function onInitialized(data) {
    if (data?.kiborRates) {
      kiborRates = { ...DEFAULT_KIBOR_RATES, ...data.kiborRates };
    }
    await switchScreen("MegaSet1000", "Credit Management - Book Loan");
  }

  function onError(error, source) {
    helper.alert(error, `${source} - Error`);
  }

  return render;
}

const UseCaseLoader = defineUseCaseLoader(hocName, hocSetup);
export default UseCaseLoader;