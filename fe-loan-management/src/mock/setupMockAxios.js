import axios from "axios";
import { dispatchMockFsm } from "./mockFsmRouter";

let isSetup = false;

export function setupMockAxios() {
  if (isSetup) return;
  isSetup = true;

  const defaultAdapter = axios.defaults.adapter;

  axios.defaults.adapter = async (config) => {
    const url = config.url || "";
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
