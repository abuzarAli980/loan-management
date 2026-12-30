package com.teresol.dataaccess.ms.dto.loan;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.teresol.dataaccess.ms.util.ResponseParam;
import com.teresol.dataaccess.ms.util.Table;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class LoanInquireGetResponseDTO {

    @Table(column = "LOAN_NO")
    @ResponseParam(name = "loan_no")
    private String loanNo;

    @Table(column = "LOAN_YEAR")
    @ResponseParam(name = "loan_year")
    private String loanYear;

    @Table(column = "LOAN_STATUS")
    @ResponseParam(name = "status")
    private String status;

    @Table(column = "ACCOUNT_NO")
    @ResponseParam(name = "account_no")
    private String accountNo;

    @Table(column = "ACCOUNT_TITLE")
    @ResponseParam(name = "account_title")
    private String accountTitle;

    @Table(column = "CURRENCY")
    @ResponseParam(name = "account_currency")
    private String accountCurrency;

    @Table(column = "LIMIT_AMOUNT")
    @ResponseParam(name = "total_limit")
    private BigDecimal totalLimit;

    @Table(column = "LIMIT_BALANCE")
    @ResponseParam(name = "limit_balance")
    private BigDecimal limitBalance;

    @Table(column = "GRANT_DATE")
    @ResponseParam(name = "grant_date")
    private LocalDate grantDate;

    @Table(column = "DEAL_AMOUNT")
    @ResponseParam(name = "deal_amount")
    private BigDecimal dealAmount;

    @Table(column = "DOCUMENT_REF_NO")
    @ResponseParam(name = "document_ref_no")
    private String docRef;

    @Table(column = "REMARKS")
    @ResponseParam(name = "remarks")
    private String remarks;

    @Table(column = "ACCRUAL_MARKUP")
    @ResponseParam(name = "accrual")
    private BigDecimal accrual;

    @Table(column = "NO_OF_DAYS")
    @ResponseParam(name = "no_of_days")
    private Integer noOfDays;

    @Table(column = "MATURITY_DATE")
    @ResponseParam(name = "maturity_date")
    private LocalDate maturityDate;

    @Table(column = "LOAN_OPTION")
    @ResponseParam(name = "loan_option")
    private String loanOption;

    @Table(column = "BASE_TYPE")
    @ResponseParam(name = "base_type")
    private String baseType;

    @Table(column = "RATE_VALUE")
    @ResponseParam(name = "base_rate")
    private BigDecimal baseRate;

    @Table(column = "SPREAD_RATE")
    @ResponseParam(name = "spread_rate")
    private BigDecimal spreadRate;

    @Table(column = "APPLICABLE_RATE")
    @ResponseParam(name = "applicable_rate")
    private BigDecimal applicableRate;

    @Table(column = "PROFIT_AMOUNT")
    @ResponseParam(name = "profit_amount")
    private BigDecimal profitAmount;

    @Table(column = "RECEIVABLE_AMOUNT")
    @ResponseParam(name = "receivable_amount")
    private BigDecimal receivableAmount;

    @ResponseParam(name = "errorMessage")
    private String errorMessage;

    @ResponseParam(name = "mBoolean")
    private boolean mBoolean;

    public String getLoanNo() { return loanNo; }
    public void setLoanNo(String loanNo) { this.loanNo = loanNo; }
    public String getLoanYear() { return loanYear; }
    public void setLoanYear(String loanYear) { this.loanYear = loanYear; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }
    public String getAccountTitle() { return accountTitle; }
    public void setAccountTitle(String accountTitle) { this.accountTitle = accountTitle; }
    public String getAccountCurrency() { return accountCurrency; }
    public void setAccountCurrency(String accountCurrency) { this.accountCurrency = accountCurrency; }
    public BigDecimal getTotalLimit() { return totalLimit; }
    public void setTotalLimit(BigDecimal totalLimit) { this.totalLimit = totalLimit; }
    public BigDecimal getLimitBalance() { return limitBalance; }
    public void setLimitBalance(BigDecimal limitBalance) { this.limitBalance = limitBalance; }
    public LocalDate getGrantDate() { return grantDate; }
    public void setGrantDate(LocalDate grantDate) { this.grantDate = grantDate; }
    public BigDecimal getDealAmount() { return dealAmount; }
    public void setDealAmount(BigDecimal dealAmount) { this.dealAmount = dealAmount; }
    public String getDocRef() { return docRef; }
    public void setDocRef(String docRef) { this.docRef = docRef; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public BigDecimal getAccrual() { return accrual; }
    public void setAccrual(BigDecimal accrual) { this.accrual = accrual; }
    public Integer getNoOfDays() { return noOfDays; }
    public void setNoOfDays(Integer noOfDays) { this.noOfDays = noOfDays; }
    public LocalDate getMaturityDate() { return maturityDate; }
    public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }
    public String getLoanOption() { return loanOption; }
    public void setLoanOption(String loanOption) { this.loanOption = loanOption; }
    public String getBaseType() { return baseType; }
    public void setBaseType(String baseType) { this.baseType = baseType; }
    public BigDecimal getBaseRate() { return baseRate; }
    public void setBaseRate(BigDecimal baseRate) { this.baseRate = baseRate; }
    public BigDecimal getSpreadRate() { return spreadRate; }
    public void setSpreadRate(BigDecimal spreadRate) { this.spreadRate = spreadRate; }
    public BigDecimal getApplicableRate() { return applicableRate; }
    public void setApplicableRate(BigDecimal applicableRate) { this.applicableRate = applicableRate; }
    public BigDecimal getProfitAmount() { return profitAmount; }
    public void setProfitAmount(BigDecimal profitAmount) { this.profitAmount = profitAmount; }
    public BigDecimal getReceivableAmount() { return receivableAmount; }
    public void setReceivableAmount(BigDecimal receivableAmount) { this.receivableAmount = receivableAmount; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    @JsonProperty("mBoolean")
    public boolean ismBoolean() { return mBoolean; }
    public void setmBoolean(boolean mBoolean) { this.mBoolean = mBoolean; }

    @Override
    public String toString() {
        return "LoanInquireGetResponseDTO{loanNo='" + loanNo + "', loanYear='" + loanYear
                + "', status='" + status + "', accountNo='" + accountNo
                + "', accountTitle='" + accountTitle + "', accountCurrency='" + accountCurrency
                + "', totalLimit='" + totalLimit
                + "', limitBalance='" + limitBalance + "', grantDate='" + grantDate
                + "', dealAmount='" + dealAmount + "', docRef='" + docRef
                + "', remarks='" + remarks + "', accrual='" + accrual
                + "', noOfDays='" + noOfDays + "', maturityDate='" + maturityDate
                + "', loanOption='" + loanOption + "', baseType='" + baseType
                + "', baseRate='" + baseRate + "', spreadRate='" + spreadRate
                + "', applicableRate='" + applicableRate
                + "', profitAmount='" + profitAmount
                + "', receivableAmount='" + receivableAmount
                + "', errorMessage='" + errorMessage + "', mBoolean=" + mBoolean + "}";
    }
}
