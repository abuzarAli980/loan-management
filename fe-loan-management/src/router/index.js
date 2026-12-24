import { createRouter, createWebHistory } from "vue-router";
import { ref } from "vue";
import store from "../store";
import { APP_MODE } from "../config/appMode";
import { getUseCasePath } from "../utilities/useCaseRoutes";

import LoginView from "../views/LoginView.vue";
import MainMenu from "../views/MainMenu.vue";
import CreditManagement from "../views/CreditManagement.vue";

const CRM_SYS_UC0_SET_DATE = () =>
  import("../UseCase/CRM_SYS_UC0_SET_DATE/CRM_SYS_UC0_SET_DATE.js").then(
    ({ default: loader }) => loader.component
  );
const CRM_LM_UC1_ASSIGN_LIMIT = () =>
  import("../UseCase/CRM_LM_UC1_ASSIGN_LIMIT/CRM_LM_UC1_ASSIGN_LIMIT.js").then(
    ({ default: loader }) => loader.component
  );
const CRM_LN_UC1_BOOK_LOAN = () =>
  import("../UseCase/CRM_LN_UC1_BOOK_LOAN/CRM_LN_UC1_BOOK_LOAN.js").then(
    ({ default: loader }) => loader.component
  );
const CRM_LN_UC2_MODIFY_LOAN = () =>
  import("../UseCase/CRM_LN_UC2_MODIFY_LOAN/CRM_LN_UC2_MODIFY_LOAN.js").then(
    ({ default: loader }) => loader.component
  );
const CRM_LN_UC3_CANCEL_LOAN = () =>
  import("../UseCase/CRM_LN_UC3_CANCEL_LOAN/CRM_LN_UC3_CANCEL_LOAN.js").then(
    ({ default: loader }) => loader.component
  );
const CRM_LN_UC4_INQUIRE_LOAN = () =>
  import("../UseCase/CRM_LN_UC4_INQUIRE_LOAN/CRM_LN_UC4_INQUIRE_LOAN.js").then(
    ({ default: loader }) => loader.component
  );
const CRM_AU_UC1_AUTH_BOOK = () =>
  import("../UseCase/CRM_AU_UC1_AUTH_BOOK/CRM_AU_UC1_AUTH_BOOK.js").then(
    ({ default: loader }) => loader.component
  );
const CRM_AU_UC2_AUTH_MODIFY = () =>
  import("../UseCase/CRM_AU_UC2_AUTH_MODIFY/CRM_AU_UC2_AUTH_MODIFY.js").then(
    ({ default: loader }) => loader.component
  );
const CRM_AU_UC3_AUTH_CANCEL = () =>
  import("../UseCase/CRM_AU_UC3_AUTH_CANCEL/CRM_AU_UC3_AUTH_CANCEL.js").then(
    ({ default: loader }) => loader.component
  );

const ucRoute = (id, title, component, fsmUrl) => {
  return [
    {
      path: getUseCasePath(title),
      name: id,
      component,
      props: { fsmUrl },
      meta: {
        hideNavbar: false,
        title: ref(""),
        killFsmOnClose: ref(true),
        hideSideNavMenu: true,
      },
    },
    {
      path: `/${id}`,
      redirect: { name: id },
    },
  ];
};

const routes = [
  { path: "/", redirect: "/MainMenu" },
  { path: "/Login", name: "Login", component: LoginView, meta: { hideNavbar: true, title: "Login" } },
  { path: "/MainMenu", name: "MainMenu", component: MainMenu, meta: { hideNavbar: false, title: "Main Menu" } },
  { path: "/CreditManagement", name: "CreditManagement", component: CreditManagement, meta: { hideNavbar: false, title: "Credit Management" } },

  ...ucRoute("CRM_SYS_UC0_SET_DATE", "Set Date", CRM_SYS_UC0_SET_DATE, process.env.VUE_APP_FSM_URL_CRM_SYS_UC0_SET_DATE),
  ...ucRoute("CRM_LM_UC1_ASSIGN_LIMIT", "Assign Limit", CRM_LM_UC1_ASSIGN_LIMIT, process.env.VUE_APP_FSM_URL_CRM_LM_UC1_ASSIGN_LIMIT),
  ...ucRoute("CRM_LN_UC1_BOOK_LOAN", "Book Loan", CRM_LN_UC1_BOOK_LOAN, process.env.VUE_APP_FSM_URL_CRM_LN_UC1_BOOK_LOAN),
  ...ucRoute("CRM_LN_UC2_MODIFY_LOAN", "Modify Loan", CRM_LN_UC2_MODIFY_LOAN, process.env.VUE_APP_FSM_URL_CRM_LN_UC2_MODIFY_LOAN),
  ...ucRoute("CRM_LN_UC3_CANCEL_LOAN", "Cancel Loan", CRM_LN_UC3_CANCEL_LOAN, process.env.VUE_APP_FSM_URL_CRM_LN_UC3_CANCEL_LOAN),
  ...ucRoute("CRM_LN_UC4_INQUIRE_LOAN", "Inquire Loan", CRM_LN_UC4_INQUIRE_LOAN, process.env.VUE_APP_FSM_URL_CRM_LN_UC4_INQUIRE_LOAN),
  ...ucRoute("CRM_AU_UC1_AUTH_BOOK", "Authorize Book", CRM_AU_UC1_AUTH_BOOK, process.env.VUE_APP_FSM_URL_CRM_AU_UC1_AUTH_BOOK),
  ...ucRoute("CRM_AU_UC2_AUTH_MODIFY", "Authorize Modify", CRM_AU_UC2_AUTH_MODIFY, process.env.VUE_APP_FSM_URL_CRM_AU_UC2_AUTH_MODIFY),
  ...ucRoute("CRM_AU_UC3_AUTH_CANCEL", "Authorize Cancel", CRM_AU_UC3_AUTH_CANCEL, process.env.VUE_APP_FSM_URL_CRM_AU_UC3_AUTH_CANCEL),
];

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes,
});

const ROUTE_REQUIRED_RIGHT = {
  CRM_SYS_UC0_SET_DATE: "SYSTEM:SET_DATE",
  CRM_LM_UC1_ASSIGN_LIMIT: "LIMIT:ASSIGN",
  CRM_LN_UC1_BOOK_LOAN: "LOAN:BOOK",
  CRM_LN_UC2_MODIFY_LOAN: "LOAN:MODIFY",
  CRM_LN_UC3_CANCEL_LOAN: "LOAN:CANCEL",
  CRM_LN_UC4_INQUIRE_LOAN: "LOAN:INQUIRE",
  CRM_AU_UC1_AUTH_BOOK: "LOAN:AUTH_BOOK",
  CRM_AU_UC2_AUTH_MODIFY: "LOAN:AUTH_MODIFY",
  CRM_AU_UC3_AUTH_CANCEL: "LOAN:AUTH_CANCEL",
};

router.beforeEach((to, _from, next) => {
  if (!APP_MODE.useMockAuth && to.name === "Login") {
    next({ name: "MainMenu" });
    return;
  }
  if (APP_MODE.useMockAuth && to.name !== "Login" && !store.getters.isLoggedIn) {
    next({ name: "Login" });
    return;
  }
  if (APP_MODE.useMockAuth && to.name === "Login" && store.getters.isLoggedIn) {
    next({ name: "MainMenu" });
    return;
  }
  const requiredRight = ROUTE_REQUIRED_RIGHT[to.name];
  if (requiredRight && store.getters.isLoggedIn && !store.getters.hasRight(requiredRight)) {
    next({ name: to.name === "CRM_SYS_UC0_SET_DATE" ? "MainMenu" : "CreditManagement" });
    return;
  }
  next();
});

export default router;