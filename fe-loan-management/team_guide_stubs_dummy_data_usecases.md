# Loan Booking Frontend — Team Guide (Stubs, Dummy Data & UseCases)

This guide explains how the shared frontend shell works, what the stub files are for, how to run and test every UseCase locally with dummy data, and how each teammate builds their assigned UseCase without causing Git merge conflicts.

## 1. What Are the Stub Files & `_stubFactory.js`?

Because `MainMenu.vue`, `CreditManagement.vue`, and `src/router/index.js` are already pre-wired to launch **all 9 UseCases**, Vue will fail to compile if any imported UseCase file is missing.

* **Stub files (`src/UseCase/<UC_ID>/<UC_ID>.js`):** Temporary 2-line placeholder UseCases. When you click any menu item in `MainMenu` (`1002`) or `CreditManagement` (`1003`), the stub opens a placeholder screen proving that the full pipeline—**Menu Click → Vue Router → `defineUseCaseLoader` → `useUseCaseViewManager` → Mock FSM `INIT` → `Exit` back to menu**—works end-to-end.
* **`src/UseCase/_stubFactory.js`:** A tiny helper that generates those placeholder UseCases dynamically so we don't repeat 50 lines of dummy boilerplate 9 times.
* **Why this helps the team:** Nobody needs to edit `router/index.js`, `MainMenu.vue`, or `CreditManagement.vue` while building their UseCase. You simply overwrite the 2 lines inside **your own** UseCase file with your real implementation.

## 2. Running the Project Locally

1. Make sure the sibling MegaSet repository exists at `../megaset-loan-management` (required by the `file:` dependencies in `package.json`).
2. Install dependencies and start the dev server:
   ```bash
   npm install
   npm run serve
   ```
3. Open `http://localhost:3100/` in Chrome.
4. Check `.env.development` to confirm both local dev toggles are enabled:
   ```env
   VUE_APP_USE_MOCK_AUTH=true
   VUE_APP_USE_MOCK_FSM=true
   ```
   * `VUE_APP_USE_MOCK_AUTH=true` aliases `@teresol/vue-keycloak` to `src/mock/mockKeycloak.js` and boots straight to `LoginView` (`MegaSet1001`).
   * `VUE_APP_USE_MOCK_FSM=true` intercepts all `/fsm/*` Axios calls (including automatic `INIT` and `KILL`) and routes them to `src/mock/mockFsmRouter.js`.

*(Note: Always stop and restart `npm run serve` after editing `.env.development` or `vue.config.js`.)*

## 3. Dummy Data & Testing Cheatsheet (`src/mock/`)

All dummy data lives in `src/mock/` and is persisted in browser `sessionStorage`. Actions taken in one UseCase (for example, booking or modifying a loan) immediately reflect in other UseCases (like Authorization, Cancel, or Inquire) during local testing.

### A. Login Credentials (`src/mock/mockUsers.js`)

| Branch Code | User ID | Password | Role | Expected Result |
| :--- | :--- | :--- | :--- | :--- |
| `0001` | `TSTING` | `123` | Maker | Sign-on popup with last sign-on date → opens `MainMenu` (`1002`) |
| `0001` | `AUTH01` | `123` | Authorizer | Sign-on popup → opens `MainMenu` (`1002`) |
| `5016` | `TSTING` | `123` | Maker | Sign-on popup → opens `MainMenu` (`1002`) |
| `0001` | `WRONG` | `123` | — | Inline error: `"User ID is incorrect"` |
| `0001` | `TSTING` | `999` | — | Inline error: `"User Password is incorrect"` |

### B. Test Accounts — 13 Digits (`src/mock/mockLoanData.js`)

`MegaSet1000` uses `AccountNumberWithoutBranchCodeNumericDashes16` (`XXXX-XXXXXX-XX-X`), which takes **13 numeric digits** (without the 4-digit branch code).

| Raw Input (13 Digits) | Formatted Display | Currency | Remaining Limit | Expected Behavior |
| :--- | :--- | :--- | :--- | :--- |
| `0081123456000` | `0081-123456-00-0` | `PKR` | `400,000.00` | Valid for **Book Loan** (`1000` Set 3) & **Assign Limit** (`1000` Set 2) |
| `0000000000000` | `0000-000000-00-0` | `PKR` | `0.00` | **Book Loan** → `"No limit Available"` popup & clears input |
| `0082123456000` | `0082-123456-00-0` | `USD` | `0.00` | **Assign Limit** → `"Only PKR Accounts are Allowed for Limit"` |
| `3001008112345` | `3001-008112-34-5` | `PKR` | `600,000.00` | Pending **Authorization → Modify** sample (Northstar Textiles) |
| `4001008112345` | `4001-008112-34-5` | `PKR` | `600,000.00` | Pending **Authorization → Cancel** sample (Crescent Supplies) |

### C. Seed Loans (`src/mock/mockLoanData.js`)

Used in **Modify**, **Cancel**, **Inquire** (`MegaSet1000` Set 4), and **Authorization** (`MegaSet1006`):

| Loan No. / Year | Status | Auth Status | Expected Behavior |
| :--- | :--- | :--- | :--- |
| `0001` / `2026` | `Active` (`2026-12-10`) | `AUTHORIZED` | Valid for **Modify** & **Inquire**; **Cancel** → `"Deal not booked today. Deal can not be Cancelled"` |
| `0002` / `2026` | `Paid` | `AUTHORIZED` | **Modify** → `"Loan is Paid"` popup; opens read-only in **Inquire** |
| `0003` / `2026` | `Cancelled` | `AUTHORIZED` | **Modify** → `"Loan is Cancelled"`; **Cancel** → `"Deal is already Cancelled"` |
| `0004` / `2026` | `Active` (`2026-12-16`) | `PENDING` (`BOOK`) | **Modify** → `"Authorization is Pending against Loan No. 0004/2026"`; appears in **Authorization → Book**; valid for same-day **Cancel** |

### D. Per-UseCase Quick Test Matrix

* **Book Loan (`CRM_LN_UC1_BOOK_LOAN`):**
  1. Filter (`1000` Set 3): Enter `0000000000000` → click `Ok` → `"No limit Available"` + field clears.
  2. Filter (`1000` Set 3): Enter `0081123456000` → click `Ok` → opens `1005` (`Limit Balance: 400,000.00`).
  3. Main (`1005`): Test `No. of Days = 0` → alert & clears. Enter `Deal Amount = 10000`, `Doc Ref = ABCD / 1234 / 2026`, `Remarks = Test`, `No. of Days = 100`, `Base = FIXED RATE`, `Base Rate = 0.00`, `Spread Rate = 2.00` → `Profit Amount = 54.79`, `Receivable = 10,054.79`, `Book` enables.
  4. Click `Book` → parked-for-authorization alert and returns to `1003`; the voucher is shown after authorization instead.
* **Modify Loan (`CRM_LN_UC2_MODIFY_LOAN`):**
  1. Filter (`1000` Set 4): Test `0002/2026` (`"Loan is Paid"`), `0003/2026` (`"Loan is Cancelled"`), `0004/2026` (`"Authorization is Pending..."`).
  2. Filter (`1000` Set 4): Enter `0001/2026` → opens `1005` (`Modify` disabled). Edit `Remarks`, `Doc Ref`, or `No. of Days` → `Modify` enables (reverting re-disables). Click `Modify` → parked-for-auth alert & returns to `1003`.
* **Cancel Loan (`CRM_LN_UC3_CANCEL_LOAN`):**
  1. Test `0003/2026` (`"Deal is already Cancelled"`), `0001/2026` (`"Deal not booked today..."`).
  2. Test `0004/2026` (or a loan booked today) → opens read-only `1005` with `Cancel` button → parks cancellation for authorization.
* **Inquire Loan (`CRM_LN_UC4_INQUIRE_LOAN`):**
  1. Enter `0001/2026`, `0002/2026`, `0003/2026`, or `0004/2026` → opens read-only `1005` with `Back` and `Exit` only.
* **Authorization (`CRM_AU_UC1_AUTH_BOOK` / `UC2_AUTH_MODIFY` / `UC3_AUTH_CANCEL`):**
  1. `0004/2026` (plus any newly booked loan) appears in **Authorization → Book** (`1006`).
  2. Any modified loan appears in **Authorization → Modify**; any cancelled loan appears in **Authorization → Cancel**.
  3. Each pending-loan list shows loan number/year, account title/number, currency, pending action, and deal amount.
  4. Select row → click `View` (`1005`) → `Back` enables `Authorize` / `Reject`.
  5. In **Authorization → Book**, click `Authorize` → the loan is approved and voucher (`1007`) opens. `Print` downloads the formatted voucher PDF; `Ok` exits to `1003`.
* **Assign Limit (`CRM_LM_UC1_ASSIGN_LIMIT`):**
  1. Test `0082123456000` (USD) → `"Only PKR Accounts are Allowed for Limit"`.
  2. Test `0081123456000` (PKR) → enter formatted limit amount → parks for authorization.
* **Set Date (`CRM_SYS_UC0_SET_DATE`):**
  1. While `0004/2026` (or any pending loan) is unauthorized → `"Authorize Pending transaction"`.
  2. After authorizing/rejecting pending loans → pick a date strictly greater than current branch date → updates Vuex footer date globally.

### E. Resetting Dummy Data

Whenever you edit `mockLoanData.js` or want a clean slate:
| `0004` / `2026` | `Active` (today) | `PENDING` (`BOOK`) | **Modify** → `"Authorization is Pending against Loan No. 0004/2026"`; appears in **Authorization → Book**; valid for same-day **Cancel** |
| `0005` / `2026` | `Active` | `PENDING` (`BOOK`) | Additional **Authorization → Book** sample |
| `0006` / `2026` | `Active` | `PENDING` (`BOOK`) | Additional **Authorization → Book** sample |
| `0007` / `2026` | `Active` | `PENDING` (`MODIFY`) | Appears in **Authorization → Modify**; rejection restores original terms |
| `0008` / `2026` | `Active` | `PENDING` (`CANCEL`) | Appears in **Authorization → Cancel**; approval cancels the loan |

1. Open Chrome DevTools (`F12`) → **Console**.
2. Run:
   ```js
   sessionStorage.clear();
   location.reload();
   ```

## 4. UseCase Folder Map & Menu Wiring

| Menu Path | UseCase Folder & File (`src/UseCase/...`) | MegaSets Used |
| :--- | :--- | :--- |
| Main Menu → `Set Date` | `CRM_SYS_UC0_SET_DATE/CRM_SYS_UC0_SET_DATE.js` | `1000` (Set Date) |
| Limits → `Assign / Maintain` | `CRM_LM_UC1_ASSIGN_LIMIT/CRM_LM_UC1_ASSIGN_LIMIT.js` | `1000` (Set 2) |
| Loans → `Book` | `CRM_LN_UC1_BOOK_LOAN/CRM_LN_UC1_BOOK_LOAN.js` | `1000` (Set 3) → `1005` → `1007` |
| Loans → `Modify` | `CRM_LN_UC2_MODIFY_LOAN/CRM_LN_UC2_MODIFY_LOAN.js` | `1000` (Set 4) → `1005` |
| Loans → `Cancel` | `CRM_LN_UC3_CANCEL_LOAN/CRM_LN_UC3_CANCEL_LOAN.js` | `1000` (Set 4) → `1005` |
| Loans → `Inquire` | `CRM_LN_UC4_INQUIRE_LOAN/CRM_LN_UC4_INQUIRE_LOAN.js` | `1000` (Set 4) → `1005` |
| Authorization → `Book` | `CRM_AU_UC1_AUTH_BOOK/CRM_AU_UC1_AUTH_BOOK.js` | `1006` ↔ `1005` |
| Authorization → `Modify` | `CRM_AU_UC2_AUTH_MODIFY/CRM_AU_UC2_AUTH_MODIFY.js` | `1006` ↔ `1005` |
| Authorization → `Cancel` | `CRM_AU_UC3_AUTH_CANCEL/CRM_AU_UC3_AUTH_CANCEL.js` | `1006` ↔ `1005` |

## 5. Step-by-Step: Replacing Your Stub With a Real UseCase

1. **Pull latest `main` and create your branch:**
   ```bash
   git checkout main
   git pull origin main
   git checkout -b feat/<your-usecase-name>
   ```
2. **Edit only your assigned UseCase file** (`src/UseCase/<UC_ID>/<UC_ID>.js`). Replace the 2-line `createStubUseCase(...)` call with the standard Teresol v2 HOC structure (`defineUseCaseLoader` + `useUseCaseViewManager` + `FsmAjax`). Use `CRM_LN_UC1_BOOK_LOAN.js` and `CRM_LN_UC2_MODIFY_LOAN.js` as live reference examples.
3. **Import MegaSets from `@teresol-v2/mega-set100X`** (e.g., `import MegaSet1005 from "@teresol-v2/mega-set1005";`).
4. **Write real `fsm.post("<TRANSITION>", payload)` calls:**
   * Do **not** write `if (mock)` branches inside your UseCase.
   * `setupMockAxios.js` automatically intercepts `fsm.post(...)` and calls `src/mock/mockFsmRouter.js`.
   * Handle business errors (`mBoolean: true`) with `helper.alert(error, "Message")`.
5. **Screen navigation & exiting:**
   * Switch MegaSets inside your UseCase using `await activateView("MegaSet1005")` (and update `route.meta.title` if the screen title changes).
   * Return to `CreditManagement` (or `MainMenu`) using `await fsm.post("MS<N>_EXIT_BTN", {}); close(false);`.
6. **Important Table Gotcha (`MegaSet1006` & `MegaSet1007`):**
   * Always populate `.tableData` **before** calling `activateView(...)` and mutate `.tableData` directly rather than replacing the parent table config object.

## 6. Switching to Real Node FSM & Keycloak Later

Once the Node FSM servers are running:

1. Update the `VUE_APP_FSM_URL_*` entries in `.env.development` with the real server ports/URLs.
2. Flip `VUE_APP_USE_MOCK_FSM=false` (and `VUE_APP_USE_MOCK_AUTH=false` when using Keycloak).
3. Restart `npm run serve`. No changes to any UseCase file are required.