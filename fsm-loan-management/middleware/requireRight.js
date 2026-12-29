"use strict";

// Middleware 2: Loads the authenticated user's operational profile (branchCode,
// branchName, userId, branchDate, lastSignOnDate, allActivities / user_rights)
// from the backend adapter and verifies the user is allowed to execute the
// requested UseCase right.
//
// Important security principle:
//   `branchCode` and `userId` ALWAYS come from this trusted profile lookup —
//   never from request body fields sent by the browser.

function requireRight(backend, requiredRight) {
  return async (req, res, next) => {
    try {
      const profile = await backend.getUserProfile(req.auth);
      req.sessionUser = profile;

      // Always allow KILL / EXIT / BACK cleanup transitions without blocking
      const transition = String(req.body?.transition || "");
      const isCleanup =
        transition === "KILL" ||
        transition.endsWith("_EXIT_BTN") ||
        transition.endsWith("_BACK_BTN");

      if (
        !isCleanup &&
        requiredRight &&
        (!Array.isArray(profile.allActivities) ||
          !profile.allActivities.includes(requiredRight))
      ) {
        return res.status(403).json({
          mBoolean: true,
          errorMessage: "You are not authorized to perform this activity",
        });
      }

      return next();
    } catch (err) {
      const status = err.httpStatus || 403;
      return res.status(status).json({
        mBoolean: true,
        errorMessage: err.message || "User profile not found or inactive",
      });
    }
  };
}

module.exports = { requireRight };
