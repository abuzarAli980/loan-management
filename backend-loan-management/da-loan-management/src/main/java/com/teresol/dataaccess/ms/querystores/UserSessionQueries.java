package com.teresol.dataaccess.ms.querystores;

public final class UserSessionQueries {

    private UserSessionQueries() {
    }

    // Pure read-only profile lookup by permanent keycloak_sub_id (never INNER JOIN user_rights)
    public static final String FIND_USER_BY_KEYCLOAK_SUB =
            "SELECT u.user_id, u.user_name, u.user_group, u.branch_code, u.status, " +
            "       u.sign_on_status, u.last_login_date, " +
            "       b.branch_name, s.t_date " +
            "FROM LM1.app_user u " +
            "INNER JOIN LM1.branch b ON b.branch_code = u.branch_code " +
            "LEFT JOIN LM1.system_date s ON s.branch_code = u.branch_code " +
            "WHERE u.keycloak_sub_id = ? " +
            "WITH UR";

    // Separate query on same Connection so users with 0 rights are never dropped
    public static final String GET_USER_RIGHTS =
            "SELECT module || ':' || action AS right_code " +
            "FROM LM1.user_rights " +
            "WHERE user_id = ? AND branch_code = ? " +
            "ORDER BY module, action " +
            "WITH UR";

    // Look up branch business date (system_date.t_date) for stamping last_login_date
    public static final String FIND_BUSINESS_DATE_BY_KEYCLOAK_SUB =
            "SELECT s.t_date " +
            "FROM LM1.app_user u " +
            "LEFT JOIN LM1.system_date s ON s.branch_code = u.branch_code " +
            "WHERE u.keycloak_sub_id = ? " +
            "WITH UR";

    // Atomic sign-on update (active users only; uses branch business date + current time)
    public static final String UPDATE_SIGN_ON =
            "UPDATE LM1.app_user " +
            "SET sign_on_status = 'LOGGED_IN', " +
            "    last_login_date = ? " +
            "WHERE keycloak_sub_id = ? AND status = 'ACTIVE'";

    // Atomic sign-off update (intentionally allows inactive users to sign off cleanly)
    public static final String UPDATE_SIGN_OFF =
            "UPDATE LM1.app_user " +
            "SET sign_on_status = 'LOGGED_OUT' " +
            "WHERE keycloak_sub_id = ?";

    public static final String FIND_SESSION_SUMMARY =
            "SELECT user_id, status, sign_on_status, last_login_date " +
            "FROM LM1.app_user " +
            "WHERE keycloak_sub_id = ? " +
            "WITH UR";
}
