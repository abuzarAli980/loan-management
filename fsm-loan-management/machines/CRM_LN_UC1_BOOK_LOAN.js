"use strict";

// =============================================================================
// XState v4 Machine: CRM_LN_UC1_BOOK_LOAN (Book Loan)
// =============================================================================
// Screen flow (fe-loan-management/src/UseCase/CRM_LN_UC1_BOOK_LOAN):
//   Idle --(INIT)--> LoadingInit --(done)--> MegaSet1000
//   MegaSet1000
//     --(MS1000_ACCOUNT_NO_BLUR)--> FetchingTitle --(done|error)--> MegaSet1000
//     --(MS1000_OK_BTN)--> CheckingLimit
//       --(done)--> MegaSet1005
//       --(error)--> MegaSet1000
//     --(MS1000_EXIT_BTN | KILL)--> Final
//   MegaSet1005
//     --(MS1005_BOOK_BTN)--> BookingLoan
//       --(done)--> Final (FE alerts parked for authorization & closes)
//       --(error)--> MegaSet1005 (FE alerts & immediately sends MS1005_BACK_BTN)
//     --(MS1005_BACK_BTN)--> MegaSet1000
//     --(MS1005_EXIT_BTN | KILL)--> Final
// =============================================================================

const { createMachine, assign } = require("xstate");
const { formatMachineError } = require("../runtime/fsmHandler");

function createBookLoanMachine(backend) {
  return createMachine({
    id: "CRM_LN_UC1_BOOK_LOAN",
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
          id: "fetchBookLoanInit",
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
          MS1000_ACCOUNT_NO_BLUR: {
            target: "FetchingTitle",
          },
          MS1000_OK_BTN: {
            target: "CheckingLimit",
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

      FetchingTitle: {
        invoke: {
          id: "lookupAccountTitle",
          src: (ctx, event) => backend.lookupAccountTitle(ctx, event.accountNo),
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

      CheckingLimit: {
        invoke: {
          id: "checkAccountLimit",
          src: (ctx, event) => backend.checkAccountLimit(ctx, event.accountNo),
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
          MS1005_BOOK_BTN: {
            target: "BookingLoan",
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

      BookingLoan: {
        invoke: {
          id: "bookLoan",
          src: (ctx, event) => backend.bookLoan(ctx, event),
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

module.exports = { createBookLoanMachine };
