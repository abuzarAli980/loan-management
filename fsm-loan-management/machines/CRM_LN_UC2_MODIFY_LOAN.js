"use strict";

// =============================================================================
// XState v4 Machine: CRM_LN_UC2_MODIFY_LOAN (Modify Loan)
// =============================================================================
// Screen flow (fe-loan-management/src/UseCase/CRM_LN_UC2_MODIFY_LOAN):
//   Idle --(INIT)--> LoadingInit --(done)--> MegaSet1000
//   MegaSet1000
//     --(MS1000_OK_BTN)--> FetchingLoan
//       --(done)--> MegaSet1005
//       --(error)--> MegaSet1000
//     --(MS1000_EXIT_BTN | KILL)--> Final
//   MegaSet1005
//     --(MS1005_MODIFY_BTN)--> ParkingModify
//       --(done)--> Final (FE alerts parked for authorization & closes)
//       --(error)--> MegaSet1005 (FE alerts & immediately sends MS1005_BACK_BTN)
//     --(MS1005_BACK_BTN)--> MegaSet1000
//     --(MS1005_EXIT_BTN | KILL)--> Final
// =============================================================================

const { createMachine, assign } = require("xstate");
const { formatMachineError } = require("../runtime/fsmHandler");

function createModifyLoanMachine(backend) {
  return createMachine({
    id: "CRM_LN_UC2_MODIFY_LOAN",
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
          id: "fetchModifyLoanInit",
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
            target: "FetchingLoan",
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

      FetchingLoan: {
        invoke: {
          id: "fetchLoanForModify",
          src: (ctx, event) =>
            backend.fetchLoanForModify(ctx, event.loanNo, event.loanYear),
          onDone: {
            actions: [
              assign({ partialCtx: (_, event) => event.data }),
              "sendPartialCtx",
            ],
            target: "MegaSet1005",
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

      MegaSet1005: {
        on: {
          MS1005_MODIFY_BTN: {
            target: "ParkingModify",
          },
          MS1005_BACK_BTN: {
            actions: ["sendEmpty"],
            target: "MegaSet1000",
          },
          MS1005_EXIT_BTN: {
            actions: ["sendEmpty"],
            target: "Final",
          },
          KILL: {
            actions: ["sendEmpty"],
            target: "Final",
          },
        },
      },

      ParkingModify: {
        invoke: {
          id: "parkModification",
          src: (ctx, event) =>
            backend.parkModification(ctx, event.loanNo, event.loanYear, event.changes),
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
            target: "MegaSet1005",
          },
        },
      },

      Final: {
        type: "final",
      },
    },
  });
}

module.exports = { createModifyLoanMachine };
