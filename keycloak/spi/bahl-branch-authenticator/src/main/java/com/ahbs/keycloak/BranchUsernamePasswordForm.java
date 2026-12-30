package com.ahbs.keycloak;

import javax.ws.rs.core.MultivaluedMap;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.authenticators.browser.UsernamePasswordForm;
import org.keycloak.models.UserModel;

public class BranchUsernamePasswordForm extends UsernamePasswordForm {

    private static final String BRANCH_CODE_PARAM = "branchCode";
    private static final String BRANCH_CODE_ATTR = "branch_code";
    private static final String INVALID_BRANCH_MESSAGE = "invalidBranchCodeMessage";

    @Override
    protected boolean validateForm(AuthenticationFlowContext context, MultivaluedMap<String, String> formData) {
        String rawBranch = formData.getFirst(BRANCH_CODE_PARAM);
        String trimmed = rawBranch == null ? "" : rawBranch.trim();

        context.form().setAttribute("branchCodeValue", trimmed);

        if (trimmed.isEmpty() || !trimmed.matches("\\d{1,4}")) {
            context.form().setFormData(formData);
            context.failureChallenge(
                AuthenticationFlowError.INVALID_CREDENTIALS,
                challenge(context, INVALID_BRANCH_MESSAGE, BRANCH_CODE_PARAM)
            );
            return false;
        }

        String paddedBranch = String.format("%4s", trimmed).replace(' ', '0');
        context.form().setAttribute("branchCodeValue", paddedBranch);

        if (!super.validateForm(context, formData)) {
            return false;
        }

        UserModel user = context.getUser();
        String expectedBranch = user != null ? user.getFirstAttribute(BRANCH_CODE_ATTR) : null;
        if (expectedBranch == null || !expectedBranch.trim().equals(paddedBranch)) {
            context.clearUser();
            context.form().setFormData(formData);
            context.failureChallenge(
                AuthenticationFlowError.INVALID_CREDENTIALS,
                challenge(context, INVALID_BRANCH_MESSAGE, BRANCH_CODE_PARAM)
            );
            return false;
        }

        return true;
    }
}
