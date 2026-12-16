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

const hocName = "CRM_LN_UC4_INQUIRE_LOAN";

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
    inquiryConfig.value = {
      ...inquiryConfig.value,
      componentProps: createLoanDetailsConfig(loan),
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

      const loan = response.loanData;
      if (String(loan.authStatus || "").toUpperCase() === "PENDING") {
        await helper.alert(
          `Authorization is Pending against Loan No. ${loan.loanNo || enteredLoanNo}/${loan.loanYear || enteredLoanYear}`,
          "Message"
        );
        return;
      }

      setInquiryData(loan);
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
