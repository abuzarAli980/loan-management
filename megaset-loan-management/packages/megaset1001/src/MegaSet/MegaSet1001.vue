<template>
  <main class="sign-in">
    <div class="sign-in__layout">
      <h1>ALHABIB BANKING SYSTEM</h1>

      <div v-if="configObj.logoSrc" class="sign-in__brand">
        <img :src="configObj.logoSrc" alt="Bank AL Habib" />
      </div>

      <form class="sign-in__form" @submit.prevent="handleSignIn">
        <fieldset class="sign-in__fields">
          <legend>Login</legend>
          <div class="sign-in__identity">
            <label>
              <span>{{ componentProps.BranchCodeTextBox.label || 'Branch code' }}</span>
              <input
                v-model="branchCode"
                name="branchCode"
                inputmode="numeric"
                maxlength="4"
              />
            </label>
            <label>
              <span>{{ componentProps.LoginIdTextBox.label || 'User ID' }}</span>
              <input
                v-model="loginId"
                name="loginId"
                autocomplete="username"
                autocapitalize="none"
                spellcheck="false"
              />
            </label>
          </div>
          <label>
            <span>{{ componentProps.PasswordTextBox.label || 'Password' }}</span>
            <input
              v-model="password"
              type="password"
              name="password"
              autocomplete="current-password"
            />
          </label>
        </fieldset>

        <div class="sign-in__actions">
          <button class="sign-in__submit" type="submit">Sign In</button>
          <button class="sign-in__exit" type="button" @click="handleExit">Exit</button>
        </div>

        <p v-if="configObj.errorMessage" class="sign-in__error">
          {{ configObj.errorMessage }}
        </p>
      </form>
    </div>
  </main>
</template>

<script>
import { ref } from 'vue';

export default {
  name: 'MegaSet1001',
  props: {
    configObj: { type: Object, default: () => ({}) },
  },
  emits: ['SignInButton-onClick', 'ExitButton-onClick'],
  setup(props, { emit }) {
    const branchCode = ref('');
    const loginId = ref('');
    const password = ref('');

    const handleSignIn = () => {
      emit('SignInButton-onClick', {
        branchCode: branchCode.value,
        loginId: loginId.value,
        password: password.value,
      });
    };

    const handleExit = () => {
      branchCode.value = '';
      loginId.value = '';
      password.value = '';
      emit('ExitButton-onClick');
    };

    return { branchCode, loginId, password, handleSignIn, handleExit };
  },
  computed: {
    componentProps() {
      const {
        BranchCodeTextBox = {},
        LoginIdTextBox = {},
        PasswordTextBox = {},
      } = this.configObj.componentProps || {};
      return { BranchCodeTextBox, LoginIdTextBox, PasswordTextBox };
    },
  },
};
</script>

<style scoped>
.sign-in {
  --login-background: #006363;
  --login-action: #009b83;
  --login-outline: #212529;
  box-sizing: border-box;
  min-height: 100vh;
  min-height: 100dvh;
  padding-block: clamp(20px, 2vw, 36px);
  background: var(--login-background);
  color: #f7fffc;
  font: 1rem Arial, Helvetica, sans-serif;
}

.sign-in__layout {
  display: grid;
  grid-template-columns: repeat(24, minmax(0, 1fr));
  width: min(80%, 1100px);
  margin-inline: auto;
}

.sign-in h1 {
  grid-column: 1 / -1;
  margin: 0;
  font-size: clamp(1.6rem, 3vw, 2.25rem);
  line-height: 1.2;
}

.sign-in__brand {
  display: grid;
  grid-column: 2 / span 10;
  min-width: 0;
  place-items: center;
}

.sign-in__brand img {
  display: block;
  width: 100%;
  height: auto;
}

.sign-in__form {
  grid-column: 14 / span 10;
  align-self: end;
  width: 100%;
}

.sign-in__fields {
  box-sizing: border-box;
  display: grid;
  min-width: 0;
  gap: 14px;
  margin: 0;
  /* The shared Megaset stylesheet sets fieldset padding at each breakpoint. */
  padding: 10px 12px 12px !important;
  border: 2px solid var(--login-outline);
}

.sign-in__fields legend {
  padding-inline: 6px;
  font-size: 1.375rem !important;
  font-weight: 700;
}

.sign-in__identity {
  display: grid;
  grid-template-columns: minmax(72px, 1fr) minmax(0, 3fr);
  gap: 24px;
}

.sign-in__fields label {
  display: grid;
  min-width: 0;
  gap: 5px;
  font-size: 0.875rem;
}

.sign-in__fields input {
  box-sizing: border-box;
  width: 100%;
  min-width: 0;
  min-height: 38px;
  padding: 6px 9px;
  border: 1px solid #ced4da;
  border-radius: 4px;
  background: #fff;
  color: #212529;
  font: 1rem Arial, Helvetica, sans-serif;
}

.sign-in__actions {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-top: 20px;
}

.sign-in__actions button {
  box-sizing: border-box;
  min-height: 40px;
  padding: 0;
  border: 0;
  border-radius: 0;
  color: #000;
  font: 700 0.9375rem Arial, Helvetica, sans-serif;
  cursor: pointer;
}

.sign-in__submit {
  min-width: 94px;
  background: #ccc;
}

.sign-in__submit:hover {
  background: #ddd;
}

.sign-in__exit {
  min-width: 70px;
  background: var(--login-action);
}

.sign-in__exit:hover {
  background: #00bc94;
}

.sign-in__error {
  margin: 12px 0 0;
  color: #ffffff;
  font-size: 1.1rem;
  font-weight: 700;
}

.sign-in__form :is(input, button):focus-visible {
  outline: 2px solid #ffe196;
  outline-offset: 2px;
}

@media (max-width: 700px) {
  .sign-in__layout {
    grid-template-columns: 1fr;
    justify-items: center;
    row-gap: 18px;
    width: min(calc(100% - 32px), 428px);
  }

  .sign-in h1 {
    font-size: clamp(1.25rem, 5.5vw, 1.65rem);
    text-align: center;
  }

  .sign-in__brand img {
    width: min(100%, 190px);
  }

  .sign-in__brand,
  .sign-in__form {
    grid-column: 1;
  }

  .sign-in__identity {
    gap: 12px;
  }
}
</style>