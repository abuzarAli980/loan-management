package com.teresol.dataaccess.ms.util;

import com.teresol.dataaccess.ms.dto.authorize.*;
import com.teresol.dataaccess.ms.dto.account.*;

import org.jboss.logging.Logger;

import java.util.List;

public final class ApiResponseFactory {

    private ApiResponseFactory() {
    }

    public static List<UpdateDateResponseDTO> systemDateReply(int status, String message) {
        UpdateDateResponseDTO response = status >= 400
                ? UpdateDateResponseDTO.error(message)
                : UpdateDateResponseDTO.success();
        return List.of(response);
    }

    public static List<UpdateLimitResponseDTO> limitReply(int status, String message) {
        UpdateLimitResponseDTO response = status >= 400
                ? UpdateLimitResponseDTO.error(message)
                : UpdateLimitResponseDTO.success();
        return List.of(response);
    }

    public static List<LoanDecisionResDto> loanDecisionReply(
            String operation,
            LoanDecisionAction action,
            Logger logger,
            Utility utility) {
        try {
            return action.execute();
        } catch (Exception e) {
            logger.error("Failed to " + operation, e);
            LoanDecisionResDto error = new LoanDecisionResDto();
            error.setSuccess(false);
            error.setMBoolean(true);
            error.setErrorMessage(e instanceof IllegalArgumentException
                    ? e.getMessage()
                    : utility.ExceptionErrors(e.getMessage()));
            return List.of(error);
        }
    }

    @FunctionalInterface
    public interface LoanDecisionAction {
        List<LoanDecisionResDto> execute() throws Exception;
    }
}
