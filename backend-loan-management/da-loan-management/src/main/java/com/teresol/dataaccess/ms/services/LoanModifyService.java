package com.teresol.dataaccess.ms.services;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.teresol.dataaccess.ms.connection.Datasources;
import com.teresol.dataaccess.ms.dto.LoanModifyGetResponseDTO;
import com.teresol.dataaccess.ms.querystores.getLoanDetailsQuery;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

@RequestScoped
public class LoanModifyService {

    @Inject
    Datasources datasources;

    public LoanModifyGetResponseDTO getLoanModifyInfo(String loanNo, short loanYear) throws SQLException {
        try (Connection connection = datasources.getConnection()) {
            LoanRecord loanRecord = findLoan(connection, loanNo, loanYear);
            if (loanRecord == null) {
                return null;
            }

            LoanModifyGetResponseDTO loan = loanRecord.response();
            loan.setAssetGl(findAssetGl(connection, loanRecord.branchCode(), loanNo, loanYear));
            loan.setIncomeGl(findIncomeGl(connection, loanRecord.branchCode()));
            return loan;
        }
    }

    private LoanRecord findLoan(Connection connection, String loanNo, short loanYear) throws SQLException {
        Map<String, String> queryMap = getLoanDetailsQuery.getLoanDetails(loanNo, loanYear);
        try (PreparedStatement statement = connection.prepareStatement(queryMap.get("queryString"))) {
            statement.setString(1, queryMap.get("loanNo"));
            statement.setShort(2, Short.parseShort(queryMap.get("loanYear")));

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                LoanModifyGetResponseDTO loan = new LoanModifyGetResponseDTO();
                loan.setLoanNo(result.getString("loan_no"));
                loan.setLoanYear(result.getString("loan_year"));
                loan.setStatus(result.getString("loan_status"));
                loan.setAccountNo(result.getString("account_no"));
                loan.setAccountTitle(result.getString("account_title"));
                loan.setAccountCurrency(result.getString("currency"));
                loan.setTotalLimit(result.getBigDecimal("limit_amount"));
                loan.setLimitBalance(result.getBigDecimal("limit_amount")
                        .subtract(result.getBigDecimal("utilized_limit")));
                loan.setGrantDate(asLocalDate(result.getDate("grant_date")));
                setDocumentReference(loan, result.getString("document_ref_no"));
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
                return new LoanRecord(loan, result.getString("branch_code"));
            }
        } catch (SQLException e) {
            throw new SQLException(queryMap.get("errorMessage"), e);
        }
    }

    private String findAssetGl(Connection connection, String branchCode, String loanNo, short loanYear)
            throws SQLException {
        Map<String, String> queryMap = getLoanDetailsQuery.getAssetGl(branchCode, loanNo, loanYear);
        try (PreparedStatement statement = connection.prepareStatement(queryMap.get("queryString"))) {
            statement.setString(1, queryMap.get("branchCode"));
            statement.setShort(2, Short.parseShort(queryMap.get("loanYear")));
            statement.setString(3, queryMap.get("loanReference"));

            try (ResultSet result = statement.executeQuery()) {
                List<String> accounts = new ArrayList<>(2);
                while (result.next()) {
                    accounts.add(formatGlAccount(result));
                }
                if (accounts.isEmpty()) {
                    throw new QueryDataException("No authorized asset GL voucher found for loan "
                            + queryMap.get("loanReference"));
                }
                if (accounts.size() > 1) {
                    throw new QueryDataException("Multiple asset GL accounts found for loan "
                            + queryMap.get("loanReference"));
                }
                return accounts.get(0);
            }
        } catch (QueryDataException e) {
            throw e;
        } catch (SQLException e) {
            throw new SQLException(queryMap.get("errorMessage"), e);
        }
    }

    private String findIncomeGl(Connection connection, String branchCode) throws SQLException {
        Map<String, String> queryMap = getLoanDetailsQuery.getIncomeGl(branchCode);
        try (PreparedStatement statement = connection.prepareStatement(queryMap.get("queryString"))) {
            statement.setString(1, queryMap.get("branchCode"));

            try (ResultSet result = statement.executeQuery()) {
                List<String> accounts = new ArrayList<>(2);
                while (result.next()) {
                    accounts.add(formatGlAccount(result));
                }
                if (accounts.isEmpty()) {
                    throw new QueryDataException("No income GL account configured for branch " + branchCode);
                }
                if (accounts.size() > 1) {
                    throw new QueryDataException("Multiple income GL accounts configured for branch " + branchCode);
                }
                return accounts.get(0);
            }
        } catch (QueryDataException e) {
            throw e;
        } catch (SQLException e) {
            throw new SQLException(queryMap.get("errorMessage"), e);
        }
    }

    private String formatGlAccount(ResultSet result) throws SQLException {
        return result.getString("iden")
                + result.getString("main_head")
                + result.getString("sub_head_1")
                + result.getString("sub_head_2")
                + result.getString("run_number");
    }

    private void setDocumentReference(LoanModifyGetResponseDTO loan, String documentReference) {
        String value = documentReference == null ? "" : documentReference;
        loan.setDocRef1(segment(value, 0));
        loan.setDocRef2(segment(value, 4));
        loan.setDocRef3(segment(value, 8));
    }

    private String segment(String value, int start) {
        return start >= value.length() ? "" : value.substring(start, Math.min(start + 4, value.length()));
    }

    private String formatBaseType(String baseType) {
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

    private record LoanRecord(LoanModifyGetResponseDTO response, String branchCode) {
    }

    private static final class QueryDataException extends SQLException {

        private QueryDataException(String message) {
            super(message);
        }
    }
}
