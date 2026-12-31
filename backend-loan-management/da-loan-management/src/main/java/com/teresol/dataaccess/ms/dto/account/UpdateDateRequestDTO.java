package com.teresol.dataaccess.ms.dto.account;

import java.time.LocalDate;

public class UpdateDateRequestDTO {

    private String branchCode;
    private LocalDate todayDate;
    private LocalDate nextDate;
    private LocalDate yesterdayDate;
    private String updatedBy;

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public LocalDate getTodayDate() {
        return todayDate;
    }

    public void setTodayDate(LocalDate todayDate) {
        this.todayDate = todayDate;
    }

    public LocalDate getNextDate() {
        return nextDate;
    }

    public void setNextDate(LocalDate nextDate) {
        this.nextDate = nextDate;
    }

    public LocalDate getYesterdayDate() {
        return yesterdayDate;
    }

    public void setYesterdayDate(LocalDate yesterdayDate) {
        this.yesterdayDate = yesterdayDate;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
}