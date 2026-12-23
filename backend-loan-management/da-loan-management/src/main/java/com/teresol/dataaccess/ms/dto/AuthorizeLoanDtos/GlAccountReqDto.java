package com.teresol.dataaccess.ms.dto.AuthorizeLoanDtos;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.QueryParam;

public class GlAccountReqDto {
    @NotNull
    @QueryParam("branch_code")
    private String branchCode;

    public String getBranchCode() {
        return branchCode;
    }

    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

}
