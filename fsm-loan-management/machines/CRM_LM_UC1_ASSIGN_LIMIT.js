"use strict";

// =============================================================================
// XState v4 Machine: CRM_LM_UC1_ASSIGN_LIMIT (Assign Credit Limit)
// =============================================================================
// Screen flow (fe-loan-management/src/UseCase/CRM_LM_UC1_ASSIGN_LIMIT):
//   Idle --(INIT)--> LoadingInit --(done)--> MegaSet1000
//   MegaSet1000
//     --(MS1000_OK_BTN: customerNo blur/lookup)--> FetchingLimit --(done|error)--> MegaSet1000
//     --(MS1000_ADD_BTN: customerNo + totalLimit)--> SavingLimit
//       --(done)--> Final (FE closes)
//       --(error)--> MegaSet1000
//     --(MS1000_EXIT_BTN | KILL)--> Final
// =============================================================================

const { createMachine, assign } = require("xstate");
const { formatMachineError } = require("../runtime/fsmHandler");

function createAssignLimitMachine(backend) {
  return createMachine({
    id: "CRM_LM_UC1_ASSIGN_LIMIT",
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
          id: "fetchAssignLimitInit",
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
            target: "FetchingLimit",
          },
          MS1000_ADD_BTN: {
            target: "SavingLimit",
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

      FetchingLimit: {
        invoke: {
          id: "lookupCustomerForLimit",
          src: (ctx, event) =>
            backend.lookupCustomerForLimit(ctx, event.customerNo || event.accountNo),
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
            target: "MegaSet1000",
          },
        },
      },

      SavingLimit: {
        invoke: {
          id: "assignLimit",
          src: (ctx, event) =>
            backend.assignLimit(
              ctx,
              event.customerNo || event.accountNo,
              event.totalLimit
            ),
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

module.exports = { createAssignLimitMachine };
