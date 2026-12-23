package com.teresol.dataaccess.ms.querystores;

public class LimitAssignQueries {

    // Read
    public static final String GET_LIMIT = "SELECT COALESCE(MAX(limit_amount), 0) AS LIMIT_AMOUNT, " +
            "COALESCE(MAX(utilized_limit), 0) AS UTILIZED_LIMIT, " +
            "COALESCE(MAX(outstanding_limit), 0) AS OUTSTANDING_LIMIT " +
            "FROM LM1.credit_limit " +
            "WHERE branch_code = ? AND account_type = ? AND customer_no = ? " +
            "AND run_number = ? AND check_digit = ? AND status = 'A' " +
            "WITH UR";
}