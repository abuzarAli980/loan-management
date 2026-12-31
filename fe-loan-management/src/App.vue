<template>
  <div class="common-layout" v-if="isAuthenticated">
    <el-container style="height: 100vh" v-if="!$route.meta.hideNavbar">
      <el-container>
        <el-header>
          <el-menu background-color="rgb(0, 155, 131)" text-color="black">
            <el-row class="headerRow" style="padding-left: 1%; align-items: center">
              <el-col :lg="16" :md="15">
                <br />
                <span class="Header globalFont">{{ $route.meta.title }}</span>
              </el-col>
              <el-col :lg="8" :md="9" style="text-align: right; padding-right: 1%">
                <br />
                <span class="Header globalFont">{{ version }}</span>
              </el-col>
            </el-row>
          </el-menu>
        </el-header>
        <el-main>
          <router-view />
        </el-main>
        <el-footer>
          <el-menu background-color="rgb(0, 155, 131)" text-color="black">
            <el-row style="align-items: center">
              <el-col :lg="6" :md="6">
                <div style="border: 1px inset">
                  <span class="Footer">{{ getDay }} - {{ getfooterDate }}</span>
                </div>
              </el-col>
              <el-col :lg="18" :md="18">
                <div style="border: 1px inset">
                  <span class="Footer">
                    {{ getFooter.loginBranch }} - {{ getFooter.loginUserId }}
                  </span>
                </div>
              </el-col>
            </el-row>
          </el-menu>
        </el-footer>
      </el-container>
    </el-container>
    <div v-if="$route.meta.hideNavbar">
      <router-view></router-view>
    </div>
  </div>
  <div v-else>
    <h5>Loading...</h5>
  </div>
</template>

<script>
import { APP_MODE } from "./config/appMode";
import { reactive, ref, watch } from "vue";
import { useStore } from "vuex";
import axios from "axios";
import { getToken, useKeycloak } from "@teresol/vue-keycloak";
import { confirmOptions } from "../src/mixins/alertOption.js";
import { ElMessageBox } from "element-plus";

function preventKeyStroke(e) {
  e = e || window.event;
  if (
    (e.keyCode >= 8 && e.keyCode <= 68) ||
    (e.keyCode >= 69 && e.keyCode <= 103) ||
    (e.keyCode >= 104 && e.keyCode <= 222)
  ) {
    e.preventDefault();
  }
}

export default {
  created() {
    window.addEventListener("keyup", this.keyUpHandler);
    window.addEventListener("keydown", this.keyDownHandler);
  },
  beforeUnmount() {
    window.removeEventListener("keyup", this.keyUpHandler);
    window.removeEventListener("keydown", this.keyDownHandler);
  },
  computed: {
    getDay() {
      const date = this.$store.getters.getHeaders.loginBranchDate;
      if (!date) return "";
      return new Date(date).toLocaleString("en-us", { weekday: "long" });
    },
    getfooterDate() {
      const date = this.$store.getters.getHeaders.loginBranchDate;
      if (!date || date.length < 10) return "";
      return `${date.substring(8, 10)}/${date.substring(5, 7)}/${date.substring(0, 4)}`;
    },
    getterRoute() {
      return reactive(this.$store.getters.getRoute);
    },
    getFooter() {
      return reactive(this.$store.getters.getHeaders);
    },
  },
  setup() {
    const store = useStore();
    const isAuthenticated = APP_MODE.useMockAuth
      ? ref(true)
      : useKeycloak().isAuthenticated;

    const UUID = ref();
    const generateRandomUUID = () => {
      UUID.value = crypto.randomUUID();
    };

    axios.interceptors.request.use(async (config) => {
      generateRandomUUID();
      const token = APP_MODE.useMockAuth ? "mock-dev-token" : await getToken();

      config.headers = {
        ...config.headers,
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        "X-LOGGING-ID": `${UUID.value}`,
      };

      document.body.classList.add("loading-indicator");
      if (config.hasOwnProperty("data") && config.data != "undefined") {
        if (config.data.transition == "KILL") {
          document.body.classList.remove("loading-indicator");
        }
      }

      const isSessionApi =
        config.url == process.env.VUE_APP_SERVICES_ALLOW_USER_ACTIVITIES ||
        config.url == process.env.VUE_APP_SERVICES_SIGN_ON ||
        config.url == process.env.VUE_APP_SERVICES_SIGN_OFF;

      if (!isSessionApi) {
        const buttonsList = document.querySelectorAll("._custom_button");
        if (buttonsList) {
          for (let index = 0; index < buttonsList.length; index++) {
            buttonsList[index].classList.add("disableUseCaseButton");
          }
        }
        document.addEventListener("keydown", preventKeyStroke);
      }
      return config;
    });

    axios.interceptors.response.use(
      async (response) => {
        document.body.classList.remove("loading-indicator");
        const isSessionApi =
          response.config.url == process.env.VUE_APP_SERVICES_ALLOW_USER_ACTIVITIES ||
          response.config.url == process.env.VUE_APP_SERVICES_SIGN_ON ||
          response.config.url == process.env.VUE_APP_SERVICES_SIGN_OFF;

        if (!isSessionApi) {
          const buttonsList = document.querySelectorAll("._custom_button");
          if (buttonsList) {
            for (let index = 0; index < buttonsList.length; index++) {
              buttonsList[index].classList.remove("disableUseCaseButton");
            }
          }
          document.removeEventListener("keydown", preventKeyStroke);
        }
        return response;
      },
      function (error) {
        document.body.classList.remove("loading-indicator");
        const buttonsList = document.querySelectorAll("._custom_button");
        if (buttonsList) {
          for (let index = 0; index < buttonsList.length; index++) {
            buttonsList[index].classList.remove("disableUseCaseButton");
          }
        }
        document.removeEventListener("keydown", preventKeyStroke);
        if (error.message.includes("401")) {
          error.message = "You Are Not Authorize To Perform This Activity";
        }
        return Promise.reject(error);
      }
    );

    if (!APP_MODE.useMockAuth) {
      watch(
        isAuthenticated,
        (authed) => {
          if (authed && !store.getters.getUsersAllowedAcivities) {
            store.dispatch("getUsersAllowedAcivities");
          }
        },
        { immediate: true }
      );
    }

    const version = process.env.VUE_APP_APPVERSION;
    return {
      version,
      isAuthenticated,
    };
  },
  methods: {
    simulate(element, eventName) {
      const eventMatchers = {
        HTMLEvents:
          /^(?:load|unload|abort|error|select|change|submit|reset|focus|blur|resize|scroll)$/,
        MouseEvents: /^(?:click|dblclick|mouse(?:down|up|over|move|out))$/,
      };
      const defaultOptions = {
        pointerX: 0,
        pointerY: 0,
        button: 0,
        ctrlKey: false,
        altKey: false,
        shiftKey: false,
        metaKey: false,
        bubbles: true,
        cancelable: true,
      };
      const options = this.extend(defaultOptions, arguments[2] || {});
      let oEvent;
      let eventType = null;

      for (const name in eventMatchers) {
        if (eventMatchers[name].test(eventName)) {
          eventType = name;
          break;
        }
      }

      if (!eventType) {
        throw new SyntaxError(
          "Only HTMLEvents and MouseEvents interfaces are supported"
        );
      }

      if (document.createEvent) {
        oEvent = document.createEvent(eventType);
        if (eventType == "HTMLEvents") {
          oEvent.initEvent(eventName, options.bubbles, options.cancelable);
        } else {
          oEvent.initMouseEvent(
            eventName,
            options.bubbles,
            options.cancelable,
            document.defaultView,
            options.button,
            options.pointerX,
            options.pointerY,
            options.pointerX,
            options.pointerY,
            options.ctrlKey,
            options.altKey,
            options.shiftKey,
            options.metaKey,
            options.button,
            element
          );
        }
        element.dispatchEvent(oEvent);
      } else {
        options.clientX = options.pointerX;
        options.clientY = options.pointerY;
        const evt = document.createEventObject();
        oEvent = this.extend(evt, options);
        element.fireEvent("on" + eventName, oEvent);
      }
      return element;
    },
    extend(destination, source) {
      for (const property in source) destination[property] = source[property];
      return destination;
    },
    closeModule() {
      ElMessageBox.confirm(
        "Are You Sure, You Want To Exit!",
        "Message",
        confirmOptions
      ).then(() => {
        this.$store.dispatch("killTransition");
        this.$router.push("/" + (this.getterRoute || "MainMenu"));
      });
    },
    keyUpHandler(e) {
      if (e.keyCode == 9) {
        if (document.activeElement.id.includes("Table")) {
          const el =
            document.activeElement.children[0].children[2].children[0]
              .children[0].children[0].children[0].children[1].children[0];
          const loop =
            document.activeElement.children[0].children[2].children[0]
              .children[0].children[0].children[0].children[1];
          loop.children[0].tabIndex = 0;
          this.simulate(el, "click");
          el.focus();
        }
      }
      if (e.keyCode == 38) {
        const el = document.activeElement;
        if (el.tagName == "TR") {
          el.tabIndex = "-1";
          if (el.previousSibling) {
            el.previousSibling.tabIndex = "0";
            this.simulate(el.previousSibling, "click");
            el.previousSibling.focus();
          }
        }
      }
      if (e.keyCode == 40) {
        const el = document.activeElement;
        if (el.tagName == "TR") {
          el.tabIndex = "-1";
          if (el.nextSibling) {
            el.nextSibling.tabIndex = "0";
            this.simulate(el.nextSibling, "click");
            el.nextSibling.focus();
          }
        }
      }
    },
    keyDownHandler(e) {
      const keyEvent = new KeyboardEvent("keydown", { key: "Enter" });
      if (e.keyCode == 16) {
        const el = document.activeElement;
        if (el.id.includes("DropDown")) {
          el.dispatchEvent(keyEvent);
          e.preventDefault();
        }
      }
    },
  },
};
</script>

<style>
html,
body {
  margin: 0;
  padding: 0;
  height: 100%;
  overflow: hidden;
}

.common-layout > .el-container {
  height: 100vh;
  overflow: hidden;
}

.common-layout .el-container .el-container {
  height: 100%;
  min-height: 0;
  flex-direction: column;
}

.common-layout .el-main {
  flex: 1;
  min-height: 0;
  padding: 0;
  overflow-y: auto;
  background: #a0c8a8;
}

/* Override leftover min-height: 100vh on stripped MegaSets */
.common-layout .el-main .app-shell {
  min-height: 100% !important;
}
</style>