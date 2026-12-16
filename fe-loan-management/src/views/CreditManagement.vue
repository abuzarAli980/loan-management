<template>
  <MegaSet1003
    :configObj="cmConfig"
    @AssignMaintainButton-onClick="openAssignLimit"
    @MenuOption-onClick="handleMenuOption"
    @BackButton-onClick="goBackToMainMenu"
  />
</template>

<script>
import { computed } from "vue";
import { useStore } from "vuex";
import MegaSet1003 from "@teresol-v2/mega-set1003";
import { getSessionFooter } from "../utilities/sessionFooter";

import CRM_LM_UC1_ASSIGN_LIMIT_Loader from "../UseCase/CRM_LM_UC1_ASSIGN_LIMIT/CRM_LM_UC1_ASSIGN_LIMIT.js";
import CRM_LN_UC1_BOOK_LOAN_Loader from "../UseCase/CRM_LN_UC1_BOOK_LOAN/CRM_LN_UC1_BOOK_LOAN.js";
import CRM_LN_UC2_MODIFY_LOAN_Loader from "../UseCase/CRM_LN_UC2_MODIFY_LOAN/CRM_LN_UC2_MODIFY_LOAN.js";
import CRM_LN_UC3_CANCEL_LOAN_Loader from "../UseCase/CRM_LN_UC3_CANCEL_LOAN/CRM_LN_UC3_CANCEL_LOAN.js";
import CRM_LN_UC4_INQUIRE_LOAN_Loader from "../UseCase/CRM_LN_UC4_INQUIRE_LOAN/CRM_LN_UC4_INQUIRE_LOAN.js";
import CRM_AU_UC1_AUTH_BOOK_Loader from "../UseCase/CRM_AU_UC1_AUTH_BOOK/CRM_AU_UC1_AUTH_BOOK.js";
import CRM_AU_UC2_AUTH_MODIFY_Loader from "../UseCase/CRM_AU_UC2_AUTH_MODIFY/CRM_AU_UC2_AUTH_MODIFY.js";
import CRM_AU_UC3_AUTH_CANCEL_Loader from "../UseCase/CRM_AU_UC3_AUTH_CANCEL/CRM_AU_UC3_AUTH_CANCEL.js";

const OPTION_MAP = {
  "Loans:Book": [CRM_LN_UC1_BOOK_LOAN_Loader, () => process.env.VUE_APP_FSM_URL_CRM_LN_UC1_BOOK_LOAN],
  "Loans:Modify": [CRM_LN_UC2_MODIFY_LOAN_Loader, () => process.env.VUE_APP_FSM_URL_CRM_LN_UC2_MODIFY_LOAN],
  "Loans:Cancel": [CRM_LN_UC3_CANCEL_LOAN_Loader, () => process.env.VUE_APP_FSM_URL_CRM_LN_UC3_CANCEL_LOAN],
  "Loans:Inquire": [CRM_LN_UC4_INQUIRE_LOAN_Loader, () => process.env.VUE_APP_FSM_URL_CRM_LN_UC4_INQUIRE_LOAN],
  "Authorization:Book": [CRM_AU_UC1_AUTH_BOOK_Loader, () => process.env.VUE_APP_FSM_URL_CRM_AU_UC1_AUTH_BOOK],
  "Authorization:Modify": [CRM_AU_UC2_AUTH_MODIFY_Loader, () => process.env.VUE_APP_FSM_URL_CRM_AU_UC2_AUTH_MODIFY],
  "Authorization:Cancel": [CRM_AU_UC3_AUTH_CANCEL_Loader, () => process.env.VUE_APP_FSM_URL_CRM_AU_UC3_AUTH_CANCEL],
};

export default {
  name: "CreditManagement",
  components: { MegaSet1003 },
  setup() {
    const store = useStore();

    const cmConfig = computed(() => ({
      screenTitle: "Credit Management",
      systemTitle: "BANKING SYSTEM",
      screenHeading: "CREDIT MANAGEMENT",
      ...getSessionFooter(store),
      loanOptions: ["Book", "Modify", "Cancel", "Inquire"],
      authOptions: ["Book", "Modify", "Cancel"],
      componentProps: {
        LimitsButton: { isVisible: true, isDisabled: false, label: "Limits" },
        LoansButton: { isVisible: true, isDisabled: false, label: "Loans" },
        AuthorizationButton: { isVisible: true, isDisabled: false, label: "Authorization" },
        BackButton: { isVisible: true, isDisabled: false, label: "Back" },
      },
    }));

    return { cmConfig };
  },
  methods: {
    async openAssignLimit() {
      await this.$store.dispatch("saveRoute", "CreditManagement");
      CRM_LM_UC1_ASSIGN_LIMIT_Loader(this, process.env.VUE_APP_FSM_URL_CRM_LM_UC1_ASSIGN_LIMIT);
    },
    async handleMenuOption({ menu, option }) {
      const entry = OPTION_MAP[`${menu}:${option}`];
      if (!entry) return;
      const [loader, getUrl] = entry;
      await this.$store.dispatch("saveRoute", "CreditManagement");
      loader(this, getUrl());
    },
    async goBackToMainMenu() {
      await this.$store.dispatch("saveRoute", "MainMenu");
      this.$router.push({ name: "MainMenu" });
    },
  },
};
</script>