package com.teresol.dataaccess.ms.dto.authorize;

import jakarta.ws.rs.QueryParam;

public class VoucherEntryReqDto {

    @QueryParam("narration_2")
    private String narration2;

    public String getNarration2() {
        return narration2;
    }

    public void setNarration2(String narration2) {
        this.narration2 = narration2;
    }
}
