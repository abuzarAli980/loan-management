package com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos;

import com.teresol.dataaccess.ms.util.Table;
import com.teresol.dataaccess.ms.util.ResponseParam;
import com.fasterxml.jackson.annotation.JsonProperty;

public class GlAccountResDto {
    @Table(column = "iden")
    private String iden;

    @Table(column = "main_head")
    private String mainHead;

    @Table(column = "sub_head_1")
    private String subHead1;

    @Table(column = "sub_head_2")
    private String subHead2;

    @Table(column = "run_number")
    private String runNumber;

    @Table(column = "check_digit")
    private String checkDigit;

    private String errorMessage;

    @ResponseParam(name = "mBoolean")
    private boolean mBoolean;

    public String getIden() {
        return iden;
    }

    public void setIden(String iden) {
        this.iden = iden;
    }

    public String getMainHead() {
        return mainHead;
    }

    public void setMainHead(String mainHead) {
        this.mainHead = mainHead;
    }

    public String getSubHead1() {
        return subHead1;
    }

    public void setSubHead1(String subHead1) {
        this.subHead1 = subHead1;
    }

    public String getSubHead2() {
        return subHead2;
    }

    public void setSubHead2(String subHead2) {
        this.subHead2 = subHead2;
    }

    public String getRunNumber() {
        return runNumber;
    }

    public void setRunNumber(String runNumber) {
        this.runNumber = runNumber;
    }

    public String getCheckDigit() {
        return checkDigit;
    }

    public void setCheckDigit(String checkDigit) {
        this.checkDigit = checkDigit;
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

    public void setMBoolean(boolean mBoolean) {
        this.mBoolean = mBoolean;
    }

}

