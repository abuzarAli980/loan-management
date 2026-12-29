package com.teresol.dataaccess.ms.dto.account;

import jakarta.ws.rs.QueryParam;

public class SystemDateRequestDTO {

    @QueryParam("branchCode")
    private String branchCode;

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }
}