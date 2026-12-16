<template>
  <MegaSet1002
    :configObj="mainMenuConfig"
    @SetDateButton-onClick="openSetDate"
    @CreditManagementButton-onClick="openCreditManagement"
    @ReportsButton-onClick="openReports"
    @SignoffButton-onClick="handleSignoff"
  />
</template>

<script>
import { computed } from "vue";
import { useStore } from "vuex";
import { ElMessageBox } from "element-plus";
import MegaSet1002 from "@teresol-v2/mega-set1002";
import { options } from "../mixins/alertOption.js";
import { getSessionFooter } from "../utilities/sessionFooter";
import { launchUseCase } from "../utilities/useCaseRoutes";
import CRM_SYS_UC0_SET_DATE_Loader from "../UseCase/CRM_SYS_UC0_SET_DATE/CRM_SYS_UC0_SET_DATE.js";

export default {
  name: "MainMenu",
  components: { MegaSet1002 },
  setup() {
    const store = useStore();

    const mainMenuConfig = computed(() => ({
      screenTitle: "Main Menu",
      systemTitle: "BANKING SYSTEM",
      ...getSessionFooter(store),
      componentProps: {
        SetDateButton: { isVisible: true, isDisabled: false, label: "Set Date" },
        CreditManagementButton: { isVisible: true, isDisabled: false, label: "Credit Management" },
        ReportsButton: { isVisible: true, isDisabled: false, label: "Reports" },
        SignoffButton: { isVisible: true, isDisabled: false, label: "Signoff" },
      },
    }));

    return { mainMenuConfig };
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
      await this.$store.dispatch("clearSession");
      this.$router.push({ name: "Login" });
    },
  },
};
</script>