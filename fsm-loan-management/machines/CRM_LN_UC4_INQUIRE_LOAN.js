"use strict";

// =============================================================================
// Reference XState v4 Machine: CRM_LN_UC4_INQUIRE_LOAN (Inquire Loan)
// =============================================================================
// Screen flow in Vue (fe-loan-management/src/UseCase/CRM_LN_UC4_INQUIRE_LOAN):
//   Idle
//     --(INIT)--> LoadingInit --(done)--> MegaSet1000 (Loan No / Year filter)
//   MegaSet1000
//     --(MS1000_OK_BTN)--> FetchLoan
//       --(done)--> MegaSet1005 (read-only loan details)
//       --(error: not found or PENDING auth)--> MegaSet1000
//     --(MS1000_EXIT_BTN | KILL)--> Final
//   MegaSet1005
//     --(MS1005_BACK_BTN)--> MegaSet1000
//     --(MS1005_EXIT_BTN | KILL)--> Final
// =============================================================================

const { createMachine, assign } = require("xstate");
const { formatMachineError } = require("../runtime/fsmHandler");

function createInquireLoanMachine(backend) {
  return createMachine({
    id: "CRM_LN_UC4_INQUIRE_LOAN",
    initial: "Idle",
    predictableActionArguments: true,

    // Context holds session identity + the next HTTP response payload (`partialCtx`)
    context: {
      session: null, // Trusted { userId, branchCode, branchDate, allActivities }
      auth: null,    // Verified JWT { sub, username, sid, roles, rawToken, loggingId }
      partialCtx: {},
    },

    states: {
      // 1. Waiting for Vue UseCaseViewManager's automatic `INIT` call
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

      // 2. Fetch initial branchDate for defaulting the Loan Year field
      LoadingInit: {
        invoke: {
          id: "fetchInitContext",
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

      // 3. Filter screen (Loan No. + Loan Year)
      MegaSet1000: {
        on: {
          MS1000_OK_BTN: {
            target: "FetchLoan",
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

      // 4. Async lookup against backendAdapter (stubStore now, Quarkus CAPI later)
      FetchLoan: {
        invoke: {
          id: "inquireLoan",
          src: (ctx, event) => backend.inquireLoan(ctx, event.loanNo, event.loanYear),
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

      // 5. Read-only Loan Detail screen
      MegaSet1005: {
        on: {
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

      // 6. Terminal state -> triggers fsmHandler `onStop` to clean up session memory
      Final: {
        type: "final",
      },
    },
  });
}

module.exports = { createInquireLoanMachine };
