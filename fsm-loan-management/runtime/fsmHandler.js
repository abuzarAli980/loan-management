"use strict";

// Core XState v4 session runtime shared by all 9 UseCase machines.
//
// How it works:
//   - Every active UseCase instance for a logged-in user is stored in `sessions`
//     under the key `${sid}:${useCaseId}` (where `sid` is the Keycloak session ID).
//   - On `INIT`, a fresh XState interpreter is spawned, wired with `sendPartialCtx`
//     and `sendEmpty` actions that write to the current HTTP `res`, and started.
//   - On subsequent transitions (e.g., `MS1000_OK_BTN`), the existing interpreter
//     receives the new HTTP `res` reference and processes the event from its
//     current screen state.
//   - When the machine reaches its `Final` state, `onStop` automatically deletes
//     the session entry from memory.

const { interpret, assign } = require("xstate");

const sessions = new Map();

// Normalizes any thrown Error or Axios error into the FE FsmAjax error envelope.
// Note: FsmAjax expects HTTP 200 with `{ mBoolean: true, errorMessage }` for
// business errors so Vue shows a clean "Message" alert.
function formatMachineError(event) {
  const err = event?.data || event;
  const msg =
    err?.response?.data?.errorMessage ||
    err?.errorMessage ||
    err?.message ||
    "Unexpected FSM error";
  return { mBoolean: true, errorMessage: String(msg) };
}

function handleFsmRequest(useCaseId, machine, req, res) {
  const { transition, data = {} } = req.body || {};
  if (!transition) {
    return res.status(200).json({
      mBoolean: true,
      errorMessage: "Missing transition name in request body",
    });
  }

  const sid = req.auth?.sid || req.auth?.sub || "anonymous";
  const sessionKey = `${sid}:${useCaseId}`;

  console.log(
    `[FSM] ${useCaseId} | user=${req.sessionUser?.userId} brn=${req.sessionUser?.branchCode} | event=${transition}`
  );

  // Idempotent KILL if no active machine exists
  if (transition === "KILL" && !sessions.has(sessionKey)) {
    return res.status(200).json({});
  }

  // On INIT, cleanly replace any stale machine instance for this user + UseCase
  if (transition === "INIT") {
    if (sessions.has(sessionKey)) {
      const stale = sessions.get(sessionKey);
      stale.service.stop();
      sessions.delete(sessionKey);
    }

    const entry = {
      service: null,
      res,
      updatedAt: Date.now(),
    };

    const sendJson = (payload) => {
      if (entry.res && !entry.res.headersSent) {
        entry.updatedAt = Date.now();
        entry.res.status(200).json(payload ?? {});
      }
    };

    // Inject response-writing actions into the machine definition
    const wiredMachine = machine.withConfig({
      actions: {
        sendPartialCtx: assign({
          partialCtx: (ctx) => {
            sendJson(ctx.partialCtx);
            return {};
          },
        }),
        sendEmpty: () => {
          sendJson({});
        },
      },
    });

    const service = interpret(wiredMachine);
    entry.service = service;
    sessions.set(sessionKey, entry);

    service.onTransition((state) => {
      if (state.changed) {
        console.log(
          `[FSM] ${useCaseId} | state -> ${JSON.stringify(state.value)} | next=[${state.nextEvents.join(", ")}]`
        );
      }
    });

    service.onStop(() => {
      console.log(`[FSM] ${useCaseId} | session stopped & cleaned up`);
      if (sessions.get(sessionKey) === entry) {
        sessions.delete(sessionKey);
      }
    });

    service.start();
    service.send({
      ...data,
      type: "INIT",
      _session: req.sessionUser,
      _auth: req.auth,
    });
    return;
  }

  // Existing session required for all non-INIT transitions
  const entry = sessions.get(sessionKey);
  if (!entry) {
    return res.status(200).json({
      mBoolean: true,
      errorMessage: "UseCase session not found or expired. Please reopen the screen.",
    });
  }

  // Guard against unhandled events so HTTP requests never hang
  const currentState = entry.service.state;
  if (!currentState.nextEvents.includes(transition)) {
    console.warn(
      `[FSM] ${useCaseId} | blocked invalid transition '${transition}' in state '${currentState.value}'`
    );
    return res.status(200).json({
      mBoolean: true,
      errorMessage: `Transition '${transition}' is not allowed in state '${currentState.value}'`,
    });
  }

  // Point the running interpreter to this HTTP response and dispatch the event
  entry.res = res;
  entry.service.send({
    ...data,
    type: transition,
    _session: req.sessionUser,
    _auth: req.auth,
  });
}

module.exports = { handleFsmRequest, formatMachineError };
