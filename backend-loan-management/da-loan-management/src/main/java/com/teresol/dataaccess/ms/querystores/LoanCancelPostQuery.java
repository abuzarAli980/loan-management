package com.teresol.dataaccess.ms.querystores;

public final class LoanCancelPostQuery {

    public static final String LOCK_LOAN = """
            SELECT loan_no, loan_year, branch_code, account_type, customer_no, run_number, check_digit,
                   limit_no, limit_year, document_ref_no, remarks, deal_amount, no_of_days,
                   loan_option, loan_status, auth_status, grant_date
            FROM LM1.cm_loan
            WHERE loan_no = ?
              AND loan_year = ?
              AND branch_code = ?
            FOR UPDATE
            """;

    public static final String GET_BUSINESS_DATE = """
            SELECT t_date
            FROM LM1.system_date
            WHERE branch_code = ?
            """;

    public static final String GET_ACCOUNT_CURRENCY = """
            SELECT currency
            FROM LM1.account
            WHERE branch_code = ?
              AND account_type = ?
              AND customer_no = ?
              AND run_number = ?
              AND check_digit = ?
            """;

    public static final String GET_ASSET_GL = """
            SELECT iden, main_head, sub_head_1, sub_head_2, run_number, check_digit, currency
            FROM LM1.gl_account
            WHERE branch_code = ?
              AND iden = 'A'
            """;

    public static final String UPDATE_ACCOUNT_SHADOW_DEBIT = """
            UPDATE LM1.account
            SET shadow_debit = shadow_debit + ?
            WHERE branch_code = ?
              AND account_type = ?
              AND customer_no = ?
              AND run_number = ?
              AND check_digit = ?
            """;

    public static final String UPDATE_CREDIT_LIMIT = """
            UPDATE LM1.credit_limit
            SET utilized_limit = utilized_limit - ?,
                outstanding_limit = outstanding_limit + ?
            WHERE limit_no = ?
              AND limit_year = ?
              AND utilized_limit >= ?
            """;

    public static final String UPDATE_LOAN = """
            UPDATE LM1.cm_loan
            SET loan_option = 'CANCEL',
                auth_status = 'PENDING',
                auth_by = NULL,
                auth_at = NULL
            WHERE loan_no = ?
              AND loan_year = ?
              AND branch_code = ?
              AND loan_option <> 'CANCEL'
              AND loan_status = 'NEW'
              AND auth_status = 'PENDING'
            """;

    public static final String UPDATE_ASSET_GL_SHADOW_CREDIT = """
            UPDATE LM1.gl_account
            SET shadow_credit = shadow_credit + ?
            WHERE branch_code = ?
              AND iden = ?
              AND main_head = ?
              AND sub_head_1 = ?
              AND sub_head_2 = ?
              AND run_number = ?
              AND check_digit = ?
            """;

    public static final String LOCK_TRANSACTION_TABLE =
            "LOCK TABLE LM1.transaction_table IN EXCLUSIVE MODE";

    public static final String NEXT_VOUCHER_NO = """
            SELECT COALESCE(MAX(INTEGER(voucher_no)), 1000) + 1 AS next_voucher_no
            FROM LM1.transaction_table
            """;

    public static final String NEXT_HISTORY_SEQUENCE = """
            SELECT COALESCE(MAX(seq_no), 0) + 1 AS next_seq_no
            FROM LM1.cm_loan_history
            WHERE loan_no = ?
              AND loan_year = ?
            """;

    public static final String INSERT_HISTORY = """
            INSERT INTO LM1.cm_loan_history (
                loan_no, loan_year, seq_no, no_of_days, document_ref_no, remarks,
                loan_option, loan_status, auth_status, created_by, created_at,
                auth_by, auth_at, logged_at
            )
            VALUES (?, ?, ?, ?, ?, ?, 'CANCEL', ?, 'PENDING', ?, CURRENT TIMESTAMP,
                    NULL, NULL, CURRENT TIMESTAMP)
            """;

    public static final String INSERT_TRANSACTION = """
            INSERT INTO LM1.transaction_table (
                voucher_year, voucher_no, tran_no, tran_code, branch_code,
                account_type, customer_no, run_number, check_digit,
                gl_iden, gl_main_head, gl_sub_head_1, gl_sub_head_2, gl_run_number, gl_check_digit,
                amount, currency, narration_1, narration_2, narration_3, narration_4,
                status, post_date, tran_time, post_by, auth_by, auth_date
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                    CURRENT TIME, ?, NULL, NULL)
            """;

    public static final String GET_HISTORY_BY_SEQUENCE = """
            SELECT history_id, loan_no, loan_year, seq_no, no_of_days,
                   document_ref_no, remarks, loan_option, loan_status, auth_status,
                   created_by, created_at, auth_by, auth_at, logged_at
            FROM LM1.cm_loan_history
            WHERE loan_no = ?
              AND loan_year = ?
              AND seq_no = ?
            """;

    private LoanCancelPostQuery() {
    }
}
