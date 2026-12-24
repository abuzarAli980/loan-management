package com.teresol.dataaccess.ms.querystores;

import java.util.HashMap;
import java.util.Map;
import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public final class getLoanDetailsQuery {

    private static final String LOAN_QUERY = """
            SELECT l.loan_no, l.loan_year, l.loan_status,
                   l.account_type || l.customer_no || l.run_number || l.check_digit AS account_no,
                   a.account_title, a.currency,
                   cl.limit_amount, cl.utilized_limit,
                   l.grant_date, l.document_ref_no, l.remarks, l.deal_amount,
                   l.accrual_markup, l.no_of_days, l.maturity_date, l.loan_option,
                   br.base_type, br.rate_value, l.spread_rate, l.applicable_rate,
                   l.profit_amount, l.receivable_amount, l.branch_code
            FROM LM1.cm_loan l
            JOIN LM1.account a
              ON a.branch_code = l.branch_code
             AND a.account_type = l.account_type
             AND a.customer_no = l.customer_no
             AND a.run_number = l.run_number
             AND a.check_digit = l.check_digit
            JOIN LM1.credit_limit cl
              ON cl.limit_no = l.limit_no
             AND cl.limit_year = l.limit_year
            JOIN LM1.cm_base_rate br
              ON br.rate_id = l.base_rate_id
            WHERE l.loan_no = ?
              AND l.loan_year = ?
            """;

    private static final String ASSET_GL_QUERY = """
            SELECT DISTINCT g.iden, g.main_head, g.sub_head_1, g.sub_head_2,
                            g.run_number, g.check_digit
            FROM LM1.transaction_table t
            JOIN LM1.gl_account g
              ON g.branch_code = t.branch_code
             AND g.iden = t.gl_iden
             AND g.main_head = t.gl_main_head
             AND g.sub_head_1 = t.gl_sub_head_1
             AND g.sub_head_2 = t.gl_sub_head_2
             AND g.run_number = t.gl_run_number
             AND g.check_digit = t.gl_check_digit
            WHERE t.branch_code = ?
              AND t.voucher_year = ?
              AND t.tran_code = '36036'
              AND t.gl_iden = 'A'
              AND t.narration_2 = ?
              AND t.status = 'AUTHORIZED'
            FETCH FIRST 2 ROWS ONLY
            """;

    private static final String INCOME_GL_QUERY = """
            SELECT iden, main_head, sub_head_1, sub_head_2, run_number, check_digit
            FROM LM1.gl_account
            WHERE branch_code = ?
              AND iden = 'I'
            FETCH FIRST 2 ROWS ONLY
            """;

    public static Map<String, String> getLoanDetails(String loanNo, short loanYear) {
        Map<String, String> queryMap = queryMap(
                LOAN_QUERY,
                "Unable to retrieve loan details");
        queryMap.put("loanNo", loanNo);
        queryMap.put("loanYear", Short.toString(loanYear));
        return queryMap;
    }

    public static Map<String, String> getAssetGl(String branchCode, String loanNo, short loanYear) {
        Map<String, String> queryMap = queryMap(
                ASSET_GL_QUERY,
                "Unable to retrieve the loan asset GL");
        queryMap.put("branchCode", branchCode);
        queryMap.put("loanYear", Short.toString(loanYear));
        queryMap.put("loanReference", loanNo + "/" + loanYear);
        return queryMap;
    }

    public static Map<String, String> getIncomeGl(String branchCode) {
        Map<String, String> queryMap = queryMap(
                INCOME_GL_QUERY,
                "Unable to retrieve the branch income GL");
        queryMap.put("branchCode", branchCode);
        return queryMap;
    }

    private static Map<String, String> queryMap(String query, String errorMessage) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("queryString", query);
        queryMap.put("errorMessage", errorMessage);
        return queryMap;
    }
}
