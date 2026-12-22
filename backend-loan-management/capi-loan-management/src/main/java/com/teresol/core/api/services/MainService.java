package com.teresol.core.api.services;

/** Transaction Core API Webclients
    * DataaccessapiTransaction:                        DataaccessapiTransaction is the interface which is used to connect the Transaction Core API with Transaction DataAccess Microservice.
    * DataaccessTransactionStatusDetail:               DataaccessTransactionStatusDetail is the interface which is used to connect the Transaction Status Detail Core API with Transaction Status Detail DataAccess Microservice.
 */

import com.teresol.core.api.dto.*;
import com.teresol.core.api.webclient.*;


/**
 * All the built-in classes imports :
 *
 * rest.client.inject.RestClient:        RestClient is used to initiate  DataAccessTransactionStatusDetail, DataAccessApiTransaction as Rest Clients.
 * enterprise.context.RequestScoped:     Define the scope of the classes instance in the project. (class instance will be destroyed and leave the memory when the request is completed.)
 * jakarta.inject.Inject:                Inject is used to inject DataAccessApiTransaction.
 * java.util.List                        List of Dtos is returned so List is imported.
 */

import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import java.util.List;

@RequestScoped
public class MainService {
    @Inject
    Logger logger;

    /**Injection and declaration of DataaccessapiTransaction object as RestClient*/
    @Inject
    @RestClient
    DataaccessapiTransaction dataaccessapiTransactionObj;


}
