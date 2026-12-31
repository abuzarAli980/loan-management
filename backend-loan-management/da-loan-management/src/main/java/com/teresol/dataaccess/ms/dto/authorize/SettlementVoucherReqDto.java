package com.teresol.dataaccess.ms.dto.authorize;

import jakarta.ws.rs.QueryParam;

public class SettlementVoucherReqDto {

    @QueryParam("voucher_year")
    private Integer voucherYear;

    @QueryParam("voucher_no")
    private String voucherNo;

    public Integer getVoucherYear() {
        return voucherYear;
    }

    public void setVoucherYear(Integer voucherYear) {
        this.voucherYear = voucherYear;
    }

    public String getVoucherNo() {
        return voucherNo;
    }

    public void setVoucherNo(String voucherNo) {
        this.voucherNo = voucherNo;
    }
}
