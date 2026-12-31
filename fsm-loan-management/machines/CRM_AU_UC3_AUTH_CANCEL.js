"use strict";

// =============================================================================
// XState v4 Machine: CRM_AU_UC3_AUTH_CANCEL (Authorize Cancel Loan)
// =============================================================================
// Screen flow (fe-loan-management/src/UseCase/CRM_AU_UC3_AUTH_CANCEL):
//   Idle --(INIT)--> LoadingList --(done)--> MegaSet1006
//   MegaSet1006
//     --(MS1006_VIEW_BTN)--> FetchingLoanDetail
//       --(done)--> MegaSet1005 (caches viewedLoan)
//       --(error)--> MegaSet1006 (FE alerts & reinitializes)
//     --(MS1006_AUTHORIZE_BTN [viewedLoan matches])--> AuthorizingCancel --> MegaSet1006
//     --(MS1006_REJECT_BTN [viewedLoan matches])--> RejectingCancel --> MegaSet1006
//     --(MS1006_EXIT_BTN | KILL)--> Final
//   MegaSet1005
//     --(MS1005_BACK_BTN)--> MegaSet1006 (keeps viewedLoan)
//     --(KILL)--> Final
// =============================================================================

const { createMachine, assign } = require("xstate");
const { formatMachineError } = require("../runtime/fsmHandler");

function loanKey(loanNo, loanYear) {
  return `${String(loanNo || "").trim().padStart(4, "0")}/${String(loanYear || "").trim()}`;
}

function createAuthCancelMachine(backend) {
  return createMachine(
    {
      id: "CRM_AU_UC3_AUTH_CANCEL",
      initial: "Idle",
      predictableActionArguments: true,

      context: {
        session: null,
        auth: null,
        listRowsByKey: {},
        viewedLoan: null,
        partialCtx: {},
      },

      states: {
        Idle: {
          on: {
            INIT: {
              actions: assign({
                session: (_, event) => event._session,
                auth: (_, event) => event._auth,
                listRowsByKey: () => ({}),
                viewedLoan: () => null,
              }),
              target: "LoadingList",
            },
          },
        },

        LoadingList: {
          invoke: {
            id: "loadPendingCancelLoans",
            src: (ctx) => backend.getPendingLoans(ctx, "CANCEL"),
            onDone: {
              actions: [
                assign({
                  listRowsByKey: (_, event) => event.data?.listRowsByKey || {},
                  viewedLoan: () => null,
                  partialCtx: (_, event) => ({
                    transactions: event.data?.transactions || [],
                  }),
                }),
                "sendPartialCtx",
              ],
              target: "MegaSet1006",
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

        MegaSet1006: {
          on: {
            MS1006_VIEW_BTN: {
              target: "FetchingLoanDetail",
            },
            MS1006_AUTHORIZE_BTN: [
              {
                cond: "isViewedLoan",
                target: "AuthorizingCancel",
              },
              {
                actions: [
                  assign({
                    partialCtx: () => ({
                      mBoolean: true,
                      errorMessage: "Please view the selected loan first",
                    }),
                  }),
                  "sendPartialCtx",
                ],
                target: "MegaSet1006",
              },
            ],
            MS1006_REJECT_BTN: [
              {
                cond: "isViewedLoan",
                target: "RejectingCancel",
              },
              {
                actions: [
                  assign({
                    partialCtx: () => ({
                      mBoolean: true,
                      errorMessage: "Please view the selected loan first",
                    }),
                  }),
                  "sendPartialCtx",
                ],
                target: "MegaSet1006",
              },
            ],
            MS1006_EXIT_BTN: {
              actions: ["sendEmpty"],
              target: "Final",
            },
            KILL: {
              actions: ["sendEmpty"],
              target: "Final",
            },
          },
        },

        FetchingLoanDetail: {
          invoke: {
            id: "fetchAuthCancelLoanDetail",
            src: (ctx, event) => {
              const key = loanKey(event.loanNo, event.loanYear);
              return backend.getAuthLoanDetail(
                ctx,
                event.loanNo,
                event.loanYear,
                "CANCEL",
                ctx.listRowsByKey[key]
              );
            },
            onDone: {
              actions: [
                assign({
                  viewedLoan: (_, event) => event.data?.viewedLoan || null,
                  partialCtx: (_, event) => ({
                    loanData: event.data?.loanData || {},
                  }),
                }),
                "sendPartialCtx",
              ],
              target: "MegaSet1005",
            },
            onError: {
              actions: [
                assign({
                  viewedLoan: () => null,
                  partialCtx: (_, event) => formatMachineError(event),
                }),
                "sendPartialCtx",
              ],
              target: "MegaSet1006",
            },
          },
        },

        MegaSet1005: {
          on: {
            MS1005_BACK_BTN: {
              actions: ["sendEmpty"],
              target: "MegaSet1006",
            },
            KILL: {
              actions: ["sendEmpty"],
              target: "Final",
            },
          },
        },

        AuthorizingCancel: {
          invoke: {
            id: "authorizeCancelLoan",
            src: (ctx, event) =>
              backend.decideAuthorization(
                ctx,
                event.loanNo,
                event.loanYear,
                "CANCEL",
                true,
                ctx.viewedLoan
              ),
            onDone: {
              actions: [
                assign({
                  viewedLoan: () => null,
                  partialCtx: (_, event) => event.data,
                }),
                "sendPartialCtx",
              ],
              target: "MegaSet1006",
            },
            onError: {
              actions: [
                assign({
                  viewedLoan: () => null,
                  partialCtx: (_, event) => formatMachineError(event),
                }),
                "sendPartialCtx",
              ],
              target: "MegaSet1006",
            },
          },
        },

        RejectingCancel: {
          invoke: {
            id: "rejectCancelLoan",
            src: (ctx, event) =>
              backend.decideAuthorization(
                ctx,
                event.loanNo,
                event.loanYear,
                "CANCEL",
                false,
                ctx.viewedLoan
              ),
            onDone: {
              actions: [
                assign({
                  viewedLoan: () => null,
                  partialCtx: (_, event) => event.data,
                }),
                "sendPartialCtx",
              ],
              target: "MegaSet1006",
            },
            onError: {
              actions: [
                assign({
                  viewedLoan: () => null,
                  partialCtx: (_, event) => formatMachineError(event),
                }),
                "sendPartialCtx",
              ],
              target: "MegaSet1006",
            },
          },
        },

        Final: {
          type: "final",
        },
      },
    },
    {
      guards: {
        isViewedLoan: (ctx, event) =>
          Boolean(
            ctx.viewedLoan &&
              loanKey(ctx.viewedLoan.loanNo, ctx.viewedLoan.loanYear) ===
                loanKey(event.loanNo, event.loanYear)
          ),
      },
    }
  );
}

module.exports = { createAuthCancelMachine };
