"use strict";

// Middleware 1: Cryptographically verifies the Keycloak Bearer JWT using RS256 JWKS.
// Attaches `req.auth` so downstream middleware, FSM sessions, and CAPI forwarding
// have trusted identity claims (sub, username, sid, roles, rawToken, loggingId).

let jwksPromise = null;
let joseModulePromise = null;

function getJose() {
  if (!joseModulePromise) {
    joseModulePromise = import("jose");
  }
  return joseModulePromise;
}

async function getJwks() {
  if (!jwksPromise) {
    const { createRemoteJWKSet } = await getJose();
    const jwksUri =
      process.env.KEYCLOAK_JWKS_URI ||
      `${process.env.KEYCLOAK_ISSUER}/protocol/openid-connect/certs`;
    jwksPromise = createRemoteJWKSet(new URL(jwksUri));
  }
  return jwksPromise;
}

async function verifyJwt(req, res, next) {
  const authHeader = req.headers.authorization || "";
  if (!authHeader.startsWith("Bearer ")) {
    return res.status(401).json({
      mBoolean: true,
      errorMessage: "Missing or invalid Authorization Bearer token",
    });
  }

  const rawToken = authHeader.slice(7).trim();
  if (!rawToken) {
    return res.status(401).json({
      mBoolean: true,
      errorMessage: "Empty Authorization Bearer token",
    });
  }

  try {
    const { jwtVerify } = await getJose();
    const jwks = await getJwks();
    const { payload } = await jwtVerify(rawToken, jwks, {
      issuer: process.env.KEYCLOAK_ISSUER,
    });

    req.auth = {
      sub: payload.sub,
      username: payload.preferred_username,
      sid: payload.sid || payload.sub,
      roles: payload.realm_access?.roles || [],
      rawToken,
      loggingId: req.headers["x-logging-id"] || "",
    };

    return next();
  } catch (err) {
    console.error("[verifyJwt] Token verification failed:", err.message);
    return res.status(401).json({
      mBoolean: true,
      errorMessage: "You Are Not Authorize To Perform This Activity",
    });
  }
}

module.exports = { verifyJwt };
