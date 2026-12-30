"use strict";

require("dotenv").config();

const express = require("express");
const cors = require("cors");

const { verifyJwt } = require("./middleware/verifyJwt");
const { requireRight } = require("./middleware/requireRight");
const { handleFsmRequest } = require("./runtime/fsmHandler");
const { createBackendAdapter } = require("./services/backendAdapter");

// Machines
const { createInquireLoanMachine } = require("./machines/CRM_LN_UC4_INQUIRE_LOAN");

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
  });
});

// Post-login operational profile & user_rights (hydrated by Vuex mainMenu.js)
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

// Helper to mount any UseCase FSM with JWT verification + user_rights guard
function mountUseCase(useCaseId, requiredRight, machine) {
  app.post(
    `/fsm/${useCaseId}`,
    verifyJwt,
    requireRight(backend, requiredRight),
    (req, res) => handleFsmRequest(useCaseId, machine, req, res)
  );
}

// -----------------------------------------------------------------------------
// Registered UseCase FSM Routes
// (Add each new machine you build as a single `mountUseCase(...)` call below)
// -----------------------------------------------------------------------------
mountUseCase("CRM_LN_UC4_INQUIRE_LOAN", "LOAN:INQUIRE", createInquireLoanMachine(backend));

// Remaining 8 UseCases to register as we build them:
// mountUseCase("CRM_SYS_UC0_SET_DATE",   "SYSTEM:SET_DATE",  createSetDateMachine(backend));
// mountUseCase("CRM_LM_UC1_ASSIGN_LIMIT","LIMIT:ASSIGN",     createAssignLimitMachine(backend));
// mountUseCase("CRM_LN_UC1_BOOK_LOAN",   "LOAN:BOOK",        createBookLoanMachine(backend));
// mountUseCase("CRM_LN_UC2_MODIFY_LOAN", "LOAN:MODIFY",      createModifyLoanMachine(backend));
// mountUseCase("CRM_LN_UC3_CANCEL_LOAN", "LOAN:CANCEL",      createCancelLoanMachine(backend));
// mountUseCase("CRM_AU_UC1_AUTH_BOOK",   "LOAN:AUTH_BOOK",   createAuthBookMachine(backend));
// mountUseCase("CRM_AU_UC2_AUTH_MODIFY", "LOAN:AUTH_MODIFY", createAuthModifyMachine(backend));
// mountUseCase("CRM_AU_UC3_AUTH_CANCEL", "LOAN:AUTH_CANCEL", createAuthCancelMachine(backend));

const PORT = Number(process.env.PORT || 3000);
app.listen(PORT, () => {
  console.log(
    `[FSM] fsm-loan-management listening on http://localhost:${PORT} (BACKEND_MODE=${backend.mode}, AUTH_PROFILE_MODE=${backend.authMode})`
  );
});
