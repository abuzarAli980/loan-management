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

const MIN_CUSTOMER_DIGITS = 13;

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

  // MegaSet1000 is shared between several screens. Only Branch, Customer No
  // (the AccountNo field) and OK / Exit are shown here; every other field is
  // left out of componentProps so MegaSet1000's v-if hides it.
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
      AccountNoTextBox: {
        label: "Customer No",
        isVisible: true,
        isDisabled: false,
        AccountNoTextBoxValue: "",
      },
      OkButton: { label: "OK", isVisible: true, isDisabled: false },
      ExitButton: { label: "Exit", isVisible: true, isDisabled: false },
    },
  });

  const cp = () => config.value.componentProps;

  // Latest text typed in the Customer No field
  let customerNo = "";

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

  const views = [
    {
      name: "MegaSet1000",
      title: "Assign Limit",
      component: MegaSet1000,
      props: { configObj: config },
      handlers: {
        "BranchDropDown-onChange": (val) => setBranch(unwrap(val)),

        "AccountNoTextBox-onChange": (val) => {
          customerNo = String(unwrap(val) ?? "");
        },
        "AccountNoTextBox-onBlur": (val) => {
          customerNo = String(unwrap(val) ?? "");
        },

        "OkButton-onClick": async () => {
          // Strip dashes: the field is dash-formatted
          const digits = customerNo.replace(/-/g, "").trim();

          if (!/^\d+$/.test(digits) || digits.length < MIN_CUSTOMER_DIGITS) {
            await helper.alert(
              "Please enter correct account number",
              "Message"
            );
            return; // stay on this screen
          }

          try {
            const res = await fsm.post("MS1000_OK_BTN", {
              branch: cp().BranchDropDown.BranchDropDownValue,
              accountNo: digits,
            });
            console.log(
              "[ASSIGN LIMIT] customer data:",
              res?.customerData ?? res
            );
            // Success: leave the screen. Errors (above/below) never reach this
            // line, so they stay on the screen. Replace with the next view
            // once the limit screen is built.
            close(false);
          } catch (error) {
            // A customer that doesn't exist gets the same message as a malformed
            // number; other server errors (e.g. non-PKR account) show as sent
            if (/not found/i.test(errorText(error))) {
              await helper.alert(
                "Please enter correct account number",
                "Message"
              );
            } else {
              await showError(error);
            }
          }
        },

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
