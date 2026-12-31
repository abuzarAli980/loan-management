package com.teresol.dataaccess.ms.querystores.autorizeloan;

import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public class AuthorizeLoan {
    
    public String getLoanListSql() {
        return "SELECT\n" + //
                        "    l.loan_no,\n" + //
                        "    l.loan_year,\n" + //
                        "    a.account_title,\n" + //
                        "    a.currency,\n" + //
                        "    l.branch_code,\n" + //
                        "    l.account_type,\n" + //
                        "    l.customer_no,\n" + //
                        "    l.run_number,\n" + //
                        "    l.check_digit,\n" + //
                        "    l.deal_amount,\n" + //
                        "    l.auth_status\n" + //
                        "FROM LM1.cm_loan AS l\n" + //
                        "INNER JOIN LM1.account AS a\n" + //
                        "    ON l.branch_code  = a.branch_code\n" + //
                        "   AND l.account_type = a.account_type\n" + //
                        "   AND l.customer_no  = a.customer_no\n" + //
                        "   AND l.run_number   = a.run_number\n" + //
                        "   AND l.check_digit  = a.check_digit " +
               "WHERE l.branch_code = ? AND l.loan_option = ? AND l.auth_status = ? " + //
                        "ORDER BY l.loan_no, l.loan_year";
    }

    public String getGlAccountsSql() {
        return "SELECT\n" + //
                        "    iden,\n" + //
                        "    main_head,\n" + //
                        "    sub_head_1,\n" + //
                        "    sub_head_2,\n" + //
                        "    run_number,\n" + //
                        "    check_digit\n" + //
                        "FROM LM1.gl_account\n" + //
                        "WHERE branch_code = ? ";
    }

    public String getLoanInfoSql() {
    return "SELECT " +
           "    l.loan_no, " +
           "    l.loan_year, " +
           "    cl.limit_amount, " +
           "    cl.outstanding_limit AS outstanding_amount, " +
           "    l.grant_date, " +
           "    l.deal_amount, " +
           "    l.document_ref_no AS doc_ref_no, " +
           "    l.remarks, " +
           "    l.accrual_markup, " +
           "    l.no_of_days, " +
           "    l.maturity_date, " +
           "    br.base_type, " +
           "    br.rate_value, " +
           "    l.spread_rate, " +
           "    l.applicable_rate, " +
           "    l.profit_amount, " +
           "    l.receivable_amount " +
           "FROM LM1.cm_loan AS l " +
           "INNER JOIN LM1.credit_limit AS cl " +
           "    ON l.limit_no = cl.limit_no " +
           "   AND l.limit_year = cl.limit_year " +
           "INNER JOIN LM1.cm_base_rate AS br " +
           "    ON l.base_rate_id = br.rate_id " +
           "WHERE l.loan_no = ? " +
           "  AND l.loan_year = ? " +
           "  AND l.branch_code = ?";
    }

    public String getLoanBranchCodeSql() {
        return "SELECT branch_code FROM LM1.cm_loan WHERE loan_no = ? AND loan_year = ?";
    }

    // Authorize Book Loan SQL Queries
    
    public String authorizeBookLoanUpdateLoanSql() {
        return "UPDATE LM1.cm_loan " +
               "SET loan_status = 'ACTIVE', auth_status = 'AUTHORIZED', " +
               "auth_by = ?, auth_at = ? " +
               "WHERE loan_no = ? AND loan_year = ? ";
    }

    public String authorizeBookLoanInsertHistorySql() {
        return "INSERT INTO LM1.cm_loan_history ( " +
                "loan_no, loan_year, seq_no, no_of_days, document_ref_no, remarks, " +
                "loan_option, loan_status, auth_status, created_by, created_at, " +
                "auth_by, auth_at, logged_at " +
                ") " +
                "SELECT " +
                "l.loan_no, " +
                "l.loan_year, " +
                "(SELECT COALESCE(MAX(h2.seq_no), 0) + 1 " +
                "FROM LM1.cm_loan_history AS h2 " +
                "WHERE h2.loan_no = l.loan_no " +
                "AND h2.loan_year = l.loan_year), " +
                "l.no_of_days, " +
                "l.document_ref_no, " +
                "l.remarks, " +
                "'BOOK', " +
                "'ACTIVE', " +
                "'AUTHORIZED', " +
                "l.created_by, " +
                "l.created_at, " +
                "l.auth_by, " +
                "l.auth_at, " +
                "? " +
                "FROM LM1.cm_loan AS l " +
                "WHERE l.loan_no = ? AND l.loan_year = ?";
    }

    public String authorizeBookLoanUpdateTransactionSql() {
        return "UPDATE LM1.transaction_table " +
               "SET status = 'AUTHORIZED', auth_by = ?, auth_date = ? " +
               "WHERE narration_2 = ? AND tran_no IN (1,2)";
    }

    public String getVoucherEntriesSql() {
        return "SELECT t.tran_code, t.voucher_no, t.voucher_year, t.tran_no, " +
               "t.account_type, t.customer_no, t.run_number, t.check_digit, a.account_title, " +
               "t.gl_iden, t.gl_main_head, t.gl_sub_head_1, t.gl_sub_head_2, " +
               "t.gl_run_number, t.gl_check_digit, g.gl_title, " +
               "COALESCE(t.currency, a.currency, g.currency) AS currency, t.amount AS deal_amount " +
               "FROM LM1.transaction_table AS t " +
               "LEFT JOIN LM1.account AS a " +
               "ON t.branch_code = a.branch_code AND t.account_type = a.account_type " +
               "AND t.customer_no = a.customer_no AND t.run_number = a.run_number " +
               "AND t.check_digit = a.check_digit " +
               "LEFT JOIN LM1.gl_account AS g " +
               "ON t.branch_code = g.branch_code AND t.gl_iden = g.iden " +
               "AND t.gl_main_head = g.main_head AND t.gl_sub_head_1 = g.sub_head_1 " +
               "AND t.gl_sub_head_2 = g.sub_head_2 AND t.gl_run_number = g.run_number " +
               "AND t.gl_check_digit = g.check_digit " +
               "WHERE t.narration_2 = ? AND t.tran_no IN (1,2) " +
               "ORDER BY t.tran_no";
    }

    public String authorizeBookLoanGetGlAccountSql() {
        return "SELECT iden, main_head, sub_head_1, sub_head_2, run_number, check_digit, balance " +
               "FROM LM1.gl_account " +
               "WHERE branch_code = ? AND iden = ? FOR UPDATE";
    }

    public String authorizeBookLoanUpdateGlAccountSql() {
        return "UPDATE LM1.gl_account " +
               "SET shadow_debit = shadow_debit - ?, " +
               "balance = ?, hash_balance = ? " +
               "WHERE branch_code = ? AND iden = ? ";
    }

    public String authorizeBookLoanGetCustomerAccountBalanceSql() {
        return "SELECT ledger_balance FROM LM1.account " +
               "WHERE branch_code = ? AND account_type = ? " +
               "AND customer_no = ? AND run_number = ? " +
               "AND check_digit = ? FOR UPDATE";
    }

    public String authorizeBookLoanUpdateCustomerAccountSql() {
        return "UPDATE LM1.account " +
               "SET shadow_credit = shadow_credit - ?, " +
               "ledger_balance = ?, hash_balance = ? " +
               "WHERE branch_code = ? " + 
               "AND account_type = ? " +
               "AND customer_no = ? " +
               "AND run_number = ? " +
               "AND check_digit = ?";
    }

    // Authorize Modify Loan SQL Queries

    public String authorizeModifyLoanUpdateLoanSql() {
        return "UPDATE LM1.cm_loan " +
               "SET auth_status = 'AUTHORIZED', " +
               "auth_by = ?, auth_at = ? " +
               "WHERE loan_no = ? AND loan_year = ? " +
               "AND UPPER(loan_option) = 'MODIFY' " +
               "AND UPPER(loan_status) = 'ACTIVE' " +
               "AND UPPER(auth_status) = 'PENDING'";
    }

    public String authorizeModifyLoanInsertHistorySql() {
        return "INSERT INTO LM1.cm_loan_history ( " +
                "loan_no, loan_year, seq_no, no_of_days, document_ref_no, remarks, " +
                "loan_option, loan_status, auth_status, created_by, created_at, " +
                "auth_by, auth_at, logged_at " +
                ") " +
                "SELECT " +
                "l.loan_no, " +
                "l.loan_year, " +
                "(SELECT COALESCE(MAX(h2.seq_no), 0) + 1 " +
                "FROM LM1.cm_loan_history AS h2 " +
                "WHERE h2.loan_no = l.loan_no " +
                "AND h2.loan_year = l.loan_year), " +
                "?, " +
                "?, " +
                "?, " +
                "'MODIFY', " +
                "'ACTIVE', " +
                "'AUTHORIZED', " +
                "l.created_by, " +
                "l.created_at, " +
                "?, " +
                "?, " +
                "? " +
                "FROM LM1.cm_loan AS l " +
                "WHERE l.loan_no = ? AND l.loan_year = ?";
    }

    // Authorize Cancel Loan SQL Queries

    public String authorizeCancelLoanInsertHistorySql() {
        return "INSERT INTO LM1.cm_loan_history ( " +
                "loan_no, loan_year, seq_no, no_of_days, document_ref_no, remarks, " +
                "loan_option, loan_status, auth_status, created_by, created_at, " +
                "auth_by, auth_at, logged_at " +
                ") " +
                "SELECT " +
                "l.loan_no, " +
                "l.loan_year, " +
                "(SELECT COALESCE(MAX(h2.seq_no), 0) + 1 " +
                "FROM LM1.cm_loan_history AS h2 " +
                "WHERE h2.loan_no = l.loan_no " +
                "AND h2.loan_year = l.loan_year), " +
                "?, " +
                "?, " +
                "?, " +
                "'CANCEL', " +
                "'CANCELLED', " +
                "'AUTHORIZED', " +
                "l.created_by, " +
                "l.created_at, " +
                "?, " +
                "?, " +
                "? " +
                "FROM LM1.cm_loan AS l " +
                "WHERE l.loan_no = ? AND l.loan_year = ?";
    }

    public String authorizeCancelLoanUpdateLoanSql() {
        return "UPDATE LM1.cm_loan " +
            "SET loan_status = 'CANCELLED', auth_status = 'AUTHORIZED', " +
            "auth_by = ?, auth_at = ? " +
            "WHERE loan_no = ? AND loan_year = ?";
    }

    public String authorizeCancelLoanUpdateGlAccountSql() {
        return "UPDATE LM1.gl_account " +
            "SET shadow_credit = shadow_credit - ?, shadow_debit = shadow_debit - ? " +
            "WHERE branch_code = ? AND iden = ?";
    }

    public String authorizeCancelLoanUpdateAccountSql() {
        return "UPDATE LM1.account " +
            "SET shadow_debit = shadow_debit - ?, shadow_credit = shadow_credit - ? " +
            "WHERE branch_code = ? AND account_type = ? " +
            "AND customer_no = ? AND run_number = ? " +
            "AND check_digit = ?";
    }

    public String authorizeCancelLoanUpdateTransactionSql() {
        return "UPDATE LM1.transaction_table " +
            "SET status = 'CANCELLED', " +
            "auth_by = ?, " +
            "auth_date = ? " +
            "WHERE narration_2 = ? AND tran_no IN (1,2,3,4) AND status = 'PENDING'";
    }

    // Reject Book Loan SQL Queries

    public String rejectBookLoanInsertHistorySql() {
        return "INSERT INTO LM1.cm_loan_history ( " +
                "loan_no, loan_year, seq_no, no_of_days, document_ref_no, remarks, " +
                "loan_option, loan_status, auth_status, created_by, created_at, " +
                "auth_by, auth_at, logged_at " +
                ") " +
                "SELECT " +
                "l.loan_no, " +
                "l.loan_year, " +
                "(SELECT COALESCE(MAX(h2.seq_no), 0) + 1 " +
                "FROM LM1.cm_loan_history AS h2 " +
                "WHERE h2.loan_no = l.loan_no " +
                "AND h2.loan_year = l.loan_year), " +
                "?, " +
                "?, " +
                "?, " +
                "'BOOK', " +
                "'CANCELLED', " +
                "'REJECTED', " +
                "l.created_by, " +
                "l.created_at, " +
                "?, " +
                "?, " +
                "? " +
                "FROM LM1.cm_loan AS l " +
                "WHERE l.loan_no = ? AND l.loan_year = ?";
    }
    
    public String rejectBookLoanUpdateLoanSql() {
        return "UPDATE LM1.cm_loan " +
            "SET auth_status = 'REJECTED', loan_status = 'CANCELLED', auth_by = ?, auth_at = ? " +
            "WHERE loan_no = ? AND loan_year = ?";
    }

    public String rejectBookLoanUpdateGlAccountSql() {
        return "UPDATE LM1.gl_account " +
            "SET shadow_debit = shadow_debit - ? " +
            "WHERE branch_code = ? AND iden = ?";
    }

    public String rejectBookLoanUpdateAccountSql() {
        return "UPDATE LM1.account " +
            "SET shadow_credit = shadow_credit - ? " +
            "WHERE branch_code = ? AND account_type = ? " +
            "AND customer_no = ? AND run_number = ? " +
            "AND check_digit = ?";
    }

    public String rejectBookLoanUpdateTransactionSql() {
        return "UPDATE LM1.transaction_table " +
            "SET status = 'REJECTED', " +
            "auth_by = ?, " +
            "auth_date = ? " +
            "WHERE narration_2 = ? AND tran_no IN (1,2)";
    }

    public String rejectBookLoanUpdateCreditLimitSql() {
        return "UPDATE LM1.credit_limit " +
            "SET utilized_limit = utilized_limit - ?, " +
            "outstanding_limit = outstanding_limit + ? " +
            "WHERE branch_code = ? AND customer_no = ?";
    }

    // Reject Modify Loan SQL Queries

    public String rejectModifyLoanLockSql() {
        return "SELECT loan_option, loan_status, auth_status, grant_date, deal_amount, applicable_rate " +
                "FROM LM1.cm_loan " +
                "WHERE loan_no = ? AND loan_year = ? " +
                "FOR UPDATE";
    }

    public String rejectModifyLoanLastAuthorizedHistorySql() {
        return "SELECT no_of_days, document_ref_no, remarks " +
                "FROM LM1.cm_loan_history " +
                "WHERE loan_no = ? AND loan_year = ? " +
                "AND UPPER(loan_option) IN ('BOOK', 'MODIFY') " +
                "AND UPPER(loan_status) = 'ACTIVE' " +
                "AND UPPER(auth_status) = 'AUTHORIZED' " +
                "ORDER BY seq_no DESC " +
                "FETCH FIRST 1 ROW ONLY";
    }

    public String rejectModifyLoanInsertHistorySql() {
        return "INSERT INTO LM1.cm_loan_history ( " +
                "loan_no, loan_year, seq_no, no_of_days, document_ref_no, remarks, " +
                "loan_option, loan_status, auth_status, created_by, created_at, " +
                "auth_by, auth_at, logged_at " +
                ") " +
                "SELECT " +
                "l.loan_no, " +
                "l.loan_year, " +
                "(SELECT COALESCE(MAX(h2.seq_no), 0) + 1 " +
                "FROM LM1.cm_loan_history AS h2 " +
                "WHERE h2.loan_no = l.loan_no " +
                "AND h2.loan_year = l.loan_year), " +
                "l.no_of_days, " +
                "l.document_ref_no, " +
                "l.remarks, " +
                "'MODIFY', " +
                "'ACTIVE', " +
                "'REJECTED', " +
                "l.created_by, " +
                "l.created_at, " +
                "?, " +
                "?, " +
                "? " +
                "FROM LM1.cm_loan AS l " +
                "WHERE l.loan_no = ? AND l.loan_year = ? " +
                "AND UPPER(l.loan_option) = 'MODIFY' " +
                "AND UPPER(l.loan_status) = 'ACTIVE' " +
                "AND UPPER(l.auth_status) = 'PENDING'";
    }
    
    public String rejectModifyLoanUpdateLoanSql() {
        return "UPDATE LM1.cm_loan " +
            "SET no_of_days = ?, maturity_date = ?, profit_amount = ?, receivable_amount = ?, " +
            "document_ref_no = ?, remarks = ?, auth_status = 'REJECTED', auth_by = ?, auth_at = ? " +
            "WHERE loan_no = ? AND loan_year = ? " +
            "AND UPPER(loan_option) = 'MODIFY' " +
            "AND UPPER(loan_status) = 'ACTIVE' " +
            "AND UPPER(auth_status) = 'PENDING'";
    }

    // Reject Cancel Loan SQL Queries

    public String rejectCancelLoanInsertHistorySql() {
        return "INSERT INTO LM1.cm_loan_history ( " +
                "loan_no, loan_year, seq_no, no_of_days, document_ref_no, remarks, " +
                "loan_option, loan_status, auth_status, created_by, created_at, " +
                "auth_by, auth_at, logged_at " +
                ") " +
                "SELECT " +
                "l.loan_no, " +
                "l.loan_year, " +
                "(SELECT COALESCE(MAX(h2.seq_no), 0) + 1 " +
                "FROM LM1.cm_loan_history AS h2 " +
                "WHERE h2.loan_no = l.loan_no " +
                "AND h2.loan_year = l.loan_year), " +
                "?, " +
                "?, " +
                "?, " +
                "'CANCEL', " +
                "'NEW', " +
                "'REJECTED', " +
                "l.created_by, " +
                "l.created_at, " +
                "?, " +
                "?, " +
                "? " +
                "FROM LM1.cm_loan AS l " +
                "WHERE l.loan_no = ? AND l.loan_year = ?";
    }

    public String rejectCancelLoanUpdateLoanSql() {
        return "UPDATE LM1.cm_loan " +
            "SET loan_status = 'NEW', loan_option = 'BOOK', auth_status = 'PENDING', " +
            "auth_by = NULL, auth_at = NULL " +
            "WHERE loan_no = ? AND loan_year = ?";
    }

    public String rejectCancelLoanUpdateGlAccountSql() {
        return "UPDATE LM1.gl_account " +
            "SET shadow_credit = shadow_credit - ? " +
            "WHERE branch_code = ? AND iden = ?";
    }

    public String rejectCancelLoanUpdateAccountSql() {
        return "UPDATE LM1.account " +
            "SET shadow_debit = shadow_debit - ? " +
            "WHERE branch_code = ? AND account_type = ? " +
            "AND customer_no = ? AND run_number = ? " +
            "AND check_digit = ?";
    }

    public String rejectCancelLoanUpdateTransactionSql() {
        return "UPDATE LM1.transaction_table " +
            "SET status = 'CANCELLED', " +
            "auth_by = ?, " +
            "auth_date = ? " +
            "WHERE narration_2 = ? AND tran_no IN (3,4) AND status = 'PENDING'";
    }

    public String rejectCancelLoanUpdateCreditLimitSql() {
        return "UPDATE LM1.credit_limit " +
            "SET utilized_limit = utilized_limit + ?, " +
            "outstanding_limit = outstanding_limit - ? " +
            "WHERE branch_code = ? AND customer_no = ?";
    }
}