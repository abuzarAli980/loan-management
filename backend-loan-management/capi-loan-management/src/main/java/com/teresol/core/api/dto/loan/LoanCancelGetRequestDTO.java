package com.teresol.core.api.dto.loan;

import jakarta.ws.rs.QueryParam;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanCancelGetRequestDTO extends LoanInquireGetRequestDTO {

    @QueryParam("current_date")
    private String currentDate;

    public String getCurrentDate() {
        return currentDate;
    }

    public void setCurrentDate(String currentDate) {
        this.currentDate = currentDate;
    }
}
