"use strict";

// =============================================================================
// XState v4 Machine: CRM_LN_UC3_CANCEL_LOAN (Cancel Loan)
// =============================================================================
// Screen flow (fe-loan-management/src/UseCase/CRM_LN_UC3_CANCEL_LOAN):
//   Idle --(INIT)--> LoadingInit --(done)--> MegaSet1000
//   MegaSet1000
//     --(MS1000_OK_BTN)--> FetchingLoan
//       --(done)--> MegaSet1005
//       --(error)--> MegaSet1000
//     --(MS1000_EXIT_BTN | KILL)--> Final
//   MegaSet1005
//     --(MS1005_CANCEL_BTN)--> ParkingCancel
//       --(done)--> Final (FE alerts parked for authorization & closes)
//       --(error)--> MegaSet1005 (FE alerts & immediately sends MS1005_BACK_BTN)
//     --(MS1005_BACK_BTN)--> MegaSet1000
//     --(MS1005_EXIT_BTN | KILL)--> Final
// =============================================================================

const { createMachine, assign } = require("xstate");
const { formatMachineError } = require("../runtime/fsmHandler");

function createCancelLoanMachine(backend) {
  return createMachine({
    id: "CRM_LN_UC3_CANCEL_LOAN",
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
          id: "fetchCancelLoanInit",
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
          id: "fetchLoanForCancel",
          src: (ctx, event) =>
            backend.fetchLoanForCancel(ctx, event.loanNo, event.loanYear),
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
          MS1005_CANCEL_BTN: {
            target: "ParkingCancel",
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

      ParkingCancel: {
        invoke: {
          id: "parkCancellation",
          src: (ctx, event) =>
            backend.parkCancellation(ctx, event.loanNo, event.loanYear),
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

module.exports = { createCancelLoanMachine };
