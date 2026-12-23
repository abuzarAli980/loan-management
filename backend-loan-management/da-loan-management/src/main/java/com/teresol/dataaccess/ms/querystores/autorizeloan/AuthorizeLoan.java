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
               "WHERE l.loan_option = ? AND l.auth_status = ? " + //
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
           "    l.document_ref_no, " +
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
           "  AND l.loan_year = ?";
    }

    public String updateLoanAccountSql() {
        return "UPDATE LM1.cm_loan " +
               "SET loan_status = 'ACTIVE', auth_status = 'AUTHORIZED', " +
               "auth_by = ?, auth_at = ? " +
               "WHERE loan_no = ? AND loan_year = ? ";
    }

    public String updateTransactionSql() {
        return "UPDATE LM1.transaction_table " +
               "SET status = 'AUTHORIZED', auth_by = ?, auth_date = ? " +
               "WHERE narration_2 = ?";
    }

    public String updateGlAccountSql() {
        return "UPDATE LM1.gl_account " +
               "SET shadow_debit = shadow_debit - ?, " +
               "balance = balance - ? " +
               "WHERE branch_code = ? AND iden = ? ";
    }

    public String updateCusAccountSql() {
        return "UPDATE LM1.account " +
               "SET shadow_credit = shadow_credit - ?, " +
               "ledger_balance = ledger_balance + ? " +
               "WHERE branch_code = ? " + 
               "AND account_type = ? " +
               "AND customer_no = ? " +
               "AND run_number = ? " +
               "AND check_digit = ?";
    }

    public String modifyLoanAccountSql() {
        return "UPDATE LM1.cm_loan " +
               "SET auth_status = 'AUTHORIZED', " +
               "auth_by = ?, auth_at = ? " +
               "WHERE loan_no = ? AND loan_year = ? ";
    }

    public String updateLoanHistorySql() {
        return "UPDATE LM1.cm_loan " +
               "SET loan_status = 'ACTIVE', auth_status = 'AUTHORIZED', " +
               "auth_by = ?, auth_at = ? " +
               "WHERE loan_no = ? AND loan_year = ? ";
    }

    public String insertLoanHistorySql() {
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
}