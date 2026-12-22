package com.teresol.core.api.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class MainService {

    public Response getUserInfo(Object loginRequest) {
        return notImplemented("User information");
    }

    public Response getLoans() {
        return notImplemented("Loan information");
    }

    private Response notImplemented(String operation) {
        return Response.status(Response.Status.NOT_IMPLEMENTED)
                .entity(operation + " is not implemented")
                .type(MediaType.TEXT_PLAIN)
                .build();
    }
}
