import { ref } from "vue";
import {
  FsmAjax,
  useUseCaseViewManager,
  defineUseCaseLoader,
} from "@teresol-v2/usecase-hoc/utils";
import helper from "@teresol-v2/usecase-hoc/helper";
import MegaSet1000 from "@teresol-v2/mega-set1000";
import MegaSet1005 from "@teresol-v2/mega-set1005";
import { createLoanDetailsConfig } from "../../config/loanDetailsConfig";

const hocName = "CRM_LN_UC3_CANCEL_LOAN";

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
  const selectedLoan = ref(null);

  const filterConfig = ref({
    screenTitle: "Credit Management - Loan Cancel",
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

  const loanConfig = ref({
    screenTitle: "Credit Management - Loan Cancel",
    componentProps: {},
  });

  async function findLoan() {
    const enteredLoanNo = String(loanNo.value || "").trim();
    const enteredLoanYear = String(loanYear.value || "").trim();
    if (!enteredLoanNo || !enteredLoanYear) {
      await helper.alert("Please enter Loan No. and Year", "Message");
      return;
    }

    try {
      const response = await fsm.post("MS1000_OK_BTN", {
        loanNo: enteredLoanNo,
        loanYear: enteredLoanYear,
      });
      if (!response?.loanData) {
        await helper.alert(response?.errorMessage || "Loan record not found", "Message");
        return;
      }

      selectedLoan.value = response.loanData;
      loanConfig.value = {
        ...loanConfig.value,
        componentProps: createLoanDetailsConfig(response.loanData, {
          showCancelButton: true,
        }),
      };
      activateView("MegaSet1005");
    } catch (error) {
      if (FsmAjax.isFsmError(error)) {
        await helper.alert(error.message.replace(/\n/g, "<br/>"), "Message");
      } else {
        await helper.alert(error, "Error");
      }
    }
  }

  async function cancelLoan() {
    const loan = selectedLoan.value;
    if (!loan) {
      await helper.alert("No loan selected", "Error");
      return;
    }

    try {
      await fsm.post("MS1005_CANCEL_BTN", {
        loanNo: loan.loanNo,
        loanYear: loan.loanYear,
      });
      await helper.alert("Loan cancellation parked for authorization queue", "Message");
      close(false);
    } catch (error) {
      if (FsmAjax.isFsmError(error)) {
        await helper.alert(error.message, "Message");
        selectedLoan.value = null;
        await backToFilter();
      } else {
        await helper.alert(error, "Error");
      }
    }
  }

  async function backToFilter() {
    try {
      await fsm.post("MS1005_BACK_BTN");
      activateView("MegaSet1000");
    } catch (error) {
      if (FsmAjax.isFsmError(error)) {
        await helper.alert(error, "Message");
      } else {
        await helper.alert(error, "Error");
      }
    }
  }

  async function exitUseCase(transition) {
    try {
      await fsm.post(transition);
      close(false);
    } catch (error) {
      if (FsmAjax.isFsmError(error)) {
        await helper.alert(error, "Message");
      } else {
        await helper.alert(error, "Error");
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
        "OkButton-onClick": findLoan,
        "ExitButton-onClick": () => exitUseCase("MS1000_EXIT_BTN"),
      },
    },
    {
      name: "MegaSet1005",
      title: loanConfig.value.screenTitle,
      component: MegaSet1005,
      props: { configObj: loanConfig },
      handlers: {
        "CancelButton-onClick": cancelLoan,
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

export default defineUseCaseLoader(hocName, hocSetup);
