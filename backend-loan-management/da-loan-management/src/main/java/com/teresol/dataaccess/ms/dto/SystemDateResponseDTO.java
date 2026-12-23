package com.teresol.dataaccess.ms.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SystemDateResponseDTO {

    private String todayDate;
    private String nextDate;
    private String yesterdayDate;
    private String updatedBy;
    private String errorMessage;
    private Boolean mBoolean;

    public static SystemDateResponseDTO error(String message) {
        SystemDateResponseDTO dto = new SystemDateResponseDTO();
        dto.errorMessage = message;
        dto.mBoolean = true;
        return dto;
    }

    public String getTodayDate() {
        return todayDate;
    }

    public void setTodayDate(String todayDate) {
        this.todayDate = todayDate;
    }

    public String getNextDate() {
        return nextDate;
    }

    public void setNextDate(String nextDate) {
        this.nextDate = nextDate;
    }

    public String getYesterdayDate() {
        return yesterdayDate;
    }

    public void setYesterdayDate(String yesterdayDate) {
        this.yesterdayDate = yesterdayDate;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Boolean getmBoolean() {
        return mBoolean;
    }
}