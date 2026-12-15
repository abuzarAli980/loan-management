export const APP_MODE = {
  useMockAuth: process.env.VUE_APP_USE_MOCK_AUTH === "true",
  useMockFsm: process.env.VUE_APP_USE_MOCK_FSM === "true",
};