package com.teresol.dataaccess.ms.dto.session;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserProfileResponseDTO {

    private String userId;
    private String userName;
    private String userGroup;
    private String branchCode;
    private String branchName;
    private String branchDate;
    private String lastSignOnDate;
    private String signOnStatus;
    private String status;
    private List<String> allActivities;
    private String errorMessage;
    private boolean mBoolean;

    public static UserProfileResponseDTO error(String message) {
        UserProfileResponseDTO dto = new UserProfileResponseDTO();
        dto.setErrorMessage(message);
        dto.setmBoolean(true);
        return dto;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserGroup() {
        return userGroup;
    }

    public void setUserGroup(String userGroup) {
        this.userGroup = userGroup;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getBranchDate() {
        return branchDate;
    }

    public void setBranchDate(String branchDate) {
        this.branchDate = branchDate;
    }

    public String getLastSignOnDate() {
        return lastSignOnDate;
    }

    public void setLastSignOnDate(String lastSignOnDate) {
        this.lastSignOnDate = lastSignOnDate;
    }

    public String getSignOnStatus() {
        return signOnStatus;
    }

    public void setSignOnStatus(String signOnStatus) {
        this.signOnStatus = signOnStatus;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<String> getAllActivities() {
        return allActivities;
    }

    public void setAllActivities(List<String> allActivities) {
        this.allActivities = allActivities;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @JsonProperty("mBoolean")
    public boolean ismBoolean() {
        return mBoolean;
    }

    @JsonProperty("mBoolean")
    public void setmBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }
}
