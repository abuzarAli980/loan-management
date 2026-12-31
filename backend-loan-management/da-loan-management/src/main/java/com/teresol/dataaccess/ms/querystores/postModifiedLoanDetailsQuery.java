package com.teresol.dataaccess.ms.querystores;

public final class postModifiedLoanDetailsQuery {

    public static final String LOCK_LOAN = """
            SELECT loan_no, loan_year, loan_option, loan_status, auth_status,
                   grant_date, deal_amount, applicable_rate
            FROM LM1.cm_loan
            WHERE loan_no = ?
              AND loan_year = ?
              AND branch_code = ?
            FOR UPDATE
            """;

    public static final String UPDATE_LOAN = """
            UPDATE LM1.cm_loan
            SET no_of_days = ?,
                maturity_date = ?,
                profit_amount = ?,
                receivable_amount = ?,
                loan_option = 'MODIFY',
                auth_status = 'PENDING',
                auth_by = NULL,
                auth_at = NULL,
                document_ref_no = ?,
                remarks = ?
            WHERE loan_no = ?
              AND loan_year = ?
              AND branch_code = ?
              AND UPPER(loan_option) <> 'CANCEL'
              AND UPPER(loan_status) NOT IN ('CANCELLED', 'NEW')
              AND UPPER(COALESCE(auth_status, '')) <> 'PENDING'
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
            VALUES (?, ?, ?, ?, ?, ?, 'MODIFY', ?, 'PENDING', ?, ?,
                    NULL, NULL, ?)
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

    private postModifiedLoanDetailsQuery() {
    }
}
