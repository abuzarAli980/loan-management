<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>ALHABIB BANKING SYSTEM - Login</title>
  <link rel="stylesheet" href="${url.resourcesPath}/css/bahl-login.css" />
</head>
<body>
  <main class="sign-in">
    <div class="sign-in__layout">
      <h1>ALHABIB BANKING SYSTEM</h1>

      <div class="sign-in__brand">
        <img src="${url.resourcesPath}/img/bahl-logo.png" alt="Bank AL Habib" />
      </div>

      <div class="sign-in__form">
        <fieldset class="sign-in__fields">
          <legend>Login</legend>
          <p class="sign-in__error sign-in__error-text">
            <#if message?has_content>
              ${kcSanitize(message.summary)?no_esc}
            <#else>
              Unable to complete sign-in. Please try again.
            </#if>
          </p>
        </fieldset>

        <#if !skipLink??>
          <div class="sign-in__actions">
            <#if url.loginRestartFlowUrl?has_content>
              <a id="backToApplication" class="sign-in__submit sign-in__action-link" href="${url.loginRestartFlowUrl}">Back to Login</a>
            <#elseif client?? && client.baseUrl?has_content>
              <a id="backToApplication" class="sign-in__submit sign-in__action-link" href="${client.baseUrl}">Back to Login</a>
            </#if>
          </div>
        </#if>
      </div>
    </div>
  </main>
</body>
</html>
