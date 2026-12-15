import { ref } from "vue";
import { ElMessageBox } from "element-plus";
import { options } from "@/mixins/alertOption";
import {
  FsmAjax,
  useUseCaseViewManager,
  defineUseCaseLoader,
} from "@teresol-v2/usecase-hoc/utils";
import helper from "@teresol-v2/usecase-hoc/helper";

import MegaSet1002 from "../../MegaSets/MegaSet1002.vue";
import MegaSet1003 from "../../MegaSets/MegaSet1003.vue";
import MegaSet1000 from "../../MegaSets/MegaSet1000.vue";

// UseCase HOC Name
const hocName = "CM_LMT_UC1_AssignLimit";
const LOCAL_FSM_URL = "LOCAL_USECASE";

// Allow frontend-only UseCases to initialize and dispose without a live FSM backend
const originalPostInit = FsmAjax.prototype.postInit;
const originalPostKill = FsmAjax.prototype.postKill;

FsmAjax.prototype.postInit = function (...args) {
  if (this.url === LOCAL_FSM_URL) {
    return Promise.resolve({});
  }
  return originalPostInit.apply(this, args);
};

FsmAjax.prototype.postKill = function (...args) {
  if (this.url === LOCAL_FSM_URL) {
    return Promise.resolve({});
  }
  return originalPostKill.apply(this, args);
};

function hocSetup(props) {
  // UseCase Config
  const hocConfig = {
    fsmUrl: props.fsmUrl || LOCAL_FSM_URL,
    batchRequired: false,
    activityCode: "CMLMT01",
    subActivityCode: "",
  };

  const versionText = process.env.VUE_APP_APPVERSION || "ALHABIB VERSION 2.70.1 (TeReSol)";

  /// MegaSet1002 - Models & Actions (Main Menu) ///
  const ms1002 = {
    MS1002_SET_DATE_BUTTON() {
      console.log("MegaSet1002: Set Date clicked");
    },

    MS1002_CREDIT_MANAGEMENT_BUTTON() {
      activateView("MegaSet1003");
    },

    MS1002_REPORTS_BUTTON() {
      console.log("MegaSet1002: Reports clicked");
    },

    MS1002_SIGNOFF_BUTTON() {
      console.log("MegaSet1002: Signoff clicked");
      close(false);
    },
  };

  /// MegaSet1003 - Models & Actions (Credit Management) ///
  const ms1003 = {
    MS1003_LIMITS_BUTTON() {
      console.log("MegaSet1003: Limits clicked");
    },

    MS1003_ASSIGN_MAINTAIN_BUTTON() {
      ms1000.resetFields();
      activateView("MegaSet1000");
    },

    MS1003_LOANS_BUTTON() {
      console.log("MegaSet1003: Loans clicked");
    },

    MS1003_AUTHORIZATION_BUTTON() {
      console.log("MegaSet1003: Authorization clicked");
    },

    MS1003_MENU_OPTION(payload) {
      console.log("MegaSet1003: Menu option clicked", payload);
    },

    MS1003_BACK_BUTTON() {
      activateView("MegaSet1002");
    },
  };

  /// MegaSet1000 - Models & Actions (Branch & Customer No.) ///
  const ms1000 = {
    branchValue: ref("MULTAN -0001"),
    branchList: ref([
      { value: "MULTAN -0001", option: "MULTAN -0001" },
      { value: "KARACHI -0002", option: "KARACHI -0002" },
      { value: "LAHORE -0003", option: "LAHORE -0003" },
      { value: "ISLAMABAD -0004", option: "ISLAMABAD -0004" },
    ]),
    customerNoValue: ref(""),

    resetFields() {
      ms1000.branchValue.value =
        ms1000.branchList.value.length > 0 ? ms1000.branchList.value[0].value : "";
      ms1000.customerNoValue.value = "";
    },

    MS1000_BRANCH_DROPDOWN_CHANGE(val) {
      ms1000.branchValue.value = val;
    },

    MS1000_ACCOUNT_NO_CHANGE(val) {
      if (ms1000.customerNoValue.value !== val) {
        ms1000.customerNoValue.value = val ?? "";
      }
    },

    MS1000_OK_BUTTON() {
      const digitsOnly = String(ms1000.customerNoValue.value || "").replace(/\D/g, "");
      if (digitsOnly.length < 13) {
        ElMessageBox.alert("Please enter correct account number", "Message", options);
        return;
      }

      console.log("Branch Selected:", ms1000.branchValue.value);
      console.log("Customer No Inputted:", ms1000.customerNoValue.value);
      console.log("MegaSet1000 Form Data:", {
        branch: ms1000.branchValue.value,
        customerNo: ms1000.customerNoValue.value,
      });
      activateView("MegaSet1003");
    },

    MS1000_EXIT_BUTTON() {
      activateView("MegaSet1003");
    },
  };

  /// MegaSet1002 - Config ///
  const megaSet1002Config = ref({
    screenTitle: "Main Menu",
    systemTitle: "BANKING SYSTEM",
    versionText,
    statusDate: "",
    statusUser: "",
    statusHint: "Press SPACE BAR to proceed ...",
    componentProps: {
      SetDateButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Set Date"),
      },
      CreditManagementButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Credit Management"),
      },
      ReportsButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Reports"),
      },
      SignoffButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Signoff"),
      },
    },
  });

  /// MegaSet1003 - Config ///
  const megaSet1003Config = ref({
    screenTitle: "Credit Management",
    systemTitle: "BANKING SYSTEM",
    screenHeading: "CREDIT MANAGEMENT",
    versionText,
    statusDate: "",
    statusUser: "",
    statusHint: "Press SPACE BAR to proceed ...",
    menuOptions: ["Book", "Modify", "Cancel", "Inquiry"],
    componentProps: {
      LimitsButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Limits"),
      },
      LoansButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Loans"),
      },
      AuthorizationButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Authorization"),
      },
      BackButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Back"),
      },
    },
  });

  /// MegaSet1000 - Config ///
  const megaSet1000Config = ref({
    screenTitle: "Credit Management - Parameter - Customer No.",
    versionText,
    statusDate: "",
    statusUser: "",
    statusHint: "Press SPACE BAR to proceed ...",
    componentProps: {
      BranchDropDown: {
        isVisible: ref(true),
        isDisabled: ref(false),
        dropDownLabel: ref("Branch"),
        mandatory: ref(false),
        backgroundColor: ref("white"),
        defaultValue: ms1000.branchValue,
        BranchDropDownList: ms1000.branchList,
      },
      CurrentDatePicker: {
        isVisible: ref(false),
        CurrentDatePickerValue: ref(""),
      },
      NextDatePicker: {
        isVisible: ref(false),
        NextDatePickerValue: ref(""),
      },
      AccountNoTextBox: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Customer No."),
        mandatory: ref(false),
        backgroundColor: ref("white"),
        AccountNoTextBoxValue: ms1000.customerNoValue,
      },
      AcTitleTextBox: {
        isVisible: ref(false),
        AcTitleTextBoxValue: ref(""),
      },
      LoanNumberTextBox: {
        isVisible: ref(false),
        LoanNumberTextBoxValue: ref(""),
      },
      LoanYearTextBox: {
        isVisible: ref(false),
        LoanYearTextBoxValue: ref(""),
      },
      OkButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("OK"),
        nativeType: "button",
      },
      ExitButton: {
        isVisible: ref(true),
        isDisabled: ref(false),
        label: ref("Exit"),
        nativeType: "button",
      },
    },
  });

  /// MegaSet1002 - Handlers ///
  const MegaSet1002Handlers = {
    "SetDateButton-onClick": () => ms1002.MS1002_SET_DATE_BUTTON(),
    "CreditManagementButton-onClick": () => ms1002.MS1002_CREDIT_MANAGEMENT_BUTTON(),
    "ReportsButton-onClick": () => ms1002.MS1002_REPORTS_BUTTON(),
    "SignoffButton-onClick": () => ms1002.MS1002_SIGNOFF_BUTTON(),
  };

  /// MegaSet1003 - Handlers ///
  const MegaSet1003Handlers = {
    "LimitsButton-onClick": () => ms1003.MS1003_LIMITS_BUTTON(),
    "AssignMaintainButton-onClick": () => ms1003.MS1003_ASSIGN_MAINTAIN_BUTTON(),
    "LoansButton-onClick": () => ms1003.MS1003_LOANS_BUTTON(),
    "AuthorizationButton-onClick": () => ms1003.MS1003_AUTHORIZATION_BUTTON(),
    "MenuOption-onClick": (payload) => ms1003.MS1003_MENU_OPTION(payload),
    "BackButton-onClick": () => ms1003.MS1003_BACK_BUTTON(),
  };

  /// MegaSet1000 - Handlers ///
  const MegaSet1000Handlers = {
    "BranchDropDown-onChange": (val) => ms1000.MS1000_BRANCH_DROPDOWN_CHANGE(val),
    "AccountNoTextBox-onChange": (val) => ms1000.MS1000_ACCOUNT_NO_CHANGE(val),
    "AccountNoTextBox-onBlur": (val) => ms1000.MS1000_ACCOUNT_NO_CHANGE(val),
    "AccountNoTextBox-onKeyUp": (val) => ms1000.MS1000_ACCOUNT_NO_CHANGE(val),
    "OkButton-onClick": () => ms1000.MS1000_OK_BUTTON(),
    "ExitButton-onClick": () => ms1000.MS1000_EXIT_BUTTON(),
    onSubmit: () => ms1000.MS1000_OK_BUTTON(),
  };

  // UseCase Views
  const views = [
    {
      name: "MegaSet1002",
      title: megaSet1002Config.value.screenTitle,
      component: MegaSet1002,
      props: { configObj: megaSet1002Config },
      handlers: MegaSet1002Handlers,
    },
    {
      name: "MegaSet1003",
      title: megaSet1003Config.value.screenTitle,
      component: MegaSet1003,
      props: { configObj: megaSet1003Config },
      handlers: MegaSet1003Handlers,
    },
    {
      name: "MegaSet1000",
      title: megaSet1000Config.value.screenTitle,
      component: MegaSet1000,
      props: { configObj: megaSet1000Config },
      handlers: MegaSet1000Handlers,
    },
  ];

  // UseCase View Manager
  const { activateView, close, render } = useUseCaseViewManager(
    hocConfig,
    views,
    onInitialized,
    onError
  );

  function syncFooterStatus(store) {
    const headers = store?.getters?.getHeaders;
    if (!headers) return;

    let formattedDate = "";
    if (headers.loginBranchDate) {
      const dateObj = new Date(headers.loginBranchDate);
      if (!Number.isNaN(dateObj.getTime())) {
        const day = dateObj.toLocaleString("en-us", { weekday: "short" });
        const dd = headers.loginBranchDate.substring(8, 10);
        const mm = headers.loginBranchDate.substring(5, 7);
        const yyyy = headers.loginBranchDate.substring(0, 4);
        formattedDate = `${day} - ${dd}/${mm}/${yyyy}`;
      }
    }

    const userText =
      headers.loginBranch && headers.loginUserId
        ? `${headers.loginBranch} - ${headers.loginUserId}`
        : "";

    [megaSet1002Config, megaSet1003Config, megaSet1000Config].forEach((cfg) => {
      if (formattedDate) cfg.value.statusDate = formattedDate;
      if (userText) cfg.value.statusUser = userText;
    });
  }

  // On UseCase Initialized
  function onInitialized(_data, store) {
    syncFooterStatus(store);
    activateView("MegaSet1002");
  }

  // On UseCase (Initialize / Dispose) Error
  function onError(error, source) {
    helper.alert(error, `${source} - Error`);
  }

  // Return render function
  return render;
}

const UseCaseLoader = defineUseCaseLoader(hocName, hocSetup);
export default UseCaseLoader;
