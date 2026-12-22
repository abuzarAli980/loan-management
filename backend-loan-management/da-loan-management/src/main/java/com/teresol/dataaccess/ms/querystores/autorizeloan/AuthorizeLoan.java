package com.teresol.dataaccess.ms.querystores.autorizeloan;

import com.teresol.dataaccess.ms.dto.*;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class AuthorizeLoan {

    @Inject
    private LoanListReqDto LoanListReqDto;
    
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
                        "FROM cm_loan AS l\n" + //
                        "INNER JOIN account AS a\n" + //
                        "    ON l.branch_code  = a.branch_code\n" + //
                        "   AND l.account_type = a.account_type\n" + //
                        "   AND l.customer_no  = a.customer_no\n" + //
                        "   AND l.run_number   = a.run_number\n" + //
                        "   AND l.check_digit  = a.check_digit " +
               "WHERE l.loan_option = +'"+ LoanListReqDto.getLoanOption() +"'" + "AND l.auth_status = '"+ LoanListReqDto.getAuthStatus() +"'" + //
                        "ORDER BY l.loan_no, l.loan_year";
    }
}