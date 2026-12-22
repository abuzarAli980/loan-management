package com.teresol.core.api.core_api_tieup.web;

import com.teresol.core.api.core_api_tieup.dto.*;
import com.teresol.core.api.core_api_tieup.services.MainService;

import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;



@Path("/capi")
public class MainResource {

    @Inject 
    MainService mainService;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/getuserinfo")
    public Response getUserInfo(LoginRequestDto loginRequest) {
        return mainService.getUserInfo(loginRequest);
    }
}

