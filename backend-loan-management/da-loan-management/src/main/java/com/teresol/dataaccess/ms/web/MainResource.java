/*! \brief This folder has the main class that has all the exported http endpoints from this service.
 *
 *
 */
package com.teresol.dataaccess.ms.web;
/**
 * Following libraries and classes are imported in the class:
 *
 *  All the Custom Classes and Dtos imports:
 *
 * dtos.TransactionDetailRequestDto:                     TransactionDetailRequestDto contains all the request parameters to perform the transactionDetail,ResponseCodeTransactionDetail,ResponseCodeTransaction and transactionDetailGeneric endpoint. It is passed as the parameter in getTransactionDetail,getRefNoTransactionDetailQry,getResponseCodeTD and getTransactionDetailGeneric method which further passes it to MainTransactionService method.
 * dtos.TransactionDetailResponseDto:                    TransactionDetailResponseDto contains all the response parameters which will be returned as result of the transactionDetail,ResponseCodeTransactionDetail,ResponseCodeTransaction and transactionDetailGeneric endpoint respectively. It is the return type of that getTransactionDetail,getRefNoTransactionDetailQry,getResponseCodeTD and getTransactionDetailGeneric method.
 * dtos.TransactionDetailsUpdateRequestDto:              TransactionDetailsUpdateRequestDto contains all the request parameters to perform the UpdateTransactionDetails endpoint. It is passed as the parameter in UpdateTransactionDetails method which further passes it to MainTransactionService method.
 * dtos.TransactionDetailsUpdateResponseDto:             TransactionDetailsUpdateResponseDto contains all the response parameters which will be returned as result of the UpdateTransactionDetails endpoint. It is the return type of that UpdateTransactionDetails method.
 * dtos.TransactionDetailPostRequestDto:                  TransactionDetailPostRequestDto contains all the request parameters to perform the transactionDetail,insertRtpsActivityLogDetail endpoint. It is passed as the parameter in InsertTransactionDetails, insertRtpsActivityLogDetail method which further passes it to MainTransactionService method.
 * dtos.TransactionDetailPostResponseDto:                 TransactionDetailPostResponseDto contains all the response parameters which will be returned as result of the transactionDetail,insertRtpsActivityLogDetail endpoint. It is the return type of that InsertTransactionDetails, insertRtpsActivityLogDetail method.
 * dataaccess.tieUp.services.MainTransactionService:     MainTransactionService is used to call the TransactionQueries class methods.

 * All the built-in classes imports :
 *
 * reflect.InvocationTargetException     It is used when the exception isthrown by an invoked method or constructor
 * sql.SQLException:                     It is used when method throws SQL Exception.
 * java.util.List                        List of Dtos is returned so List is imported.
 * jakarta.inject.Inject:                Inject is used to inject the Logger and MainTransactionService classes.
 * jakarta.ws.rs.Path:                   Path is used to declare the path of service and Endpoint.
 * jakarta.ws.rs.Produces:               Annotates that the method produces an output.
 * jakarta.ws.rs.core.MediaType:         Describes the type of output.
 * org.jboss.logging.Logger:             It is used to generate the logs for testing or debugging purpose.
 * jakarta.ws.rs.GET                     Defines the HTTP GET request.
 * jakarta.ws.rs.POST                    Defines the HTTP POST request.
 * jakarta.ws.rs.PUT                     Defines the HTTP PUT request.
 * jakarta.ws.rs.BeanParam               Gets query params in the form of one class.
 */

import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import org.jboss.logging.Logger;

import com.teresol.dataaccess.ms.dto.*;
import com.teresol.dataaccess.ms.services.*;


/**
* This is main Class for calling TransactionDA with separate input and output parts of the query
* Service Names:    MainTransactionService.java
* Calling Classes:  MainTransactionService.java, Logger
* @author           Mushahid, Minhaj, Wali, Rahool, Sundus
* @version          1.0
* @param  url       http://localhost:8082/transaction
* @return           return the result in the form of Dto as per requested Endpoint.
* @brief            Entry Point of Transaction Detail dataaccess microservice.
*/

/**Path declaration for method*/
@SuppressWarnings("CallToPrintStackTrace")
@Path("/transaction")
public class MainResource {

  /**
   * Injection and declaration of Logger object
   */
  @Inject
  Logger logger;

  /**
   * MainTransactionService class is imported to call the getTransactionDetail method which retrieves the data from database.
   */
  //@Inject
  //MainTransactionService mainTransactionService;

  //**********************************************************************************************/
  //*********************************Start Code Region: TransactionDetail - GET ************/
  //********************************************************************************************/

  



}

