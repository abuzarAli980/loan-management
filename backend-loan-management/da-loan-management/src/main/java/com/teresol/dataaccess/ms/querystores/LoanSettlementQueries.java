package com.teresol.dataaccess.ms.querystores;

public final class LoanSettlementQueries {

    public static final String GET_MATURED_ACTIVE_LOANS = """
            SELECT loan_no, loan_year, branch_code, account_type, customer_no, run_number, check_digit,
                   deal_amount, profit_amount, receivable_amount, maturity_date, no_of_days,
                   document_ref_no, remarks, loan_option, auth_status
            FROM LM1.cm_loan
            WHERE branch_code = ?
              AND loan_status = 'ACTIVE'
              AND maturity_date <= ?
            ORDER BY loan_year, loan_no
            FOR UPDATE
            """;

    public static final String GET_CUSTOMER_ACCOUNT = """
            SELECT status, currency, ledger_balance
            FROM LM1.account
            WHERE branch_code = ?
              AND account_type = ?
              AND customer_no = ?
              AND run_number = ?
              AND check_digit = ?
            FOR UPDATE
            """;

    public static final String GET_GL_ACCOUNT = """
            SELECT iden, main_head, sub_head_1, sub_head_2, run_number, check_digit, currency, balance
            FROM LM1.gl_account
            WHERE branch_code = ?
              AND iden = ?
              AND currency = ?
            FOR UPDATE
            """;

    public static final String UPDATE_CUSTOMER_BALANCE = """
            UPDATE LM1.account
            SET ledger_balance = ?, hash_balance = ?
            WHERE branch_code = ?
              AND account_type = ?
              AND customer_no = ?
              AND run_number = ?
              AND check_digit = ?
              AND status = 'ACTIVE'
              AND ledger_balance >= ?
            """;

    public static final String UPDATE_GL_BALANCE = """
            UPDATE LM1.gl_account
            SET balance = balance + ?
            WHERE branch_code = ?
              AND iden = ?
              AND main_head = ?
              AND sub_head_1 = ?
              AND sub_head_2 = ?
              AND run_number = ?
              AND check_digit = ?
              AND currency = ?
            """;

    public static final String UPDATE_LOAN_STATUS = """
            UPDATE LM1.cm_loan
            SET loan_status = 'PAID'
            WHERE loan_no = ?
              AND loan_year = ?
              AND branch_code = ?
              AND loan_status = 'ACTIVE'
              AND maturity_date <= ?
            """;

    public static final String NEXT_VOUCHER_NO = """
            SELECT COALESCE(MAX(INTEGER(voucher_no)), 1000) + 1 AS next_voucher_no
            FROM LM1.transaction_table
            WHERE voucher_year = ?
            """;

    public static final String NEXT_TRAN_NO = """
            SELECT COALESCE(MAX(tran_no), 0) + 1 AS next_tran_no
            FROM LM1.transaction_table
            WHERE narration_2 = ?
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
            SELECT loan_no, loan_year, ?, no_of_days, document_ref_no, remarks,
                   loan_option, 'PAID', auth_status, created_by, created_at,
                   auth_by, auth_at, CURRENT TIMESTAMP
            FROM LM1.cm_loan
            WHERE loan_no = ?
              AND loan_year = ?
              AND branch_code = ?
            """;

    public static final String INSERT_TRANSACTION = """
            INSERT INTO LM1.transaction_table (
                voucher_year, voucher_no, tran_no, tran_code, branch_code,
                account_type, customer_no, run_number, check_digit,
                gl_iden, gl_main_head, gl_sub_head_1, gl_sub_head_2, gl_run_number, gl_check_digit,
                amount, currency, narration_1, narration_2, narration_3, narration_4,
                status, post_date, tran_time, post_by, auth_by, auth_date
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'AUTHORIZED', ?,
                    CURRENT TIME, ?, ?, CURRENT TIMESTAMP)
            """;

    public static final String LOCK_TRANSACTION_TABLE =
            "LOCK TABLE LM1.transaction_table IN EXCLUSIVE MODE";

    public static final String GET_SETTLEMENT_VOUCHER_ENTRIES = """
            SELECT t.tran_code, t.voucher_no, t.voucher_year, t.tran_no,
                   t.account_type, t.customer_no, t.run_number, t.check_digit, a.account_title,
                   t.gl_iden, t.gl_main_head, t.gl_sub_head_1, t.gl_sub_head_2,
                   t.gl_run_number, t.gl_check_digit, g.gl_title,
                   COALESCE(t.currency, a.currency, g.currency) AS currency,
                   t.amount AS deal_amount
            FROM LM1.transaction_table AS t
            LEFT JOIN LM1.account AS a
              ON t.branch_code = a.branch_code
             AND t.account_type = a.account_type
             AND t.customer_no = a.customer_no
             AND t.run_number = a.run_number
             AND t.check_digit = a.check_digit
            LEFT JOIN LM1.gl_account AS g
              ON t.branch_code = g.branch_code
             AND t.gl_iden = g.iden
             AND t.gl_main_head = g.main_head
             AND t.gl_sub_head_1 = g.sub_head_1
             AND t.gl_sub_head_2 = g.sub_head_2
             AND t.gl_run_number = g.run_number
             AND t.gl_check_digit = g.check_digit
            WHERE t.voucher_year = ?
              AND t.voucher_no = ?
              AND t.status = 'AUTHORIZED'
              AND t.narration_3 LIKE 'Loan settlement%'
            ORDER BY t.tran_no
            """;

    private LoanSettlementQueries() {
    }
}
