import { mockLoanStore } from "./mockLoanStore";

const MAKER_RIGHTS = [
  "LIMIT:ASSIGN",
  "LOAN:BOOK",
  "LOAN:MODIFY",
  "LOAN:CANCEL",
  "LOAN:INQUIRE",
];

const CHECKER_RIGHTS = [
  "LOAN:INQUIRE",
  "LOAN:AUTH_BOOK",
  "LOAN:AUTH_MODIFY",
  "LOAN:AUTH_CANCEL",
  "SYSTEM:SET_DATE",
];

// Canonical seeded users matching abuzar/p_poolm_poolparam_uc1_invst_linkng/seed_db.txt
export const MOCK_USERS = [
  {
    branchCode: "1001",
    branchName: "I.I. Chundrigar Road Main Branch",
    userId: "maker01",
    userName: "Ahmed Raza",
    password: "Maker1001@123",
    userGroup: "MAKER",
    status: "ACTIVE",
    lastSignOnDate: "2026-12-21",
    allActivities: MAKER_RIGHTS,
  },
  {
    branchCode: "1001",
    branchName: "I.I. Chundrigar Road Main Branch",
    userId: "checker01",
    userName: "Sana Tariq",
    password: "Checker1001@123",
    userGroup: "CHECKER",
    status: "ACTIVE",
    lastSignOnDate: "2026-12-20",
    allActivities: CHECKER_RIGHTS,
  },
  {
    branchCode: "1002",
    branchName: "Clifton Block 4 Branch",
    userId: "maker02",
    userName: "Bilal Siddiqui",
    password: "Maker1002@123",
    userGroup: "MAKER",
    status: "ACTIVE",
    lastSignOnDate: null,
    allActivities: MAKER_RIGHTS,
  },
  {
    branchCode: "1002",
    branchName: "Clifton Block 4 Branch",
    userId: "checker02",
    userName: "Ayesha Mahmood",
    password: "Checker1002@123",
    userGroup: "CHECKER",
    status: "ACTIVE",
    lastSignOnDate: "2026-12-20",
    allActivities: CHECKER_RIGHTS,
  },
  {
    branchCode: "1002",
    branchName: "Clifton Block 4 Branch",
    userId: "maker03",
    userName: "Usman Khalid",
    password: "Inactive1002@123",
    userGroup: "MAKER",
    status: "INACTIVE",
    lastSignOnDate: "2026-12-10",
    allActivities: [],
  },
];

export function validateMockLogin({ branchCode, loginId, password }) {
  const brn = String(branchCode || "").trim().padStart(4, "0");
  const uid = String(loginId || "").trim().toLowerCase();
  const pwd = String(password || "");

  const byUser = MOCK_USERS.find((u) => u.userId.toLowerCase() === uid);
  if (!byUser) {
    return { ok: false, errorMessage: "User ID is incorrect" };
  }
  if (byUser.status !== "ACTIVE") {
    return { ok: false, errorMessage: "User account is inactive" };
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
      userName: byUser.userName,
      userGroup: byUser.userGroup,
      allActivities: [...byUser.allActivities],
      lastSignOnDate: byUser.lastSignOnDate,
      branchDate: mockLoanStore.getBranchDate(byUser.branchCode),
    },
  };
}
