package com.teresol.dataaccess.ms.querystores;

public class LimitAssignQueries {

    public static final String GET_LIMIT = "SELECT COALESCE(MAX(limit_amount), 0) AS LIMIT_AMOUNT, " +
            "COALESCE(MAX(utilized_limit), 0) AS UTILIZED_LIMIT, " +
            "COALESCE(MAX(outstanding_limit), 0) AS OUTSTANDING_LIMIT " +
            "FROM LM1.credit_limit " +
            "WHERE branch_code = ? AND customer_no = ? AND status = 'A' " +
            "WITH UR";

    private static final String BY_ACCOUNT = "WHERE branch_code = ? AND account_type = ? AND customer_no = ? " +
            "AND run_number = ? AND check_digit = ?";
    private static final String BY_CUSTOMER = "WHERE branch_code = ? AND customer_no = ?";

    public static final String FIND_ACCOUNT = "SELECT currency FROM LM1.account " + BY_ACCOUNT + " WITH UR";

    public static final String FIND_CUSTOMER =
            "SELECT 1 FROM LM1.customer " + BY_CUSTOMER + " WITH UR";

    public static final String FIND_CUSTOMER_PKR_ACCOUNT =
            "SELECT 1 FROM LM1.account " + BY_CUSTOMER + " AND currency = 'PKR' FETCH FIRST 1 ROW ONLY WITH UR";

    // Used to check the account before an update
    public static final String FIND_LIMIT = "SELECT utilized_limit, status FROM LM1.credit_limit " + BY_CUSTOMER;

    // Update: the utilized_limit condition also covers a change made after the
    // check
    public static final String UPDATE_LIMIT = "UPDATE LM1.credit_limit " +
            "SET limit_amount = CAST(? AS DECIMAL(14, 2)), " +
            "outstanding_limit = CAST(? AS DECIMAL(14, 2)) - utilized_limit " +
            BY_CUSTOMER + " AND status = 'A' AND utilized_limit <= CAST(? AS DECIMAL(14, 2))";

    public static final String LOCK_LIMIT_TABLE = "LOCK TABLE LM1.credit_limit IN EXCLUSIVE MODE";

    public static final String GET_LIMIT_YEAR = "SELECT YEAR(t_date) AS limit_year " +
            "FROM LM1.system_date WHERE branch_code = ?";

    public static final String NEXT_LIMIT_NO = "SELECT COALESCE(MAX(BIGINT(limit_no)), 0) + 1 AS next_limit_no " +
            "FROM LM1.credit_limit WHERE limit_year = ?";

    public static final String INSERT_LIMIT = "INSERT INTO LM1.credit_limit (" +
            "limit_no, limit_year, branch_code, customer_no, " +
            "limit_amount, utilized_limit, outstanding_limit, status) " +
            "VALUES (?, ?, ?, ?, ?, 0, ?, 'A')";
}
