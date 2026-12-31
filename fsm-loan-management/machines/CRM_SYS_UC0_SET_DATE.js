"use strict";

// =============================================================================
// XState v4 Machine: CRM_SYS_UC0_SET_DATE (Set Branch Date)
// =============================================================================
// Screen flow (fe-loan-management/src/UseCase/CRM_SYS_UC0_SET_DATE):
//   Idle --(INIT)--> LoadingInit --(done)--> MegaSet1000
//   MegaSet1000
//     --(MS1000_OK_BTN)--> UpdatingDate
//       --(done)--> Final (FE dispatches updateBranchDate and closes)
//       --(error: pending loans or invalid date)--> MegaSet1000
//     --(MS1000_EXIT_BTN | KILL)--> Final
// =============================================================================

const { createMachine, assign } = require("xstate");
const { formatMachineError } = require("../runtime/fsmHandler");

function createSetDateMachine(backend) {
  return createMachine({
    id: "CRM_SYS_UC0_SET_DATE",
    initial: "Idle",
    predictableActionArguments: true,

    context: {
      session: null,
      auth: null,
      partialCtx: {},
    },

    states: {
      Idle: {
        on: {
          INIT: {
            actions: assign({
              session: (_, event) => event._session,
              auth: (_, event) => event._auth,
            }),
            target: "LoadingInit",
          },
        },
      },

      LoadingInit: {
        invoke: {
          id: "fetchSetDateInit",
          src: (ctx) => backend.getInitContext(ctx),
          onDone: {
            actions: [
              assign({ partialCtx: (_, event) => event.data }),
              "sendPartialCtx",
            ],
            target: "MegaSet1000",
          },
          onError: {
            actions: [
              assign({ partialCtx: (_, event) => formatMachineError(event) }),
              "sendPartialCtx",
            ],
            target: "Final",
          },
        },
      },

      MegaSet1000: {
        on: {
          MS1000_OK_BTN: {
            target: "UpdatingDate",
          },
          MS1000_EXIT_BTN: {
            actions: ["sendEmpty"],
            target: "Final",
          },
          KILL: {
            actions: ["sendEmpty"],
            target: "Final",
          },
        },
      },

      UpdatingDate: {
        invoke: {
          id: "setBranchDate",
          src: (ctx, event) => backend.setBranchDate(ctx, event.nextDate),
          onDone: {
            actions: [
              assign({ partialCtx: (_, event) => event.data }),
              "sendPartialCtx",
            ],
            target: "Final",
          },
          onError: {
            actions: [
              assign({ partialCtx: (_, event) => formatMachineError(event) }),
              "sendPartialCtx",
            ],
            target: "MegaSet1000",
          },
        },
      },

      Final: {
        type: "final",
      },
    },
  });
}

module.exports = { createSetDateMachine };
