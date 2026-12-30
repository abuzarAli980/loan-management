package com.teresol.dataaccess.ms.dto.loan;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanSettlementResponseDTO {

    @JsonProperty("paid_count")
    private int paidCount;

    @JsonProperty("skipped_count")
    private int skippedCount;

    @JsonProperty("results")
    private List<LoanSettlementResultDTO> results = new ArrayList<>();

    @JsonProperty("mBoolean")
    private boolean mBoolean;

    @JsonProperty("error_message")
    private String errorMessage;

    public int getPaidCount() {
        return paidCount;
    }

    public void setPaidCount(int paidCount) {
        this.paidCount = paidCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(int skippedCount) {
        this.skippedCount = skippedCount;
    }

    public List<LoanSettlementResultDTO> getResults() {
        return results;
    }

    public void setResults(List<LoanSettlementResultDTO> results) {
        this.results = results;
    }

    @JsonProperty("mBoolean")
    public boolean ismBoolean() {
        return mBoolean;
    }

    public void setmBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public static LoanSettlementResponseDTO error(String message) {
        LoanSettlementResponseDTO response = new LoanSettlementResponseDTO();
        response.setmBoolean(true);
        response.setErrorMessage(message);
        return response;
    }
}
