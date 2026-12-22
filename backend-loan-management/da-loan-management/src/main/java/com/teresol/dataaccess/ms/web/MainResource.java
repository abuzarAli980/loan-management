package com.teresol.dataaccess.ms.web;

import java.util.List;

import org.jboss.logging.Logger;

import com.teresol.dataaccess.ms.dto.SystemDateRequestDTO;
import com.teresol.dataaccess.ms.dto.SystemDateResponseDTO;
import com.teresol.dataaccess.ms.services.MainTransactionService;

import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/transaction")
public class MainResource {

  @Inject
  Logger logger;

  @Inject
  MainTransactionService mainTransactionService;

  @GET
  @Path("/da_getSystemDate")
  @Produces(MediaType.APPLICATION_JSON)
  public List<SystemDateResponseDTO> getSystemDate(@BeanParam SystemDateRequestDTO requestDTO) {
    try {
      logger.info("Request on da_getSystemDate, branchCode: " + requestDTO.getBranchCode());
      return mainTransactionService.getSystemDate(requestDTO);
    } catch (Exception e) {
      logger.error("Exception in da_getSystemDate", e);
      // return List.of(SystemDateResponseDTO.error("Unable to fetch system date"));
      return List.of(SystemDateResponseDTO.error(e.toString()));
    }
  }
  
}
