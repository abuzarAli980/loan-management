import { ref } from "vue";

const mockKeycloakInstance = {
  authenticated: true,
  token: "mock-dev-token",
  refreshToken: "mock-refresh-token",
  tokenParsed: {
    preferred_username: "TSTING",
    sub: "mock-user-id",
  },
  updateToken: async () => true,
  logout: () => {},
  login: () => {},
};

const state = {
  isAuthenticated: ref(true),
  isPending: ref(false),
  hasFailed: ref(false),
  token: ref("mock-dev-token"),
  username: ref("TSTING"),
  roles: ref([]),
  resourceRoles: ref({}),
  keycloak: mockKeycloakInstance,
};

export function useKeycloak() {
  return state;
}

export async function getToken() {
  return "mock-dev-token";
}

export const vueKeycloak = {
  install(app) {
    app.config.globalProperties.$keycloak = mockKeycloakInstance;
  },
};

export default vueKeycloak;