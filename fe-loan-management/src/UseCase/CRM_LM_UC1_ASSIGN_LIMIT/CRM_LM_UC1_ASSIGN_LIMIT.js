import { ref, nextTick } from "vue";
import { useStore } from "vuex";
import {
  FsmAjax,
  useUseCaseViewManager,
  defineUseCaseLoader,
} from "@teresol-v2/usecase-hoc/utils";
import helper from "@teresol-v2/usecase-hoc/helper";
import MegaSet1000 from "@teresol-v2/mega-set1000";
import { getSessionFooter } from "../../utilities/sessionFooter";

const hocName = "CRM_LM_UC1_ASSIGN_LIMIT";

const CUSTOMER_NUMBER_DIGITS = 6;

// Unwrap whatever the UI component emits (raw value, {value}, or DOM event)
function unwrap(val) {
  if (val && typeof val === "object") {
    if ("value" in val) return val.value;
    if (val.target && "value" in val.target) return val.target.value;
  }
  return val;
}

// Best-effort text of an FSM error, whatever shape FsmAjax throws
function errorText(error) {
  if (typeof error === "string") return error;
  return String(error?.errorMessage ?? error?.message ?? "");
}

function customerDigits(value) {
  return String(value ?? "").replace(/-/g, "").trim();
}

function formatLimit(value) {
  return Number(value).toFixed(2);
}

function parseLimit(value) {
  const normalized = String(unwrap(value) ?? "").replace(/,/g, "").trim();
  if (!/^\d{1,12}(\.\d{1,2})?$/.test(normalized)) return null;

  const amount = Number(normalized);
  return Number.isFinite(amount) ? amount : null;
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

  // MegaSet1000 is shared between several screens. Only Branch, Customer No,
  // Limit, Add, and Back are shown here.
  const config = ref({
    screenTitle: "Credit Management - Parameter - Customer No.",
    ...footer,
    componentProps: {
      BranchDropDown: {
        dropDownLabel: "Branch",
        isVisible: true,
        isDisabled: true,
        defaultValue: "",
        BranchDropDownValue: "",
        BranchDropDownList: [],
      },
      CustomerNoTextBox: {
        label: "Customer No.",
        dataType: "alphaNumeric",
        inputLength: 30,
        textColor: "black",
        labelColor: "black",
        labelFontWeight: "",
        mandatory: false,
        backgroundColor: "white",
        textAlignment: "left",
        CustomerNoTextBoxValue: "",
        isDisabled: false,
        isVisible: true,
      },
      LimitTextBox: {
        label: "Limit",
        isVisible: true,
        isDisabled: false,
        mandatory: false,
        inputLength: 15,
        dataType: "numericDecimal",
        LimitTextBoxValue: "",
      },
      OkButton: { label: "Add", isVisible: true, isDisabled: false },
      ExitButton: { label: "Back", isVisible: true, isDisabled: false },
    },
  });

  const cp = () => config.value.componentProps;

  let customerNo = "";
  let loadedCustomerNo = "";
  let limitAmount = "";
  let lookupPromise = null;
  let lookupPromiseCustomerNo = "";

  async function showError(error) {
    if (FsmAjax.isFsmError(error)) {
      await helper.alert(error, "Message");
    } else {
      await helper.alert(error, "Error");
    }
  }

  function setBranch(value) {
    cp().BranchDropDown.BranchDropDownValue = value;
    cp().BranchDropDown.defaultValue = value;
  }

  function setCustomerNo(value) {
    customerNo = String(unwrap(value) ?? "");
    if (loadedCustomerNo && customerDigits(customerNo) !== loadedCustomerNo) {
      loadedCustomerNo = "";
      limitAmount = "";
      cp().LimitTextBox.LimitTextBoxValue = "";
    }
  }

  function setLimit(value) {
    limitAmount = String(unwrap(value) ?? "");
    cp().LimitTextBox.LimitTextBoxValue = limitAmount;
  }

  async function lookupCustomerLimit() {
    const digits = customerDigits(customerNo);
    if (!/^\d{6}$/.test(digits)) {
      await helper.alert("Please enter correct customer number", "Message");
      return false;
    }
    if (loadedCustomerNo === digits) return true;
    if (lookupPromise && lookupPromiseCustomerNo === digits) {
      return lookupPromise;
    }

    lookupPromiseCustomerNo = digits;
    lookupPromise = (async () => {
      try {
        const res = await fsm.post("MS1000_OK_BTN", {
          branch: cp().BranchDropDown.BranchDropDownValue,
          customerNo: digits,
        });
        const customer = res?.customerData ?? res;
        const totalLimit = parseLimit(customer?.totalLimit);

        if (!customer || totalLimit === null) {
          await helper.alert("Customer limit was not returned", "Error");
          return false;
        }
        if (customerDigits(customerNo) !== digits) return false;

        loadedCustomerNo = digits;
        limitAmount = formatLimit(totalLimit);
        cp().LimitTextBox.LimitTextBoxValue = limitAmount;
        return true;
      } catch (error) {
        if (customerDigits(customerNo) !== digits) return false;
        if (/not found/i.test(errorText(error))) {
          await helper.alert(
            "Please enter correct customer number",
            "Message"
          );
        } else {
          await showError(error);
        }
        return false;
      }
    })();

    const activeLookup = lookupPromise;
    try {
      return await activeLookup;
    } finally {
      if (lookupPromise === activeLookup) {
        lookupPromise = null;
        lookupPromiseCustomerNo = "";
      }
    }
  }

  async function addLimit() {
    const digits = customerDigits(customerNo);
    if (!/^\d{6}$/.test(digits)) {
      await helper.alert("Please enter correct customer number", "Message");
      return;
    }

    if (!(await lookupCustomerLimit())) return;

    const totalLimit = parseLimit(limitAmount);
    if (totalLimit === null) {
      await helper.alert(
        "Limit must not exceed 12 digits with up to 2 decimal places",
        "Message"
      );
      return;
    }

    try {
      await fsm.post("MS1000_ADD_BTN", {
        branch: cp().BranchDropDown.BranchDropDownValue,
        customerNo: digits,
        totalLimit,
      });
      close(false);
    } catch (error) {
      await showError(error);
    }
  }

  const views = [
    {
      name: "MegaSet1000",
      title: "Assign Limit",
      component: MegaSet1000,
      props: { configObj: config },
      handlers: {
        "BranchDropDown-onChange": (val) => setBranch(unwrap(val)),

        "CustomerNoTextBox-onKeyUp": setCustomerNo,
        "CustomerNoTextBox-onChange": setCustomerNo,
        "CustomerNoTextBox-onBlur": async (val) => {
          setCustomerNo(val);
          await lookupCustomerLimit();
        },
        "LimitTextBox-onChange": setLimit,
        "LimitTextBox-onBlur": setLimit,
        "OkButton-onClick": addLimit,

        "ExitButton-onClick": async () => {
          try {
            await fsm.post("MS1000_EXIT_BTN");
            close(false);
          } catch (error) {
            await showError(error);
          }
        },
      },
    },
  ];

  const { activateView, close, render } = useUseCaseViewManager(
    hocConfig,
    views,
    // INIT response: { branches: [{ value, option }], branchDate, ... }
    async (data) => {
      const branches = Array.isArray(data?.branches) ? data.branches : [];
      const firstBranch = branches[0]?.value ?? "";
      cp().BranchDropDown.BranchDropDownList = branches;
      setBranch(firstBranch);
      activateView("MegaSet1000");

      // Re-assert the default once the dropdown has mounted
      await nextTick();
      setBranch(firstBranch);
    },
    (error, source) => helper.alert(error, `${source} - Error`)
  );

  return render;
}

export default defineUseCaseLoader(hocName, hocSetup);
