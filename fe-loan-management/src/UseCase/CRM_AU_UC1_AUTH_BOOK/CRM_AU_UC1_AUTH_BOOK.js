import { ref } from "vue";
import { useStore } from "vuex";
import {
  FsmAjax,
  useUseCaseViewManager,
  defineUseCaseLoader,
} from "@teresol-v2/usecase-hoc/utils";
import helper from "@teresol-v2/usecase-hoc/helper";
import MegaSet1005 from "@teresol-v2/mega-set1005";
import MegaSet1006 from "@teresol-v2/mega-set1006";
import MegaSet1007 from "@teresol-v2/mega-set1007";
import { getSessionFooter } from "../../utilities/sessionFooter";
import { toPendingLoanTableRow } from "../../utilities/loanAuthorization";
import { printPDF } from "../../utilities/printVoucher";

const hocName = "CRM_AU_UC1_AUTH_BOOK";

function formatAmount(value) {
  const number = Number(value || 0);
  return number.toLocaleString("en-US", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
}

function formatDate(isoDate) {
  if (!isoDate) return "";
  const [year, month, day] = String(isoDate).split("-");
  return year && month && day ? `${day}/${month}/${year}` : isoDate;
}

function buildLoanDetailConfig(footer, loan) {
  const loanDetail = loan || {};
  const readOnlyText = (label, value, options = {}) => {
    const { valueProperty, ...props } = options;
    return {
      label,
      isDisabled: true,
      isVisible: true,
      ...props,
      [valueProperty]: value,
    };
  };

  return {
    screenTitle: "Authorize - Loan Inquire",
    ...footer,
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
        isVisible: true,
        LoanNoYearTextBoxValue: `${loanDetail.loanNo || ""} / ${loanDetail.loanYear || ""}`,
      },
      StatusTextBox: {
        label: "Status",
        isVisible: true,
        StatusTextBoxValue: loanDetail.status || "",
      },

      AccountNoTextBox: readOnlyText("A/C No.", loanDetail.accountNo || "", {
        valueProperty: "AccountNoTextBoxValue",
      }),
      AccountTitleTextBox: readOnlyText("A/C Title", loanDetail.accountTitle || "", {
        valueProperty: "AccountTitleTextBoxValue",
      }),
      AccountCurrencyTextBox: readOnlyText("A/C Currency", loanDetail.accountCurrency || "", {
        valueProperty: "AccountCurrencyTextBoxValue",
      }),
      AssetGlTextBox: readOnlyText("Asset GL", loanDetail.assetGl || "", {
        valueProperty: "AssetGlTextBoxValue",
      }),
      TotalLimitAmountTextBox: readOnlyText(
        "Total Limit Amount",
        formatAmount(loanDetail.totalLimit),
        { valueProperty: "TotalLimitAmountTextBoxValue" }
      ),
      IncomeGlTextBox: readOnlyText("Income GL", loanDetail.incomeGl || "", {
        valueProperty: "IncomeGlTextBoxValue",
      }),
      LimitBalanceTextBox: readOnlyText(
        "Limit Balance",
        formatAmount(loanDetail.limitBalance),
        { valueProperty: "LimitBalanceTextBoxValue" }
      ),

      GrantDateTextBox: readOnlyText("Grant Date", formatDate(loanDetail.grantDate), {
        valueProperty: "GrantDateTextBoxValue",
      }),
      DealAmountTextBox: readOnlyText("Deal Amount", formatAmount(loanDetail.dealAmount), {
        valueProperty: "DealAmountTextBoxValue",
        mandatory: false,
      }),
      DocRefPart1TextBox: readOnlyText("Document Ref. No.", loanDetail.docRef1 || "", {
        valueProperty: "DocRefPart1TextBoxValue",
        inputLength: 4,
      }),
      DocRefPart2TextBox: readOnlyText("", loanDetail.docRef2 || "", {
        valueProperty: "DocRefPart2TextBoxValue",
        inputLength: 4,
      }),
      DocRefPart3TextBox: readOnlyText("", loanDetail.docRef3 || "", {
        valueProperty: "DocRefPart3TextBoxValue",
        inputLength: 4,
      }),
      RemarksTextBox: readOnlyText("Remarks", loanDetail.remarks || "", {
        valueProperty: "RemarksTextBoxValue",
        inputLength: 250,
      }),
      AccrualTextBox: readOnlyText("Accrual", formatAmount(loanDetail.accrual), {
        valueProperty: "AccrualTextBoxValue",
      }),

      RepaymentRadioButton: {
        isDisabled: true,
        isVisible: true,
        RepaymentRadioButtonValue: "Lump Sum",
        radioGroup: [{ value: "Lump Sum", label: "Lump Sum", isDisabled: true }],
      },
      TenorRadioButton: {
        isDisabled: true,
        isVisible: true,
        TenorRadioButtonValue: "Days",
        radioGroup: [{ value: "Days", label: "Days", isDisabled: true }],
      },
      NoOfDaysTextBox: readOnlyText("No. of Days", String(loanDetail.noOfDays || ""), {
        valueProperty: "NoOfDaysTextBoxValue",
      }),
      MaturityDateTextBox: readOnlyText("Mat Dt", formatDate(loanDetail.maturityDate), {
        valueProperty: "MaturityDateTextBoxValue",
      }),
      BaseDropDown: {
        dropDownLabel: "Base",
        isDisabled: true,
        isVisible: true,
        BaseDropDownValue: loanDetail.baseType || "",
        BaseDropDownList: loanDetail.baseType
          ? [{ value: loanDetail.baseType, option: loanDetail.baseType }]
          : [],
      },
      BaseRateTextBox: readOnlyText("Base Rate", formatAmount(loanDetail.baseRate), {
        valueProperty: "BaseRateTextBoxValue",
      }),
      SpreadRateTextBox: readOnlyText("Spread Rate", formatAmount(loanDetail.spreadRate), {
        valueProperty: "SpreadRateTextBoxValue",
      }),
      ApplicableRateTextBox: readOnlyText(
        "Applicable Rate",
        formatAmount(loanDetail.applicableRate),
        { valueProperty: "ApplicableRateTextBoxValue" }
      ),
      OdRateTextBox: readOnlyText("OD Rate", formatAmount(loanDetail.odRate), {
        valueProperty: "OdRateTextBoxValue",
      }),
      ProfitAmountTextBox: readOnlyText("Profit Amount", formatAmount(loanDetail.profitAmount), {
        valueProperty: "ProfitAmountTextBoxValue",
      }),
      ReceivableAmountTextBox: readOnlyText(
        "Receivable Amt. at mat.",
        formatAmount(loanDetail.receivableAmount),
        { valueProperty: "ReceivableAmountTextBoxValue" }
      ),

      BookButton: { label: "Book", isDisabled: true, isVisible: false },
      ModifyButton: { label: "Modify", isDisabled: true, isVisible: false },
      CancelButton: { label: "Cancel", isDisabled: true, isVisible: false },
      BackButton: { label: "Back", isDisabled: false, isVisible: true },
      ExitButton: { label: "Exit", isDisabled: true, isVisible: false },
    },
  };
}

function hocSetup(props) {
  const store = useStore();
  const footer = getSessionFooter(store);
  const hocConfig = {
    fsmUrl: props.fsmUrl,
    batchRequired: false,
    activityCode: hocName,
    subActivityCode: "",
  };
  const fsm = new FsmAjax(hocConfig);

  let selectedRow = null;
  let viewedRow = null;
  let voucherLoanReference = {};

  const listConfig = ref({
    screenTitle: "Authorize Book",
    ...footer,
    componentProps: {
      TransactionTableView: {
        isVisible: true,
        tableWidth: 100,
        tableHeight: "220px",
        tableColumns: [
          { prop: "loanNoYear", label: "Loan No./Loan Year", align: "center", columnsWidth: "15" },
          { prop: "ac_title", label: "A/C Title", align: "center", columnsWidth: "25" },
          { prop: "ac_no", label: "A/C No.", align: "center", columnsWidth: "20" },
          { prop: "currency", label: "Currency", align: "center", columnsWidth: "10" },
          { prop: "amount", label: "Amount", align: "center", columnsWidth: "15" },
          { prop: "status", label: "Status", align: "center", columnsWidth: "15" },
        ],
        currentRow: null,
        tableData: [],
      },
      NextButton: { isVisible: false, isDisabled: true, label: "Next" },
      ViewButton: { isVisible: true, isDisabled: true, label: "View" },
      AuthorizeButton: { isVisible: true, isDisabled: true, label: "Authorize" },
      RejectButton: { isVisible: true, isDisabled: true, label: "Reject" },
      ExitButton: { isVisible: true, isDisabled: false, label: "Exit" },
      section1: { isVisible: true },
    },
  });

  const detailConfig = ref(buildLoanDetailConfig(footer, {}));
  const voucherConfig = ref({
    screenTitle: "Authorize Book - Voucher",
    ...footer,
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

  function setSelectedRow(row) {
    if (!row) return;
    if (
      selectedRow &&
      viewedRow &&
      row.loanNo === viewedRow.loanNo &&
      row.loanYear === viewedRow.loanYear
    ) {
      return;
    }
    selectedRow = row;
    viewedRow = null;

    listConfig.value.componentProps.TransactionTableView.currentRow = row;
    listConfig.value.componentProps.ViewButton.isDisabled = false;
    listConfig.value.componentProps.AuthorizeButton.isDisabled = true;
    listConfig.value.componentProps.RejectButton.isDisabled = true;
  }

  function requireSelection() {
    if (selectedRow) return selectedRow;
    helper.alert("Please select a pending loan", "Message");
    return null;
  }

  async function showError(error) {
    if (FsmAjax.isFsmError(error)) {
      await helper.alert(error, "Message");
    } else {
      await helper.alert(error, "Error");
    }
  }

  function resetSelection() {
    selectedRow = null;
    viewedRow = null;
    listConfig.value.componentProps.TransactionTableView.currentRow = null;
    listConfig.value.componentProps.ViewButton.isDisabled = true;
    listConfig.value.componentProps.AuthorizeButton.isDisabled = true;
    listConfig.value.componentProps.RejectButton.isDisabled = true;
  }

  async function decide(approved) {
    const row = requireSelection();
    if (!row) return;
    if (viewedRow !== row) {
      await helper.alert("Please view the selected loan first", "Message");
      return;
    }

    try {
      const response = await fsm.post(
        approved ? "MS1006_AUTHORIZE_BTN" : "MS1006_REJECT_BTN",
        { loanNo: row.loanNo, loanYear: row.loanYear }
      );
      if (response?.mBoolean) {
        await helper.alert(
          response.errorMessage || "Unable to process loan authorization.",
          "Message"
        );
        resetSelection();
        await reinitialize();
        return;
      }

      const tableData =
        listConfig.value.componentProps.TransactionTableView.tableData;
      const index = tableData.findIndex(
        (item) => item.loanNo === row.loanNo && item.loanYear === row.loanYear
      );
      if (index >= 0) tableData.splice(index, 1);

      resetSelection();

      if (approved) {
        voucherLoanReference = {
          loanNo: row.loanNo,
          loanYear: row.loanYear,
        };
        await helper.alert("Loan Approved", "Message");

        if (!Array.isArray(response?.voucherRows) || response.voucherRows.length === 0) {
          await helper.alert(
            "Loan authorized, but voucher details were not returned.",
            "Error"
          );
          close(false);
          return;
        }

        voucherConfig.value.componentProps.ExportVoucherTableView.tableData =
          response.voucherRows;
        await activateView("MegaSet1007");
        return;
      }

      await helper.alert("Loan Rejected", "Message");
    } catch (error) {
      await showError(error);
      if (FsmAjax.isFsmError(error)) {
        resetSelection();
        await reinitialize();
      }
    }
  }

  const MegaSet1007Handlers = {
    "OkButton-onClick": async () => {
      try {
        await fsm.post("MS1007_OK_BTN", {});
        close(false);
      } catch (error) {
        await showError(error);
      }
    },
    "PrintButton-onClick": async () => {
      await printPDF(
        voucherConfig.value.componentProps.ExportVoucherTableView.tableData,
        voucherLoanReference
      );
    },
  };

  const views = [
    {
      name: "MegaSet1006",
      title: "Authorize Book",
      component: MegaSet1006,
      props: { configObj: listConfig },
      handlers: {
        "TransactionTableView-onCurrentRow": setSelectedRow,
        "TransactionTableView-onClickRow": setSelectedRow,
        "TransactionTableView-onDoubleClickRow": async (row) => {
          setSelectedRow(row);
        },
        "ViewButton-onClick": async () => {
          const row = requireSelection();
          if (!row) return;

          try {
            const response = await fsm.post("MS1006_VIEW_BTN", {
              loanNo: row.loanNo,
              loanYear: row.loanYear,
            });
            if (response?.mBoolean || !response?.loanData) {
              await helper.alert(
                response?.errorMessage || "Unable to load loan details.",
                "Message"
              );
              resetSelection();
              await reinitialize();
              return;
            }

            viewedRow = row;
            detailConfig.value = buildLoanDetailConfig(footer, response.loanData);
            await activateView("MegaSet1005");
          } catch (error) {
            await showError(error);
            if (FsmAjax.isFsmError(error)) {
              resetSelection();
              await reinitialize();
            }
          }
        },
        "AuthorizeButton-onClick": () => decide(true),
        "RejectButton-onClick": () => decide(false),
        "ExitButton-onClick": async () => {
          try {
            await fsm.post("MS1006_EXIT_BTN");
            close(false);
          } catch (error) {
            await showError(error);
          }
        },
      },
    },
    {
      name: "MegaSet1005",
      title: "Authorize - Loan Inquire",
      component: MegaSet1005,
      props: { configObj: detailConfig },
      handlers: {
        "BackButton-onClick": async () => {
          try {
            await fsm.post("MS1005_BACK_BTN", {});
            listConfig.value.componentProps.TransactionTableView.currentRow =
              selectedRow;
            const isViewedSelected = Boolean(selectedRow && viewedRow === selectedRow);
            listConfig.value.componentProps.AuthorizeButton.isDisabled =
              !isViewedSelected;
            listConfig.value.componentProps.RejectButton.isDisabled =
              !isViewedSelected;
            await activateView("MegaSet1006");
          } catch (error) {
            await showError(error);
          }
        },
      },
    },
    {
      name: "MegaSet1007",
      title: voucherConfig.value.screenTitle,
      component: MegaSet1007,
      props: { configObj: voucherConfig },
      handlers: MegaSet1007Handlers,
    },
  ];

  const { activateView, close, render, reinitialize } = useUseCaseViewManager(
    hocConfig,
    views,
    (data) => {
      const rows = Array.isArray(data?.transactions) ? data.transactions : [];
      const tableData =
        listConfig.value.componentProps.TransactionTableView.tableData;
      tableData.splice(
        0,
        tableData.length,
        ...rows.map(toPendingLoanTableRow)
      );
      resetSelection();
      activateView("MegaSet1006");
    },
    (error, source) => helper.alert(error, `${source} - Error`)
  );

  return render;
}

export default defineUseCaseLoader(hocName, hocSetup);
