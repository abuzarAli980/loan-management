package com.teresol.dataaccess.ms.dto;

public class AccountTitleResponseDTO {

    private String accountTitle;

    private String currency;

    public String getAccountTitle() {
        return accountTitle;
    }

    public void setAccountTitle(String accountTitle) {
        this.accountTitle = accountTitle;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}