"use strict";

require("dotenv").config();

const express = require("express");
const cors = require("cors");

const { verifyJwt } = require("./middleware/verifyJwt");
const { requireRight } = require("./middleware/requireRight");
const { handleFsmRequest } = require("./runtime/fsmHandler");
const { createBackendAdapter } = require("./services/backendAdapter");

// Machines (All 9 UseCases)
const { createSetDateMachine } = require("./machines/CRM_SYS_UC0_SET_DATE");
const { createAssignLimitMachine } = require("./machines/CRM_LM_UC1_ASSIGN_LIMIT");
const { createBookLoanMachine } = require("./machines/CRM_LN_UC1_BOOK_LOAN");
const { createModifyLoanMachine } = require("./machines/CRM_LN_UC2_MODIFY_LOAN");
const { createCancelLoanMachine } = require("./machines/CRM_LN_UC3_CANCEL_LOAN");
const { createInquireLoanMachine } = require("./machines/CRM_LN_UC4_INQUIRE_LOAN");
const { createAuthBookMachine } = require("./machines/CRM_AU_UC1_AUTH_BOOK");
const { createAuthModifyMachine } = require("./machines/CRM_AU_UC2_AUTH_MODIFY");
const { createAuthCancelMachine } = require("./machines/CRM_AU_UC3_AUTH_CANCEL");

const app = express();
const backend = createBackendAdapter();

app.use(
  cors({
    origin: process.env.ALLOWED_ORIGIN || "http://localhost:3100",
    credentials: true,
    allowedHeaders: ["Content-Type", "Authorization", "X-LOGGING-ID"],
  })
);
app.use(express.json({ limit: "10mb" }));

// Health check (unauthenticated)
app.get("/health", (_req, res) => {
  res.json({
    status: "ok",
    backendMode: backend.mode,
    authProfileMode: backend.authMode,
    stubUseCases: backend.stubUseCases,
  });
});

// Diagram 0 — Post-login operational profile & user_rights (pure read-only)
app.get("/api/user-activities", verifyJwt, async (req, res) => {
  try {
    const profile = await backend.getUserProfile(req.auth);
    return res.status(200).json(profile);
  } catch (err) {
    return res.status(err.httpStatus || 403).json({
      mBoolean: true,
      errorMessage: err.message || "User profile not found or inactive",
    });
  }
});

// Diagram 0 — Record sign-on (sign_on_status = LOGGED_IN, last_login_date = CURRENT TIMESTAMP)
app.put("/api/session/sign-on", verifyJwt, async (req, res) => {
  try {
    const result = await backend.signOn(req.auth);
    return res.status(200).json(result);
  } catch (err) {
    return res.status(err.httpStatus || 403).json({
      mBoolean: true,
      errorMessage: err.message || "Unable to record sign-on",
    });
  }
});

// Diagram 0 — Record sign-off (sign_on_status = LOGGED_OUT; allowed even if INACTIVE)
app.put("/api/session/sign-off", verifyJwt, async (req, res) => {
  try {
    const result = await backend.signOff(req.auth);
    return res.status(200).json(result);
  } catch (err) {
    return res.status(err.httpStatus || 403).json({
      mBoolean: true,
      errorMessage: err.message || "Unable to record sign-off",
    });
  }
});

// Helper to mount any UseCase FSM with JWT verification + user_rights guard
function mountUseCase(useCaseId, requiredRight, machineFactory) {
  const ucBackend = backend.forUseCase(useCaseId);
  const machine = machineFactory(ucBackend);
  app.post(
    `/fsm/${useCaseId}`,
    verifyJwt,
    requireRight(backend, requiredRight),
    (req, res) => handleFsmRequest(useCaseId, machine, req, res)
  );
}

// -----------------------------------------------------------------------------
// Registered UseCase FSM Routes (All 9 UseCases)
// -----------------------------------------------------------------------------
mountUseCase("CRM_SYS_UC0_SET_DATE", "SYSTEM:SET_DATE", createSetDateMachine);
mountUseCase("CRM_LM_UC1_ASSIGN_LIMIT", "LIMIT:ASSIGN", createAssignLimitMachine);
mountUseCase("CRM_LN_UC1_BOOK_LOAN", "LOAN:BOOK", createBookLoanMachine);
mountUseCase("CRM_LN_UC2_MODIFY_LOAN", "LOAN:MODIFY", createModifyLoanMachine);
mountUseCase("CRM_LN_UC3_CANCEL_LOAN", "LOAN:CANCEL", createCancelLoanMachine);
mountUseCase("CRM_LN_UC4_INQUIRE_LOAN", "LOAN:INQUIRE", createInquireLoanMachine);
mountUseCase("CRM_AU_UC1_AUTH_BOOK", "LOAN:AUTH_BOOK", createAuthBookMachine);
mountUseCase("CRM_AU_UC2_AUTH_MODIFY", "LOAN:AUTH_MODIFY", createAuthModifyMachine);
mountUseCase("CRM_AU_UC3_AUTH_CANCEL", "LOAN:AUTH_CANCEL", createAuthCancelMachine);

const PORT = Number(process.env.PORT || 3000);
app.listen(PORT, () => {
  console.log(
    `[FSM] fsm-loan-management listening on http://localhost:${PORT} ` +
      `(BACKEND_MODE=${backend.mode}, AUTH_PROFILE_MODE=${backend.authMode}` +
      `${backend.stubUseCases.length ? `, STUB_USECASES=${backend.stubUseCases.join(",")}` : ""})`
  );
});
