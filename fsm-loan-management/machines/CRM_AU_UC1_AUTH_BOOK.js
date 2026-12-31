"use strict";

// =============================================================================
// XState v4 Machine: CRM_AU_UC1_AUTH_BOOK (Authorize Book Loan)
// =============================================================================
// Screen flow (fe-loan-management/src/UseCase/CRM_AU_UC1_AUTH_BOOK):
//   Idle --(INIT)--> LoadingList --(done)--> MegaSet1006
//   MegaSet1006
//     --(MS1006_VIEW_BTN)--> FetchingLoanDetail
//       --(done)--> MegaSet1005 (caches viewedLoan)
//       --(error)--> MegaSet1006 (FE alerts & reinitializes)
//     --(MS1006_AUTHORIZE_BTN [viewedLoan matches])--> AuthorizingBook
//       --(done: authorizeBookLoan + getVoucherEntries)--> MegaSet1007
//       --(error)--> MegaSet1006 (FE alerts & reinitializes)
//     --(MS1006_REJECT_BTN [viewedLoan matches])--> RejectingBook
//       --(done | error)--> MegaSet1006
//     --(MS1006_EXIT_BTN | KILL)--> Final
//   MegaSet1005
//     --(MS1005_BACK_BTN)--> MegaSet1006 (keeps viewedLoan)
//     --(KILL)--> Final
//   MegaSet1007
//     --(MS1007_OK_BTN | KILL)--> Final
// =============================================================================

const { createMachine, assign } = require("xstate");
const { formatMachineError } = require("../runtime/fsmHandler");

function loanKey(loanNo, loanYear) {
  return `${String(loanNo || "").trim().padStart(4, "0")}/${String(loanYear || "").trim()}`;
}

function createAuthBookMachine(backend) {
  return createMachine(
    {
      id: "CRM_AU_UC1_AUTH_BOOK",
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
            id: "loadPendingBookLoans",
            src: (ctx) => backend.getPendingLoans(ctx, "BOOK"),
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
                target: "AuthorizingBook",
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
                target: "RejectingBook",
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
            id: "fetchAuthBookLoanDetail",
            src: (ctx, event) => {
              const key = loanKey(event.loanNo, event.loanYear);
              return backend.getAuthLoanDetail(
                ctx,
                event.loanNo,
                event.loanYear,
                "BOOK",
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

        AuthorizingBook: {
          invoke: {
            id: "authorizeBookLoan",
            src: (ctx, event) =>
              backend.decideAuthorization(
                ctx,
                event.loanNo,
                event.loanYear,
                "BOOK",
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
              target: "MegaSet1007",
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

        RejectingBook: {
          invoke: {
            id: "rejectBookLoan",
            src: (ctx, event) =>
              backend.decideAuthorization(
                ctx,
                event.loanNo,
                event.loanYear,
                "BOOK",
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

        MegaSet1007: {
          on: {
            MS1007_OK_BTN: {
              actions: ["sendEmpty"],
              target: "Final",
            },
            KILL: {
              actions: ["sendEmpty"],
              target: "Final",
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

module.exports = { createAuthBookMachine };
