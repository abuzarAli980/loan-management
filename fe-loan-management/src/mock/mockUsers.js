export const MOCK_USERS = [
  {
    branchCode: "0001",
    branchName: "KARACHI MAIN-0001",
    userId: "TSTING",
    password: "123",
    role: "MAKER",
    lastSignOnDate: "2026-12-14",
  },
  {
    branchCode: "0001",
    branchName: "KARACHI MAIN-0001",
    userId: "AUTH01",
    password: "123",
    role: "AUTHORIZER",
    lastSignOnDate: "2026-12-14",
  },
  {
    branchCode: "5016",
    branchName: "MULTAN-5016",
    userId: "TSTING",
    password: "123",
    role: "MAKER",
    lastSignOnDate: "2026-12-10",
  },
];

export function getTodayIsoDate() {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, "0");
  const d = String(now.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

export function validateMockLogin({ branchCode, loginId, password }) {
  const brn = String(branchCode || "").trim().padStart(4, "0");
  const uid = String(loginId || "").trim().toUpperCase();
  const pwd = String(password || "");

  const byUser = MOCK_USERS.find((u) => u.userId.toUpperCase() === uid);
  if (!byUser) {
    return { ok: false, errorMessage: "User ID is incorrect" };
  }
  if (byUser.branchCode !== brn) {
    return { ok: false, errorMessage: "Invalid Branch Code for this User ID" };
  }
  if (byUser.password !== pwd) {
    return { ok: false, errorMessage: "User Password is incorrect" };
  }

  return {
    ok: true,
    user: {
      branchCode: byUser.branchCode,
      branchName: byUser.branchName,
      userId: byUser.userId,
      role: byUser.role,
      lastSignOnDate: byUser.lastSignOnDate,
      branchDate: getTodayIsoDate(),
    },
  };
}