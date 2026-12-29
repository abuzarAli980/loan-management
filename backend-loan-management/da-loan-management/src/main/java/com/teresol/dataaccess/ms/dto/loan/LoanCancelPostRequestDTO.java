package com.teresol.dataaccess.ms.dto.loan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanCancelPostRequestDTO {

    @JsonProperty("current_date")
    private LocalDate currentDate;

    @JsonProperty("loan_no")
    private String loanNo;

    @JsonProperty("loan_year")
    private Short loanYear;

    @JsonProperty("branch_code")
    private String branchCode;

    @JsonProperty("account_type")
    private String accountType;

    @JsonProperty("customer_no")
    private String customerNo;

    @JsonProperty("run_number")
    private String runNumber;

    @JsonProperty("check_digit")
    private String checkDigit;

    @JsonProperty("limit_no")
    private String limitNo;

    @JsonProperty("limit_year")
    private Short limitYear;

    @JsonProperty("document_ref_no")
    private String documentRefNo;

    @JsonProperty("remarks")
    private String remarks;

    @JsonProperty("deal_amount")
    private BigDecimal dealAmount;

    @JsonProperty("accrual_markup")
    private BigDecimal accrualMarkup;

    @JsonProperty("no_of_days")
    private Short noOfDays;

    @JsonProperty("grant_date")
    private LocalDate grantDate;

    @JsonProperty("maturity_date")
    private LocalDate maturityDate;

    @JsonProperty("base_rate_id")
    private Long baseRateId;

    @JsonProperty("spread_rate")
    private BigDecimal spreadRate;

    @JsonProperty("applicable_rate")
    private BigDecimal applicableRate;

    @JsonProperty("profit_amount")
    private BigDecimal profitAmount;

    @JsonProperty("receivable_amount")
    private BigDecimal receivableAmount;

    @JsonProperty("loan_option")
    private String loanOption;

    @JsonProperty("loan_status")
    private String loanStatus;

    @JsonProperty("auth_status")
    private String authStatus;

    @JsonProperty("created_by")
    private String createdBy;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("auth_by")
    private String authBy;

    @JsonProperty("auth_at")
    private LocalDateTime authAt;

    @JsonProperty("account_title")
    private String accountTitle;

    @JsonProperty("account_currency")
    private String accountCurrency;

    @JsonProperty("asset_gl")
    private String assetGl;

    @JsonProperty("income_gl")
    private String incomeGl;

    @JsonProperty("total_limit_amount")
    private BigDecimal totalLimitAmount;

    @JsonProperty("limit_balance")
    private BigDecimal limitBalance;

    @JsonProperty("post_by")
    private String postBy;

    public LocalDate getCurrentDate() { return currentDate; }
    public void setCurrentDate(LocalDate currentDate) { this.currentDate = currentDate; }
    public String getLoanNo() { return loanNo; }
    public void setLoanNo(String loanNo) { this.loanNo = loanNo; }
    public Short getLoanYear() { return loanYear; }
    public void setLoanYear(Short loanYear) { this.loanYear = loanYear; }
    public String getBranchCode() { return branchCode; }
    public void setBranchCode(String branchCode) { this.branchCode = branchCode; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }
    public String getRunNumber() { return runNumber; }
    public void setRunNumber(String runNumber) { this.runNumber = runNumber; }
    public String getCheckDigit() { return checkDigit; }
    public void setCheckDigit(String checkDigit) { this.checkDigit = checkDigit; }
    public String getLimitNo() { return limitNo; }
    public void setLimitNo(String limitNo) { this.limitNo = limitNo; }
    public Short getLimitYear() { return limitYear; }
    public void setLimitYear(Short limitYear) { this.limitYear = limitYear; }
    public String getDocumentRefNo() { return documentRefNo; }
    public void setDocumentRefNo(String documentRefNo) { this.documentRefNo = documentRefNo; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public BigDecimal getDealAmount() { return dealAmount; }
    public void setDealAmount(BigDecimal dealAmount) { this.dealAmount = dealAmount; }
    public BigDecimal getAccrualMarkup() { return accrualMarkup; }
    public void setAccrualMarkup(BigDecimal accrualMarkup) { this.accrualMarkup = accrualMarkup; }
    public Short getNoOfDays() { return noOfDays; }
    public void setNoOfDays(Short noOfDays) { this.noOfDays = noOfDays; }
    public LocalDate getGrantDate() { return grantDate; }
    public void setGrantDate(LocalDate grantDate) { this.grantDate = grantDate; }
    public LocalDate getMaturityDate() { return maturityDate; }
    public void setMaturityDate(LocalDate maturityDate) { this.maturityDate = maturityDate; }
    public Long getBaseRateId() { return baseRateId; }
    public void setBaseRateId(Long baseRateId) { this.baseRateId = baseRateId; }
    public BigDecimal getSpreadRate() { return spreadRate; }
    public void setSpreadRate(BigDecimal spreadRate) { this.spreadRate = spreadRate; }
    public BigDecimal getApplicableRate() { return applicableRate; }
    public void setApplicableRate(BigDecimal applicableRate) { this.applicableRate = applicableRate; }
    public BigDecimal getProfitAmount() { return profitAmount; }
    public void setProfitAmount(BigDecimal profitAmount) { this.profitAmount = profitAmount; }
    public BigDecimal getReceivableAmount() { return receivableAmount; }
    public void setReceivableAmount(BigDecimal receivableAmount) { this.receivableAmount = receivableAmount; }
    public String getLoanOption() { return loanOption; }
    public void setLoanOption(String loanOption) { this.loanOption = loanOption; }
    public String getLoanStatus() { return loanStatus; }
    public void setLoanStatus(String loanStatus) { this.loanStatus = loanStatus; }
    public String getAuthStatus() { return authStatus; }
    public void setAuthStatus(String authStatus) { this.authStatus = authStatus; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getAuthBy() { return authBy; }
    public void setAuthBy(String authBy) { this.authBy = authBy; }
    public LocalDateTime getAuthAt() { return authAt; }
    public void setAuthAt(LocalDateTime authAt) { this.authAt = authAt; }
    public String getAccountTitle() { return accountTitle; }
    public void setAccountTitle(String accountTitle) { this.accountTitle = accountTitle; }
    public String getAccountCurrency() { return accountCurrency; }
    public void setAccountCurrency(String accountCurrency) { this.accountCurrency = accountCurrency; }
    public String getAssetGl() { return assetGl; }
    public void setAssetGl(String assetGl) { this.assetGl = assetGl; }
    public String getIncomeGl() { return incomeGl; }
    public void setIncomeGl(String incomeGl) { this.incomeGl = incomeGl; }
    public BigDecimal getTotalLimitAmount() { return totalLimitAmount; }
    public void setTotalLimitAmount(BigDecimal totalLimitAmount) { this.totalLimitAmount = totalLimitAmount; }
    public BigDecimal getLimitBalance() { return limitBalance; }
    public void setLimitBalance(BigDecimal limitBalance) { this.limitBalance = limitBalance; }
    public String getPostBy() { return postBy; }
    public void setPostBy(String postBy) { this.postBy = postBy; }
}