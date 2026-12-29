package com.teresol.dataaccess.ms.querystores;

import java.util.HashMap;
import java.util.Map;
import jakarta.enterprise.context.RequestScoped;

@RequestScoped
public final class getLoanDetailsQuery {

    private static final String LOAN_QUERY = """
            SELECT l.loan_no, l.loan_year, l.loan_option, l.loan_status, l.auth_status, l.created_at,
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
              AND l.branch_code = ?
            """;

    public static Map<String, String> getLoanDetails(String loanNo, short loanYear, String branchCode) {
        return loanQueryMap(LOAN_QUERY, loanNo, loanYear, branchCode);
    }

    public static Map<String, String> getLoanModifyDetails(String loanNo, short loanYear, String branchCode) {
        return loanQueryMap(LOAN_QUERY, loanNo, loanYear, branchCode);
    }

    private static Map<String, String> loanQueryMap(String query, String loanNo, short loanYear, String branchCode) {
        Map<String, String> queryMap = queryMap(
                query,
                "Unable to retrieve loan details");
        queryMap.put("loanNo", loanNo);
        queryMap.put("loanYear", Short.toString(loanYear));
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
