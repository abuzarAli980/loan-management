package com.ahbs.keycloak;

import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.authenticators.browser.UsernamePasswordFormFactory;
import org.keycloak.models.KeycloakSession;

public class BranchUsernamePasswordFormFactory extends UsernamePasswordFormFactory {

    public static final String PROVIDER_ID = "bahl-branch-username-password-form";
    private static final BranchUsernamePasswordForm SINGLETON = new BranchUsernamePasswordForm();

    @Override
    public String getId() {
        return PROVIDER_ID;
    }

    @Override
    public String getDisplayType() {
        return "BAHL Branch Code + Username Password Form";
    }

    @Override
    public String getHelpText() {
        return "Validates 4-digit Branch Code, User ID, and Password against Keycloak user attributes and credentials.";
    }

    @Override
    public Authenticator create(KeycloakSession session) {
        return SINGLETON;
    }
}
