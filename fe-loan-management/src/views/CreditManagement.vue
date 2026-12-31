<template>
  <MegaSet1003
    :key="rightsKey"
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
import { launchUseCase } from "../utilities/useCaseRoutes";

import CRM_LM_UC1_ASSIGN_LIMIT_Loader from "../UseCase/CRM_LM_UC1_ASSIGN_LIMIT/CRM_LM_UC1_ASSIGN_LIMIT.js";
import CRM_LN_UC1_BOOK_LOAN_Loader from "../UseCase/CRM_LN_UC1_BOOK_LOAN/CRM_LN_UC1_BOOK_LOAN.js";
import CRM_LN_UC2_MODIFY_LOAN_Loader from "../UseCase/CRM_LN_UC2_MODIFY_LOAN/CRM_LN_UC2_MODIFY_LOAN.js";
import CRM_LN_UC3_CANCEL_LOAN_Loader from "../UseCase/CRM_LN_UC3_CANCEL_LOAN/CRM_LN_UC3_CANCEL_LOAN.js";
import CRM_LN_UC4_INQUIRE_LOAN_Loader from "../UseCase/CRM_LN_UC4_INQUIRE_LOAN/CRM_LN_UC4_INQUIRE_LOAN.js";
import CRM_AU_UC1_AUTH_BOOK_Loader from "../UseCase/CRM_AU_UC1_AUTH_BOOK/CRM_AU_UC1_AUTH_BOOK.js";
import CRM_AU_UC2_AUTH_MODIFY_Loader from "../UseCase/CRM_AU_UC2_AUTH_MODIFY/CRM_AU_UC2_AUTH_MODIFY.js";
import CRM_AU_UC3_AUTH_CANCEL_Loader from "../UseCase/CRM_AU_UC3_AUTH_CANCEL/CRM_AU_UC3_AUTH_CANCEL.js";

const OPTION_MAP = {
  "Loans:Book": {
    loader: CRM_LN_UC1_BOOK_LOAN_Loader,
    getUrl: () => process.env.VUE_APP_FSM_URL_CRM_LN_UC1_BOOK_LOAN,
    title: "Book Loan",
  },
  "Loans:Modify": {
    loader: CRM_LN_UC2_MODIFY_LOAN_Loader,
    getUrl: () => process.env.VUE_APP_FSM_URL_CRM_LN_UC2_MODIFY_LOAN,
    title: "Modify Loan",
  },
  "Loans:Cancel": {
    loader: CRM_LN_UC3_CANCEL_LOAN_Loader,
    getUrl: () => process.env.VUE_APP_FSM_URL_CRM_LN_UC3_CANCEL_LOAN,
    title: "Cancel Loan",
  },
  "Loans:Inquire": {
    loader: CRM_LN_UC4_INQUIRE_LOAN_Loader,
    getUrl: () => process.env.VUE_APP_FSM_URL_CRM_LN_UC4_INQUIRE_LOAN,
    title: "Inquire Loan",
  },
  "Authorization:Book": {
    loader: CRM_AU_UC1_AUTH_BOOK_Loader,
    getUrl: () => process.env.VUE_APP_FSM_URL_CRM_AU_UC1_AUTH_BOOK,
    title: "Authorize Book",
  },
  "Authorization:Modify": {
    loader: CRM_AU_UC2_AUTH_MODIFY_Loader,
    getUrl: () => process.env.VUE_APP_FSM_URL_CRM_AU_UC2_AUTH_MODIFY,
    title: "Authorize Modify",
  },
  "Authorization:Cancel": {
    loader: CRM_AU_UC3_AUTH_CANCEL_Loader,
    getUrl: () => process.env.VUE_APP_FSM_URL_CRM_AU_UC3_AUTH_CANCEL,
    title: "Authorize Cancel",
  },
};

export default {
  name: "CreditManagement",
  components: { MegaSet1003 },
  setup() {
    const store = useStore();

    const rightsKey = computed(() => {
      const headers = store.getters.getHeaders || {};
      const rights = store.getters.getAllowedActivities || [];
      return `${headers.loginBranch || ""}:${headers.loginUserId || ""}:${rights.join(",")}`;
    });

    const cmConfig = computed(() => {
      const hasRight = store.getters.hasRight;
      const canAssignLimit = hasRight("LIMIT:ASSIGN");
      const loanOptions = [
        hasRight("LOAN:BOOK") && "Book",
        hasRight("LOAN:MODIFY") && "Modify",
        hasRight("LOAN:CANCEL") && "Cancel",
        hasRight("LOAN:INQUIRE") && "Inquire",
      ].filter(Boolean);
      const authOptions = [
        hasRight("LOAN:AUTH_BOOK") && "Book",
        hasRight("LOAN:AUTH_MODIFY") && "Modify",
        hasRight("LOAN:AUTH_CANCEL") && "Cancel",
      ].filter(Boolean);

      return {
        screenTitle: "Credit Management",
        systemTitle: "BANKING SYSTEM",
        screenHeading: "CREDIT MANAGEMENT",
        ...getSessionFooter(store),
        loanOptions,
        authOptions,
        componentProps: {
          LimitsButton: { isVisible: canAssignLimit, isDisabled: !canAssignLimit, label: "Limits" },
          LoansButton: { isVisible: loanOptions.length > 0, isDisabled: loanOptions.length === 0, label: "Loans" },
          AuthorizationButton: { isVisible: authOptions.length > 0, isDisabled: authOptions.length === 0, label: "Authorization" },
          BackButton: { isVisible: true, isDisabled: false, label: "Back" },
        },
      };
    });

    return { rightsKey, cmConfig };
  },
  methods: {
    async openAssignLimit() {
      await this.$store.dispatch("saveRoute", "CreditManagement");
      launchUseCase(
        this,
        CRM_LM_UC1_ASSIGN_LIMIT_Loader,
        process.env.VUE_APP_FSM_URL_CRM_LM_UC1_ASSIGN_LIMIT,
        "Assign Limit"
      );
    },
    async handleMenuOption({ menu, option }) {
      const entry = OPTION_MAP[`${menu}:${option}`];
      if (!entry) return;
      const { loader, getUrl, title } = entry;
      await this.$store.dispatch("saveRoute", "CreditManagement");
      launchUseCase(this, loader, getUrl(), title);
    },
    async goBackToMainMenu() {
      await this.$store.dispatch("saveRoute", "MainMenu");
      this.$router.push({ name: "MainMenu" });
    },
  },
};
</script>