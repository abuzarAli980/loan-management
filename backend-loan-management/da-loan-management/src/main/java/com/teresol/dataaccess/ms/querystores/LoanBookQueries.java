package com.teresol.dataaccess.ms.querystores;

public class LoanBookQueries {

    private static final String BY_ACCOUNT = "WHERE branch_code = ? AND account_type = ? AND customer_no = ? " +
            "AND run_number = ? AND check_digit = ?";

    public static final String GET_ACCOUNT_TITLE = "SELECT account_title, currency FROM LM1.account " + BY_ACCOUNT
            + " WITH UR";

    public static final String GET_LIMITS_INFO = "SELECT limit_amount, outstanding_limit, utilized_limit FROM LM1.credit_limit "
            +
            BY_ACCOUNT + " AND status = 'A' WITH UR";

    public static final String GET_ALL_BASE_RATE = "SELECT base_type, rate_value FROM LM1.cm_base_rate WITH UR";
}