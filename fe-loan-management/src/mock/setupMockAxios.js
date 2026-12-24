import axios from "axios";
import { dispatchMockFsm } from "./mockFsmRouter";
import { MOCK_USERS } from "./mockUsers";
import { mockLoanStore } from "./mockLoanStore";

let isSetup = false;

function decodeJwtPayload(authHeader) {
  if (!authHeader || typeof authHeader !== "string") return null;
  const token = authHeader.replace(/^Bearer\s+/i, "").trim();
  const parts = token.split(".");
  if (parts.length < 2) return null;
  try {
    const b64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
    const padded = b64.padEnd(b64.length + ((4 - (b64.length % 4)) % 4), "=");
    return JSON.parse(atob(padded));
  } catch {
    return null;
  }
}

export function setupMockAxios() {
  if (isSetup) return;
  isSetup = true;

  const defaultAdapter = axios.defaults.adapter;

  axios.defaults.adapter = async (config) => {
    const url = config.url || "";

    // Temporary bridge while VUE_APP_USE_MOCK_FSM=true and Node FSM is not yet running:
    // resolve real Keycloak JWT preferred_username against seed_db.txt user/rights fixtures.
    if (url.includes("/api/user-activities")) {
      const authHeader =
        config.headers?.Authorization || config.headers?.authorization || "";
      const payload = decodeJwtPayload(authHeader);
      const username = String(payload?.preferred_username || "").toLowerCase();
      const user = MOCK_USERS.find(
        (u) => u.userId.toLowerCase() === username && u.status === "ACTIVE"
      );

      if (!user) {
        const err = new Error("User profile not found or inactive");
        err.response = {
          status: 403,
          statusText: "Forbidden",
          data: { mBoolean: true, errorMessage: "User profile not found or inactive" },
          headers: { "content-type": "application/json" },
          config,
        };
        throw err;
      }

      return {
        data: {
          branchCode: user.branchCode,
          branchName: user.branchName,
          userId: user.userId,
          userName: user.userName,
          userGroup: user.userGroup,
          branchDate: mockLoanStore.getBranchDate(user.branchCode),
          lastSignOnDate: user.lastSignOnDate,
          subBranchCode: user.branchCode,
          ipAddress: "127.0.0.1",
          modules: [{ moduleCode: "CREDITMGMT" }],
          allActivities: [...user.allActivities],
        },
        status: 200,
        statusText: "OK",
        headers: { "content-type": "application/json" },
        config,
        request: {},
      };
    }

    const fsmMatch = url.match(/\/fsm\/([^/?]+)/);

    if (fsmMatch) {
      const useCaseId = fsmMatch[1];
      let body = config.data || {};
      if (typeof body === "string") {
        try {
          body = JSON.parse(body);
        } catch {
          body = {};
        }
      }

      const transition = body.transition || "INIT";
      const payload = body.data || {};
      const mockResponse = dispatchMockFsm(useCaseId, transition, payload);

      return {
        data: mockResponse,
        status: 200,
        statusText: "OK",
        headers: { "content-type": "application/json" },
        config,
        request: {},
      };
    }

    return defaultAdapter(config);
  };
}
