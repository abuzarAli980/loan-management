<template>
  <MegaSet1002
    :key="rightsKey"
    :configObj="mainMenuConfig"
    @SetDateButton-onClick="openSetDate"
    @CreditManagementButton-onClick="openCreditManagement"
    @ReportsButton-onClick="openReports"
    @SignoffButton-onClick="handleSignoff"
  />
</template>

<script>
import { computed, watch } from "vue";
import { useStore } from "vuex";
import { ElMessageBox } from "element-plus";
import { useKeycloak } from "@teresol/vue-keycloak";
import MegaSet1002 from "@teresol-v2/mega-set1002";
import { APP_MODE } from "../config/appMode";
import { options } from "../mixins/alertOption.js";
import { getSessionFooter, formatIsoToDisplay } from "../utilities/sessionFooter";
import { launchUseCase } from "../utilities/useCaseRoutes";
import CRM_SYS_UC0_SET_DATE_Loader from "../UseCase/CRM_SYS_UC0_SET_DATE/CRM_SYS_UC0_SET_DATE.js";

const SIGNON_ALERT_KEY = "bahl_kc_signon_alert_sid";

const CREDIT_MGMT_RIGHTS = [
  "LIMIT:ASSIGN",
  "LOAN:BOOK",
  "LOAN:MODIFY",
  "LOAN:CANCEL",
  "LOAN:INQUIRE",
  "LOAN:AUTH_BOOK",
  "LOAN:AUTH_MODIFY",
  "LOAN:AUTH_CANCEL",
];

export default {
  name: "MainMenu",
  components: { MegaSet1002 },
  setup() {
    const store = useStore();

    const rightsKey = computed(() => {
      const headers = store.getters.getHeaders || {};
      const rights = store.getters.getAllowedActivities || [];
      return `${headers.loginBranch || ""}:${headers.loginUserId || ""}:${rights.join(",")}`;
    });

    const mainMenuConfig = computed(() => {
      const hasRight = store.getters.hasRight;
      const canSetDate = hasRight("SYSTEM:SET_DATE");
      const canCreditMgmt = CREDIT_MGMT_RIGHTS.some((r) => hasRight(r));

      return {
        screenTitle: "Main Menu",
        systemTitle: "BANKING SYSTEM",
        ...getSessionFooter(store),
        componentProps: {
          SetDateButton: { isVisible: canSetDate, isDisabled: !canSetDate, label: "Set Date" },
          CreditManagementButton: { isVisible: canCreditMgmt, isDisabled: !canCreditMgmt, label: "Credit Management" },
          ReportsButton: { isVisible: false, isDisabled: true, label: "Reports" },
          SignoffButton: { isVisible: true, isDisabled: false, label: "Signoff" },
        },
      };
    });

    if (!APP_MODE.useMockAuth) {
      watch(
        () => store.getters.getUsersAllowedAcivities,
        (profile) => {
          if (!profile || !profile.userId) return;
          const sid =
            useKeycloak().keycloak?.tokenParsed?.sid || profile.userId;
          if (sessionStorage.getItem(SIGNON_ALERT_KEY) === sid) return;
          sessionStorage.setItem(SIGNON_ALERT_KEY, sid);

          const lastSignOnText = profile.lastSignOnDate
            ? `Last Sign-on date is ${formatIsoToDisplay(profile.lastSignOnDate)}`
            : "First Sign-on";
          ElMessageBox.alert(
            `Sign-on is Successful <br/> ${lastSignOnText}`,
            "Message",
            options
          );
        },
        { immediate: true }
      );
    }

    return { rightsKey, mainMenuConfig };
  },
  methods: {
    async openSetDate() {
      await this.$store.dispatch("saveRoute", "MainMenu");
      launchUseCase(
        this,
        CRM_SYS_UC0_SET_DATE_Loader,
        process.env.VUE_APP_FSM_URL_CRM_SYS_UC0_SET_DATE,
        "Set Date"
      );
    },
    async openCreditManagement() {
      await this.$store.dispatch("saveRoute", "CreditManagement");
      this.$router.push({ name: "CreditManagement" });
    },
    openReports() {
      ElMessageBox.alert("Reports module is outside the current project scope.", "Message", options);
    },
    async handleSignoff() {
      sessionStorage.removeItem(SIGNON_ALERT_KEY);
      if (!APP_MODE.useMockAuth) {
        await this.$store.dispatch("signOffSession");
      }
      await this.$store.dispatch("clearSession");
      if (!APP_MODE.useMockAuth) {
        useKeycloak().keycloak.logout({
          redirectUri: process.env.VUE_APP_REDIRECTURI,
        });
        return;
      }
      this.$router.push({ name: "Login" });
    },
  },
};
</script>