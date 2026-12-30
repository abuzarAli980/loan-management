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

const hocName = "CRM_SYS_UC0_SET_DATE";

// Unwrap whatever the UI component emits (raw value, {value}, or DOM event)
function unwrap(val) {
  if (val && typeof val === "object") {
    if ("value" in val) return val.value;
    if (val.target && "value" in val.target) return val.target.value;
  }
  return val;
}

const pad = (n) => String(n).padStart(2, "0");

// ISO (YYYY-MM-DD) -> DD/MM/YYYY, what the date picker displays
function isoToDisplay(iso) {
  const m = /^(\d{4})-(\d{2})-(\d{2})/.exec(String(iso || ""));
  return m ? `${m[3]}/${m[2]}/${m[1]}` : "";
}

// DD/MM/YYYY (or a Date object) -> ISO, what the server compares
function displayToIso(val) {
  if (val instanceof Date && !isNaN(val)) {
    return `${val.getFullYear()}-${pad(val.getMonth() + 1)}-${pad(
      val.getDate()
    )}`;
  }
  const m = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(String(val || "").trim());
  return m ? `${m[3]}-${m[2]}-${m[1]}` : "";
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

  // MegaSet1000 is shared between several screens. Only the Branch, Current
  // Date and Next Date fields plus the OK / Exit buttons are shown here.
  // The Account / Title / Loan fields are simply left out of componentProps,
  // so MegaSet1000's v-if hides them.
  const config = ref({
    screenTitle: "Set Date",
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
      CurrentDatePicker: {
        label: "Current Date",
        datePickerLabel: "Current Date",
        isVisible: true,
        isDisabled: true,
        CurrentDatePickerValue: "",
      },
      NextDatePicker: {
        label: "Next Date",
        datePickerLabel: "Next Date",
        isVisible: true,
        isDisabled: false,
        NextDatePickerValue: "",
      },
      OkButton: { label: "OK", isVisible: true, isDisabled: true },
      ExitButton: { label: "Exit", isVisible: true, isDisabled: false },
    },
  });

  const cp = () => config.value.componentProps;

  // Real dates are kept as ISO here; the pickers only hold DD/MM/YYYY text
  let currentIso = "";
  let nextIso = "";

  async function showError(error) {
    if (FsmAjax.isFsmError(error)) {
      await helper.alert(error, "Message");
    } else {
      await helper.alert(error, "Error");
    }
  }

  function addOneDay(isoDate) {
    const [y, m, d] = String(isoDate).split("-").map(Number);
    const next = new Date(y, m - 1, d + 1);
    return `${next.getFullYear()}-${pad(next.getMonth() + 1)}-${pad(
      next.getDate()
    )}`;
  }

  function applyBranchDate(branchDate) {
    if (!branchDate) return;
    currentIso = branchDate;
    nextIso = addOneDay(branchDate);
    cp().CurrentDatePicker.CurrentDatePickerValue = isoToDisplay(currentIso);
    cp().NextDatePicker.NextDatePickerValue = isoToDisplay(nextIso);
    cp().OkButton.isDisabled = false;
  }

  const views = [
    {
      name: "MegaSet1000",
      title: "Set Date",
      component: MegaSet1000,
      props: { configObj: config },
      handlers: {
        "BranchDropDown-onChange": (val) => {
          const selected = unwrap(val);
          cp().BranchDropDown.BranchDropDownValue = selected;
          cp().BranchDropDown.defaultValue = selected;
        },

        "NextDatePicker-onBlur": (val) => {
          nextIso = displayToIso(unwrap(val));
          cp().OkButton.isDisabled = !nextIso;
        },

        "OkButton-onClick": async () => {
          const currentDate = currentIso;
          const nextDate = nextIso;

          // ISO strings compare correctly as text
          if (!nextDate || nextDate <= currentDate) {
            await helper.alert(
              "Next date must always be greater than current date.",
              "Message"
            );
            return;
          }

          try {
            const res = await fsm.post("MS1000_OK_BTN", {
              branch: cp().BranchDropDown.BranchDropDownValue,
              nextDate,
            });
            applyBranchDate(res?.branchDate);
            if (res?.branchDate) {
              await store.dispatch("updateBranchDate", res.branchDate);
            }
            await helper.alert("Date set successfully", "Message");
            close(false);
          } catch (error) {
            // e.g. "Authorize Pending transaction" from the server
            await showError(error);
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
    // INIT response: { branchDate (ISO), branches: [{ value, option }] }
    async (data) => {
      const branches = Array.isArray(data?.branches) ? data.branches : [];
      const sessionBranch = store.getters.getHeaders?.loginBranch || "";
      const matched = branches.find((b) => b.value === sessionBranch);
      const selectedBranch = matched?.value ?? branches[0]?.value ?? sessionBranch;
      cp().BranchDropDown.BranchDropDownList = branches;
      cp().BranchDropDown.BranchDropDownValue = selectedBranch;
      cp().BranchDropDown.defaultValue = selectedBranch;
      applyBranchDate(data?.branchDate);
      activateView("MegaSet1000");

      // Re-assert the default once the dropdown has mounted, in case the
      // component overwrote the value while initialising
      await nextTick();
      cp().BranchDropDown.BranchDropDownValue = selectedBranch;
      cp().BranchDropDown.defaultValue = selectedBranch;
    },
    (error, source) => helper.alert(error, `${source} - Error`)
  );

  return render;
}

export default defineUseCaseLoader(hocName, hocSetup);
