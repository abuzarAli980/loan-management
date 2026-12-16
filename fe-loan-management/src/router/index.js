import { createRouter, createWebHistory } from "vue-router";
import store from "../store";
import { APP_MODE } from "../config/appMode";

import screenLocked from "../views/LockScreen.vue";
import LoginView from "../views/LoginView.vue";
import MainMenu from "../views/MainMenu.vue";
import CreditManagement from "../views/CreditManagement.vue";

const CRM_SYS_UC0_SET_DATE = () =>
  import("../UseCase/CRM_SYS_UC0_SET_DATE/CRM_SYS_UC0_SET_DATE.js");
const CRM_LM_UC1_ASSIGN_LIMIT = () =>
  import("../UseCase/CRM_LM_UC1_ASSIGN_LIMIT/CRM_LM_UC1_ASSIGN_LIMIT.js");
const CRM_LN_UC1_BOOK_LOAN = () =>
  import("../UseCase/CRM_LN_UC1_BOOK_LOAN/CRM_LN_UC1_BOOK_LOAN.js");
const CRM_LN_UC2_MODIFY_LOAN = () =>
  import("../UseCase/CRM_LN_UC2_MODIFY_LOAN/CRM_LN_UC2_MODIFY_LOAN.js");
const CRM_LN_UC3_CANCEL_LOAN = () =>
  import("../UseCase/CRM_LN_UC3_CANCEL_LOAN/CRM_LN_UC3_CANCEL_LOAN.js");
const CRM_LN_UC4_INQUIRE_LOAN = () =>
  import("../UseCase/CRM_LN_UC4_INQUIRE_LOAN/CRM_LN_UC4_INQUIRE_LOAN.js");
const CRM_AU_UC1_AUTH_BOOK = () =>
  import("../UseCase/CRM_AU_UC1_AUTH_BOOK/CRM_AU_UC1_AUTH_BOOK.js");
const CRM_AU_UC2_AUTH_MODIFY = () =>
  import("../UseCase/CRM_AU_UC2_AUTH_MODIFY/CRM_AU_UC2_AUTH_MODIFY.js");
const CRM_AU_UC3_AUTH_CANCEL = () =>
  import("../UseCase/CRM_AU_UC3_AUTH_CANCEL/CRM_AU_UC3_AUTH_CANCEL.js");

const ucRoute = (id, title, component) => ({
  path: `/${id}`,
  name: id,
  component,
  meta: { hideNavbar: true, title },
});

const routes = [
  { path: "/", redirect: "/MainMenu" },
  { path: "/screenLocked", name: "screenLocked", component: screenLocked, meta: { hideNavbar: true } },
  { path: "/Login", name: "Login", component: LoginView, meta: { hideNavbar: true, title: "Login" } },
  { path: "/MainMenu", name: "MainMenu", component: MainMenu, meta: { hideNavbar: false, title: "Main Menu" } },
  { path: "/CreditManagement", name: "CreditManagement", component: CreditManagement, meta: { hideNavbar: false, title: "Credit Management" } },

  ucRoute("CRM_SYS_UC0_SET_DATE", "Set Date", CRM_SYS_UC0_SET_DATE),
  ucRoute("CRM_LM_UC1_ASSIGN_LIMIT", "Assign Limit", CRM_LM_UC1_ASSIGN_LIMIT),
  ucRoute("CRM_LN_UC1_BOOK_LOAN", "Book Loan", CRM_LN_UC1_BOOK_LOAN),
  ucRoute("CRM_LN_UC2_MODIFY_LOAN", "Modify Loan", CRM_LN_UC2_MODIFY_LOAN),
  ucRoute("CRM_LN_UC3_CANCEL_LOAN", "Cancel Loan", CRM_LN_UC3_CANCEL_LOAN),
  ucRoute("CRM_LN_UC4_INQUIRE_LOAN", "Inquire Loan", CRM_LN_UC4_INQUIRE_LOAN),
  ucRoute("CRM_AU_UC1_AUTH_BOOK", "Authorize Book", CRM_AU_UC1_AUTH_BOOK),
  ucRoute("CRM_AU_UC2_AUTH_MODIFY", "Authorize Modify", CRM_AU_UC2_AUTH_MODIFY),
  ucRoute("CRM_AU_UC3_AUTH_CANCEL", "Authorize Cancel", CRM_AU_UC3_AUTH_CANCEL),
];

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes,
});

router.beforeEach((to, _from, next) => {
  if (APP_MODE.useMockAuth && to.name !== "Login" && !store.getters.isLoggedIn) {
    next({ name: "Login" });
    return;
  }
  if (APP_MODE.useMockAuth && to.name === "Login" && store.getters.isLoggedIn) {
    next({ name: "MainMenu" });
    return;
  }
  next();
});

export default router;