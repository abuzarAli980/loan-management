<template>
  <MegaSet1001
    :configObj="loginConfig"
    @SignInButton-onClick="handleSignIn"
    @ExitButton-onClick="handleExit"
  />
</template>

<script>
import { reactive } from "vue";
import { useRouter } from "vue-router";
import { useStore } from "vuex";
import { ElMessageBox } from "element-plus";
import MegaSet1001 from "@teresol-v2/mega-set1001";
import bahlLogo from "../assets/bahl-logo.png";
import { options } from "../mixins/alertOption.js";
import { validateMockLogin } from "../mock/mockUsers";
import { formatIsoToDisplay } from "../utilities/sessionFooter";

export default {
  name: "LoginView",
  components: { MegaSet1001 },
  setup() {
    const router = useRouter();
    const store = useStore();

    const loginConfig = reactive({
      logoSrc: bahlLogo,
      errorMessage: "",
      componentProps: {
        BranchCodeTextBox: { label: "Branch Code" },
        LoginIdTextBox: { label: "User ID" },
        PasswordTextBox: { label: "Password" },
      },
    });

    async function handleSignIn(credentials) {
      loginConfig.errorMessage = "";
      const result = validateMockLogin(credentials);

      if (!result.ok) {
        loginConfig.errorMessage = result.errorMessage;
        return;
      }

      const { user } = result;
      store.dispatch("setMockSession", user);

      const lastSignOnText = user.lastSignOnDate
        ? `Last Sign-on date is ${formatIsoToDisplay(user.lastSignOnDate)}`
        : "First Sign-on";
      await ElMessageBox.alert(
        `Sign-on is Successful <br/> ${lastSignOnText}`,
        "Message",
        options
      );

      router.push({ name: "MainMenu" });
    }

    function handleExit() {
      loginConfig.errorMessage = "";
    }

    return { loginConfig, handleSignIn, handleExit };
  },
};
</script>