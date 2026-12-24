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

      <form id="kc-form-login" class="sign-in__form" action="${url.loginAction}" method="post">
        <fieldset class="sign-in__fields">
          <legend>Login</legend>
          <div class="sign-in__identity">
            <label>
              <span>Branch Code</span>
              <input
                id="branchCode"
                name="branchCode"
                value="${(branchCodeValue!'')}"
                inputmode="numeric"
                maxlength="4"
                autocomplete="off"
                autofocus
              />
            </label>
            <label>
              <span>User ID</span>
              <input
                id="username"
                name="username"
                value="${(login.username!'')}"
                autocomplete="username"
                autocapitalize="none"
                spellcheck="false"
              />
            </label>
          </div>
          <label>
            <span>Password</span>
            <input
              id="password"
              type="password"
              name="password"
              autocomplete="current-password"
            />
          </label>
        </fieldset>

        <div class="sign-in__actions">
          <button id="kc-login" class="sign-in__submit" type="submit">Sign In</button>
          <button id="kc-exit" class="sign-in__exit" type="button">Exit</button>
        </div>

        <#if message?has_content>
          <p class="sign-in__error">${kcSanitize(message.summary)?no_esc}</p>
        </#if>
      </form>
    </div>
  </main>

  <script>
    (function () {
      var branchInput = document.getElementById("branchCode");
      var userInput = document.getElementById("username");
      var passInput = document.getElementById("password");
      var exitBtn = document.getElementById("kc-exit");

      if (branchInput) {
        branchInput.addEventListener("input", function () {
          branchInput.value = branchInput.value.replace(/\D/g, "").slice(0, 4);
        });
        branchInput.addEventListener("blur", function () {
          var v = branchInput.value.trim();
          if (v) {
            branchInput.value = v.padStart(4, "0");
          }
        });
      }

      if (exitBtn) {
        exitBtn.addEventListener("click", function () {
          if (branchInput) branchInput.value = "";
          if (userInput) userInput.value = "";
          if (passInput) passInput.value = "";
          var err = document.querySelector(".sign-in__error");
          if (err) err.textContent = "";
        });
      }
    })();
  </script>
</body>
</html>
