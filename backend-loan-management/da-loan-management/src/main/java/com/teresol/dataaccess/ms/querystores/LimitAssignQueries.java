package com.teresol.dataaccess.ms.querystores;

public class LimitAssignQueries {

    private static final String BY_ACCOUNT = "WHERE branch_code = ? AND account_type = ? AND customer_no = ? " +
            "AND run_number = ? AND check_digit = ?";

    // Used to check the account before an update
    public static final String FIND_LIMIT = "SELECT utilized_limit, status FROM LM1.credit_limit " + BY_ACCOUNT;

    // Update: the utilized_limit condition also covers a change made after the
    // check
    public static final String UPDATE_LIMIT = "UPDATE LM1.credit_limit " +
            "SET limit_amount = CAST(? AS DECIMAL(14, 2)), " +
            "outstanding_limit = CAST(? AS DECIMAL(14, 2)) - utilized_limit " +
            BY_ACCOUNT + " AND status = 'A' AND utilized_limit <= CAST(? AS DECIMAL(14, 2))";
}
