export function formatStatusDate(isoDate) {
  if (!isoDate) return "";
  const [year, month, day] = isoDate.split("-");
  if (!year || !month || !day) return isoDate;
  const dateObj = new Date(Number(year), Number(month) - 1, Number(day));
  const weekday = dateObj.toLocaleDateString("en-US", { weekday: "long" });
  return `${weekday} - ${day}/${month}/${year}`;
}

export function formatIsoToDisplay(isoDate) {
  if (!isoDate) return "";
  const [year, month, day] = isoDate.split("-");
  return year && month && day ? `${day}/${month}/${year}` : isoDate;
}

export function getSessionFooter(store) {
  const headers = store.getters.getHeaders || {};
  const branch = headers.loginBranch || "0000";
  const userId = headers.loginUserId || "GUEST";
  return {
    versionText: process.env.VUE_APP_APPVERSION || "",
    statusDate: formatStatusDate(headers.loginBranchDate),
    statusUser: `${branch} - ${userId}`,
    statusHint: "Press SPACE BAR to proceed ...",
  };
}