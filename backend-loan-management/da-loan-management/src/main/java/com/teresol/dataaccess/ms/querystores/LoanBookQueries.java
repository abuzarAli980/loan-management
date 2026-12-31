package com.teresol.dataaccess.ms.querystores;

public class LoanBookQueries {

    private static final String BY_ACCOUNT = "WHERE branch_code = ? AND account_type = ? AND customer_no = ? " +
            "AND run_number = ? AND check_digit = ?";
    private static final String BY_CUSTOMER = "WHERE branch_code = ? AND customer_no = ?";

    public static final String GET_ACCOUNT_TITLE = "SELECT account_title, currency FROM LM1.account " + BY_ACCOUNT
            + " WITH UR";

    public static final String GET_LIMITS_INFO = "SELECT limit_amount, outstanding_limit, utilized_limit FROM LM1.credit_limit "
            +
            BY_CUSTOMER + " AND status = 'A' WITH UR";

    public static final String GET_ALL_BASE_RATE = "SELECT base_type, rate_value FROM LM1.cm_base_rate WITH UR";

    // ----- Book loan (POST) -----

    // Validations
    public static final String CHECK_MAKER = "SELECT 1 FROM LM1.app_user u " +
            "JOIN LM1.user_rights r ON r.user_id = u.user_id AND r.branch_code = u.branch_code " +
            "WHERE u.user_id = ? AND u.branch_code = ? AND u.status = 'ACTIVE' " +
            "AND u.user_group = 'MAKER' AND r.module = 'LOAN' AND r.action = 'BOOK'";

    public static final String GET_BUSINESS_DATE = "SELECT t_date FROM LM1.system_date WHERE branch_code = ?";

    public static final String GET_ACCOUNT = "SELECT status, currency FROM LM1.account " + BY_ACCOUNT;

    public static final String GET_LIMIT_FOR_BOOKING = "SELECT limit_no, limit_year, outstanding_limit FROM LM1.credit_limit "
            +
            BY_CUSTOMER + " AND status = 'A'";

    public static final String GET_BASE_RATE = "SELECT rate_id, rate_value FROM LM1.cm_base_rate " +
            "WHERE base_type = ? AND effective_date <= ? " +
            "AND (expiry_date IS NULL OR expiry_date >= ?) " +
            "ORDER BY effective_date DESC FETCH FIRST 1 ROW ONLY";

    public static final String GET_ASSET_GL = "SELECT main_head, sub_head_1, sub_head_2, run_number, check_digit " +
            "FROM LM1.gl_account WHERE branch_code = ? AND iden = 'A' AND currency = 'PKR'";

    // Numbering
    public static final String LOCK_LOAN_TABLE = "LOCK TABLE LM1.cm_loan IN EXCLUSIVE MODE";

    public static final String NEXT_LOAN_NO = "SELECT COALESCE(MAX(INTEGER(loan_no)), 0) + 1 " +
            "FROM LM1.cm_loan WHERE loan_year = ?";

    public static final String NEXT_VOUCHER_NO = "SELECT COALESCE(MAX(INTEGER(voucher_no)), 1000) + 1 " +
            "FROM LM1.transaction_table WHERE voucher_year = ?";

    // Writes
    public static final String INSERT_LOAN = "INSERT INTO LM1.cm_loan (" +
            "loan_no, loan_year, branch_code, account_type, customer_no, run_number, check_digit, " +
            "limit_no, limit_year, document_ref_no, remarks, deal_amount, no_of_days, grant_date, " +
            "maturity_date, base_rate_id, spread_rate, applicable_rate, profit_amount, " +
            "receivable_amount, created_by, created_at, loan_option, loan_status, auth_status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
            "'BOOK', 'NEW', 'PENDING')";

    public static final String INSERT_LOAN_HISTORY = "INSERT INTO LM1.cm_loan_history (" +
            "loan_no, loan_year, seq_no, no_of_days, document_ref_no, remarks, " +
            "loan_option, loan_status, auth_status, created_by, created_at, logged_at) " +
            "SELECT loan_no, loan_year, 1, no_of_days, document_ref_no, remarks, " +
            "loan_option, loan_status, auth_status, created_by, created_at, created_at " +
            "FROM LM1.cm_loan WHERE loan_no = ? AND loan_year = ?";

    public static final String UPDATE_LIMIT = "UPDATE LM1.credit_limit " +
            "SET utilized_limit = utilized_limit + ?, outstanding_limit = outstanding_limit - ? " +
            "WHERE limit_no = ? AND limit_year = ? AND status = 'A' AND outstanding_limit >= ?";

    public static final String UPDATE_ACCOUNT = "UPDATE LM1.account " +
            "SET shadow_credit = shadow_credit + ? " +
            "WHERE branch_code = ? AND account_type = ? AND customer_no = ? " +
            "AND run_number = ? AND check_digit = ? AND status = 'ACTIVE'";

    public static final String UPDATE_GL = "UPDATE LM1.gl_account " +
            "SET shadow_debit = shadow_debit + ? " +
            "WHERE branch_code = ? AND iden = 'A' AND main_head = ? AND sub_head_1 = ? " +
            "AND sub_head_2 = ? AND run_number = ? AND check_digit = ?";

    public static final String INSERT_GL_TRANSACTION = "INSERT INTO LM1.transaction_table (" +
            "voucher_year, voucher_no, tran_no, tran_code, branch_code, " +
            "gl_iden, gl_main_head, gl_sub_head_1, gl_sub_head_2, gl_run_number, gl_check_digit, " +
            "amount, narration_1, narration_2, narration_3, status, post_date, tran_time, post_by) " +
            "VALUES (?, ?, 1, '36036', ?, 'A', ?, ?, ?, ?, ?, ?, ?, ?, " +
            "'Loan disbursement debit', 'PENDING', ?, ?, ?)";

    public static final String INSERT_CUSTOMER_TRANSACTION = "INSERT INTO LM1.transaction_table (" +
            "voucher_year, voucher_no, tran_no, tran_code, branch_code, " +
            "account_type, customer_no, run_number, check_digit, " +
            "amount, narration_1, narration_2, narration_3, status, post_date, tran_time, post_by) " +
            "VALUES (?, ?, 2, '86036', ?, ?, ?, ?, ?, ?, ?, ?, " +
            "'Loan disbursement credit', 'PENDING', ?, ?, ?)";
}