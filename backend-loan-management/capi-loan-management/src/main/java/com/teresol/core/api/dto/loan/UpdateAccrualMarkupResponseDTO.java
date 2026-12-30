package com.teresol.core.api.dto.loan;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateAccrualMarkupResponseDTO {

    @JsonProperty("updated_count")
    private Integer updatedCount;
    private String errorMessage;
    @JsonProperty("mBoolean")
    private boolean mBoolean;

    public static UpdateAccrualMarkupResponseDTO success(int updatedCount) {
        UpdateAccrualMarkupResponseDTO response = new UpdateAccrualMarkupResponseDTO();
        response.setUpdatedCount(updatedCount);
        response.setMBoolean(false);
        return response;
    }

    public static UpdateAccrualMarkupResponseDTO error(String errorMessage) {
        UpdateAccrualMarkupResponseDTO response = new UpdateAccrualMarkupResponseDTO();
        response.setErrorMessage(errorMessage);
        response.setMBoolean(true);
        return response;
    }

    public Integer getUpdatedCount() {
        return updatedCount;
    }

    public void setUpdatedCount(Integer updatedCount) {
        this.updatedCount = updatedCount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @JsonProperty("mBoolean")
    public boolean isMBoolean() {
        return mBoolean;
    }

    @JsonProperty("mBoolean")
    public void setMBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }
}
