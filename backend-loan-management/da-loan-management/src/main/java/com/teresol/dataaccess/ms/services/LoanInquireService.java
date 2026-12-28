package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.LoanInquireGetRequestDTO;
import com.teresol.dataaccess.ms.dto.LoanInquireGetResponseDTO;
import com.teresol.dataaccess.ms.querystores.getLoanDetailsQuery;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@RequestScoped
public class LoanInquireService {

    @Inject
    Datasources datasources;

    @Inject
    Logger logger;

    public List<LoanInquireGetResponseDTO> getLoanInquireInfo(LoanInquireGetRequestDTO request) throws SQLException {
        if (request == null) {
            return errorResponse("Request is required");
        }

        String loanNo = request.getLoanNo() == null ? "" : request.getLoanNo().trim();
        String loanYearValue = request.getLoanYear() == null ? "" : request.getLoanYear().trim();
        if (!loanNo.matches("[0-9]{4}") || !loanYearValue.matches("[0-9]{4}")) {
            return errorResponse("loan_no and loan_year must each contain four digits");
        }

        short loanYear = Short.parseShort(loanYearValue);
        logger.infof("Fetching loan details for loan_no: %s, loan_year: %s", loanNo, loanYearValue);

        try (Connection connection = datasources.getConnection()) {
            Map<String, String> loanQuery = getLoanDetailsQuery.getLoanDetails(loanNo, loanYear);
            LoanInquireGetResponseDTO loan;
            String branchCode;

            try (PreparedStatement statement = connection.prepareStatement(loanQuery.get("queryString"))) {
                statement.setString(1, loanNo);
                statement.setShort(2, loanYear);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        return errorResponse("Loan " + loanNo + "/" + loanYearValue + " was not found");
                    }

                    loan = mapLoan(result);
                    if (loan.ismBoolean()) {
                        return List.of(loan);
                    }
                    branchCode = result.getString("branch_code");
                }
            }

            loan.setErrorMessage(null);
            loan.setmBoolean(false);
            return List.of(loan);
        } catch (SQLException e) {
            logger.errorf(e, "Unable to retrieve loan inquiry details for %s/%s", loanNo, loanYearValue);
            return errorResponse("Unable to retrieve loan details");
        }
    }

    private LoanInquireGetResponseDTO mapLoan(ResultSet result) throws SQLException {
        LoanInquireGetResponseDTO loan = new LoanInquireGetResponseDTO();
        loan.setLoanNo(result.getString("loan_no"));
        loan.setLoanYear(result.getString("loan_year"));
        loan.setStatus(result.getString("loan_status"));
        loan.setAccountNo(result.getString("account_no"));
        loan.setAccountTitle(result.getString("account_title"));
        loan.setAccountCurrency(result.getString("currency"));
        BigDecimal limitAmount = result.getBigDecimal("limit_amount");
        BigDecimal utilizedLimit = result.getBigDecimal("utilized_limit");
        if (limitAmount == null || utilizedLimit == null) {
            loan.setErrorMessage("Loan limit information is incomplete");
            loan.setmBoolean(true);
            return loan;
        }
        loan.setTotalLimit(limitAmount);
        loan.setLimitBalance(limitAmount.subtract(utilizedLimit));

        loan.setGrantDate(asLocalDate(result.getDate("grant_date")));
        loan.setDocRef(result.getString("document_ref_no"));
        loan.setRemarks(result.getString("remarks"));
        loan.setDealAmount(result.getBigDecimal("deal_amount"));
        loan.setAccrual(result.getBigDecimal("accrual_markup"));
        loan.setNoOfDays(result.getInt("no_of_days"));
        loan.setMaturityDate(asLocalDate(result.getDate("maturity_date")));
        loan.setLoanOption(result.getString("loan_option"));
        loan.setBaseType(formatBaseType(result.getString("base_type")));
        loan.setBaseRate(result.getBigDecimal("rate_value"));
        loan.setSpreadRate(result.getBigDecimal("spread_rate"));
        loan.setApplicableRate(result.getBigDecimal("applicable_rate"));
        loan.setProfitAmount(result.getBigDecimal("profit_amount"));
        loan.setReceivableAmount(result.getBigDecimal("receivable_amount"));
        return loan;
    }

    private String formatBaseType(String baseType) {
        if (baseType == null) {
            return null;
        }
        return switch (baseType) {
            case "FIXED_RATE" -> "FIXED RATE";
            case "1M_KIBOR" -> "1 Month KIBOR";
            case "3M_KIBOR" -> "3 Month KIBOR";
            case "6M_KIBOR" -> "6 Month KIBOR";
            default -> baseType;
        };
    }

    private java.time.LocalDate asLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private List<LoanInquireGetResponseDTO> errorResponse(String message) {
        LoanInquireGetResponseDTO response = new LoanInquireGetResponseDTO();
        response.setErrorMessage(message);
        response.setmBoolean(true);
        return List.of(response);
    }
}
