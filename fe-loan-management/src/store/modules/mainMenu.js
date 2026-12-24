import axios from "axios";
import { useKeycloak, getToken } from "@teresol/vue-keycloak";
import { ElMessageBox } from "element-plus";
import { options } from "../../mixins/alertOption.js";
import CompareList from "../../utilities/userActivitiesMapper.js";
import { APP_MODE } from "../../config/appMode.js";

const SESSION_KEY = "bahl_loan_mock_session_v2";

function padLeadingZeros(num, size) {
  let s = (num ?? "") + "";
  while (s.length < size) s = "0" + s;
  return s;
}

function loadSavedSession() {
  if (!APP_MODE.useMockAuth) return null;
  try {
    const raw = sessionStorage.getItem(SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

const saved = loadSavedSession();

const state = {
  unLockScreenPassword: "",
  lockScreen: false,
  disableLockScreen: false,
  currentUseCaseURL: null,
  isLoggedIn: Boolean(saved?.loginUserId),
  header: {
    loginBranch: saved?.loginBranch || null,
    loginUserId: saved?.loginUserId || "",
    loginUserBatch: null,
    loginUserIp: saved?.loginUserIp || "127.0.0.1",
    activityCode: "",
    subActivityCode: "",
    loginBranchDate: saved?.loginBranchDate || "",
    currencyCode: 586,
    subBranchCode: "",
  },
  usersAllowedAcivities: saved?.usersAllowedAcivities || null,
  usersAllowedAllAcivities: null,
  sideBarActivities: [""],
  route: saved?.route || "MainMenu",
  departmentNumber: "",
};

const getters = {
  isLoggedIn: (state) => state.isLoggedIn,
  getHeaders: (state) => state.header,
  getURL: (state) => state.currentUseCaseURL,
  getLockScreenVisibility: (state) => state.lockScreen,
  getDisableLockScreen: (state) => state.disableLockScreen,
  getUsersAllowedAcivities: (state) => state.usersAllowedAcivities,
  getUsersAllowedAllAcivities: (state) => state.usersAllowedAllAcivities,
  getAllowedActivities: (state) =>
    Array.isArray(state.usersAllowedAcivities?.allActivities)
      ? state.usersAllowedAcivities.allActivities
      : [],
  hasRight: (state) => (right) => {
    const rights = state.usersAllowedAcivities?.allActivities;
    if (!Array.isArray(rights)) return false;
    return rights.includes(right);
  },
  getSideBarActivities: (state) => state.sideBarActivities,
  getRoute: (state) => state.route,
};

const actions = {
  setMockSession({ commit }, payload) {
    commit("setMockSession", payload);
  },
  clearSession({ commit }) {
    commit("clearSession");
  },
  updateBranchDate({ commit }, isoDate) {
    commit("updateBranchDate", isoDate);
  },
  async getUsersAllowedAcivities({ commit, state }) {
    if (APP_MODE.useMockAuth) return true;
    if (state.usersAllowedAcivities) return true;
    try {
      const { isAuthenticated } = useKeycloak();
      if (isAuthenticated?.value) {
        const token = await getToken();
        const response = await axios.get(
          process.env.VUE_APP_SERVICES_ALLOW_USER_ACTIVITIES,
          { headers: { Authorization: "Bearer " + token } }
        );
        if (response.status !== 200) throw new Error();
        commit("setUsersAllowedAcivities", response.data);
        return true;
      }
    } catch (error) {
      ElMessageBox.alert(error.message, "Message", options);
    }
  },
  async killTransition({ rootGetters, commit }) {
    const url = rootGetters.getURL;
    if (!url) return true;
    const tempKey = APP_MODE.useMockAuth ? "mock-dev-token" : await getToken();
    try {
      const response = await axios.post(url, {
        transition: "KILL",
        key: tempKey,
        data: {},
      });
      if (response.status === 200) {
        commit("fsmURL", null);
        return true;
      }
      throw new Error();
    } catch (error) {
      ElMessageBox.alert(error.message, "Message", options);
    }
  },
  async unLockScreen({ commit }, val) {
    commit("savePassword", val);
    if (APP_MODE.useMockAuth) return true;
    const payloadset = {
      data: {
        branchCode: state.header.loginBranch,
        userId: state.header.loginUserId,
        password: state.unLockScreenPassword,
      },
    };
    try {
      const response = await axios.post(
        process.env.VUE_APP_UNLOCK_SCREEN,
        payloadset
      );
      if (response.status === 200) {
        return response.data.mBoolean ? response.data.errorMessage : true;
      }
      throw new Error();
    } catch (error) {
      ElMessageBox.alert(error.message, "Message", options);
    }
  },
  savePassword({ commit }, val) { commit("savePassword", val); },
  activityCode({ commit }, val) { commit("activityCode", val); },
  subActivityCode({ commit }, val) { commit("subActivityCode", val); },
  fsmURL({ commit }, val) { commit("fsmURL", val); },
  saveBatchNo({ commit }, val) { commit("batchNo", val); },
  saveRoute({ commit }, val) { commit("saveRoute", val); },
  saveIpAddress({ commit }, val) { commit("saveIpAddress", val); },
  saveDepNo({ commit }, val) { commit("saveDepNo", val); },
  sideBarActivities({ commit }, val) { commit("setsideBarActivities", val); },
  lockScreen({ commit }, val) { commit("lockScreen", val); },
  disableLockScreen({ commit }, val) { commit("disableLockScreen", val); },
};

const mutations = {
  setMockSession(
    state,
    { branchCode, branchName, userId, userName, userGroup, allActivities, branchDate, lastSignOnDate }
  ) {
    state.isLoggedIn = true;
    state.header.loginBranch = padLeadingZeros(branchCode, 4);
    state.header.loginUserId = userId;
    state.header.loginBranchDate = branchDate;
    state.usersAllowedAcivities = {
      branchCode: state.header.loginBranch,
      branchName: branchName || "",
      userId,
      userName: userName || userId,
      userGroup: userGroup || "",
      branchDate,
      lastSignOnDate,
      modules: [{ moduleCode: "CREDITMGMT" }],
      allActivities: Array.isArray(allActivities) ? [...allActivities] : [],
    };
    sessionStorage.setItem(
      SESSION_KEY,
      JSON.stringify({
        loginBranch: state.header.loginBranch,
        loginUserId: state.header.loginUserId,
        loginBranchDate: state.header.loginBranchDate,
        loginUserIp: state.header.loginUserIp,
        usersAllowedAcivities: state.usersAllowedAcivities,
        route: state.route,
      })
    );
  },
  clearSession(state) {
    state.isLoggedIn = false;
    state.header.loginBranch = null;
    state.header.loginUserId = "";
    state.header.loginBranchDate = "";
    state.usersAllowedAcivities = null;
    state.route = "MainMenu";
    sessionStorage.removeItem(SESSION_KEY);
  },
  updateBranchDate(state, isoDate) {
    state.header.loginBranchDate = isoDate;
    if (state.usersAllowedAcivities) {
      state.usersAllowedAcivities.branchDate = isoDate;
    }
    const current = loadSavedSession();
    if (current) {
      current.loginBranchDate = isoDate;
      sessionStorage.setItem(SESSION_KEY, JSON.stringify(current));
    }
  },
  activityCode(state, val) { state.header.activityCode = val; },
  subActivityCode(state, val) { state.header.subActivityCode = val; },
  fsmURL(state, val) { state.currentUseCaseURL = val; },
  batchNo(state, val) { state.header.loginUserBatch = val; },
  setsideBarActivities(state, val) { state.sideBarActivities = val; },
  setUsersAllowedAcivities(state, val) {
    state.isLoggedIn = true;
    state.usersAllowedAcivities = val;
    state.usersAllowedAllAcivities = CompareList(val?.allActivities || []);
    state.header.loginBranch = padLeadingZeros(val.branchCode, 4);
    state.header.loginBranchDate = val.branchDate;
    state.header.loginUserId = val.userId;
    state.header.subBranchCode = val.subBranchCode;
    state.header.loginUserIp = val.ipAddress || "127.0.0.1";
  },
  saveRoute(state, val) { state.route = val; },
  saveIpAddress(state, val) { state.header.loginUserIp = val; },
  saveDepNo(state, val) { state.departmentNumber = val; },
  savePassword(state, val) { state.unLockScreenPassword = val; },
  lockScreen(state, val) { state.lockScreen = val; },
  disableLockScreen(state, val) { state.disableLockScreen = val; },
};

export default { state, getters, actions, mutations };