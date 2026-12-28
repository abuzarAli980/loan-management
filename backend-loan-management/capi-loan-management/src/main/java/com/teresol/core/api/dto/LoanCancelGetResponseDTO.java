package com.teresol.core.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class LoanCancelGetResponseDTO extends LoanInquireGetResponseDTO {
}
