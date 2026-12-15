import { createRouter, createWebHistory } from "vue-router";
// ---------------------------UseCases Stores----------------------------------------
import screenLocked from "../views/LockScreen.vue";
import MainMenu from "../views/MainMenu.vue";
import Teller from "../views/Teller.vue";
const BO_SP_CREX_RT_UC3_RT1_INQ = () =>
  import("../UseCase/BO_SP_CREX_RT_UC3_RT1_INQ/BO_SP_CREX_RT_UC3_RT1_INQ.js");
const CM_LMT_UC1_AssignLimit = () =>
  import("../UseCase/CM_LMT_UC1_AssignLimit/CM_LMT_UC1_AssignLimit.js").then(
    (m) => m.default.component
  );

///EndImports///

const routes = [
  {
    path: "/screenLocked",
    name: "screenLocked",
    component: screenLocked,
    meta: {
      hideNavbar: true,
    },
  },
  {
    path: "/",
    alias: "/CM_LMT_UC1_AssignLimit",
    name: "CM_LMT_UC1_AssignLimit",
    component: CM_LMT_UC1_AssignLimit,
    props: { fsmUrl: "LOCAL_USECASE" },
    meta: {
      hideNavbar: true,
      title: "Credit Management",
      hideSideNavMenu: true,
    },
  },
  {
    path: "/MainMenu",
    name: "MainMenu",
    component: MainMenu,
    meta: {
      hide: "true",
      hideBaseBtn: true,
      title: "Main Menu",
      activeNav: "1",
      hideSideNavMenu: false,
    },
  },
  {
    path: "/Teller",
    name: "Teller",
    component: Teller,
    meta: {
      hide: "true",
      title: "Teller",
      hideSideNavMenu: false,
      activeNav: "5-1",
    },
  },

  {
    path: "/BO_SP_CREX_RT_UC3_RT1_INQ",
    name: "BO_SP_CREX_RT_UC3_RT1_INQ",
    component: BO_SP_CREX_RT_UC3_RT1_INQ,
    meta: {
      hide: "true",
      title: "BO_SP_CREX_RT_UC3_RT1_INQ",
      hideSideNavMenu: false,
      activeNav: "5-1",
    },
  },

  ///EndRoutes///
];

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes,
  scrollBehavior(to, from, savedPosition) {
    let main = document.querySelector(".el-main");
    if (main) {
      main.scrollTop = 0;
    }
    return {
      top: 0,
    };
  },
});

export default router;
