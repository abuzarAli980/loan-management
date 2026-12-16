# Loan Booking Frontend — Team Guide (Stubs, Dummy Data & UseCases)

This guide explains how the shared frontend shell works, what the stub files are for, how to run and test the project locally with dummy data, and how each teammate builds their assigned UseCase without causing Git merge conflicts.

---

## 1. What Are the Stub Files & `_stubFactory.js`?

Because `MainMenu.vue`, `CreditManagement.vue`, and `src/router/index.js` are already pre-wired to launch **all 9 UseCases**, Vue will fail to compile if any imported UseCase file is missing.

* **Stub files (`src/UseCase/<UC_ID>/<UC_ID>.js`):** Temporary 2-line placeholder UseCases. When you click any menu item in `MainMenu` (`1002`) or `CreditManagement` (`1003`), the stub opens a placeholder screen proving that the full pipeline—**Menu Click → Vue Router → `defineUseCaseLoader` → `useUseCaseViewManager` → Mock FSM `INIT` → `Exit` back to menu**—works end-to-end.
* **`src/UseCase/_stubFactory.js`:** A tiny helper that generates those placeholder UseCases dynamically so we don't repeat 50 lines of dummy boilerplate 9 times.
* **Why this helps the team:** Nobody needs to edit `router/index.js`, `MainMenu.vue`, or `CreditManagement.vue` while building their UseCase. You simply overwrite the 2 lines inside **your own** UseCase file with your real implementation.

---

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
   * `VUE_APP_USE_MOCK_AUTH=true` bypasses Keycloak and boots straight to `LoginView` (`MegaSet1001`).
   * `VUE_APP_USE_MOCK_FSM=true` intercepts all `/fsm/*` Axios calls (including automatic `INIT` and `KILL`) and routes them to `src/mock/mockFsmRouter.js`.

*(Note: Always stop and restart `npm run serve` after editing `.env.development`.)*

---

## 3. Dummy Data & Testing Cheatsheet (`src/mock/`)

All dummy data lives in `src/mock/` and is persisted in browser `sessionStorage`. This means actions taken in one UseCase (for example, booking a loan) immediately appear in other UseCases (like Authorization or Inquiry) during local testing.

### A. Login Credentials (`src/mock/mockUsers.js`)
| Branch Code | User ID | Password | Role | Expected Result |
| :--- | :--- | :--- | :--- | :--- |
| `0001` | `TSTING` | `123` | Maker | Sign-on popup with last sign-on date → opens `MainMenu` (`1002`) |
| `0001` | `AUTH01` | `123` | Authorizer | Sign-on popup → opens `MainMenu` (`1002`) |
| `5016` | `TSTING` | `123` | Maker | Sign-on popup → opens `MainMenu` (`1002`) |
| `0001` | `WRONG` | `123` | — | Inline error: `"User ID is incorrect"` |
| `0001` | `TSTING` | `999` | — | Inline error: `"User Password is incorrect"` |

### B. Test Accounts (`src/mock/mockLoanData.js`)
Used in **Book Loan** (`MegaSet1000` Set 3) and **Assign Limit** (`MegaSet1000` Set 2):

| Account No. | Customer No. | Currency | Remaining Limit | Expected Behavior |
| :--- | :--- | :--- | :--- | :--- |
| `1001008112345600` | `123456` | `PKR` | `400,000.00` | Valid for **Book Loan** and **Assign Limit** |
| `0000000000000000` | `000000` | `PKR` | `0.00` | **Book Loan** → `"No limit Available"` popup & clears input |
| `2001008112345600` | `999999` | `USD` | `0.00` | **Assign Limit** → `"Only PKR Accounts are Allowed for Limit"` |
| `3001008112345600` | `345678` | `PKR` | `600,000.00` | Pending **Authorization → Modify** sample (Northstar Textiles) |
| `4001008112345600` | `456789` | `PKR` | `600,000.00` | Pending **Authorization → Cancel** sample (Crescent Supplies) |

### C. Seed Loans (`src/mock/mockLoanData.js`)
Used in **Modify**, **Cancel**, **Inquire** (`MegaSet1000` Set 4), and **Authorization** (`MegaSet1006`):

| Loan No. / Year | Status | Auth Status | Expected Behavior |
| :--- | :--- | :--- | :--- |
| `0001` / `2026` | `Active` (older date) | `AUTHORIZED` | Opens in **Modify** & **Inquire**; **Cancel** → `"Deal not booked today. Deal can not be Cancelled"` |
| `0002` / `2026` | `Paid` | `AUTHORIZED` | **Modify** → `"Loan is Paid"` popup; opens read-only in **Inquire** |
| `0003` / `2026` | `Cancelled` | `AUTHORIZED` | **Modify** → `"Loan is Cancelled"`; **Cancel** → `"Deal is already Cancelled"` |
| `0004` / `2026` | `Active` (today) | `PENDING` (`BOOK`) | **Modify** → `"Authorization is Pending against Loan No. 0004/2026"`; appears in **Authorization → Book**; valid for same-day **Cancel** |
| `0005` / `2026` | `Active` | `PENDING` (`BOOK`) | Additional **Authorization → Book** sample |
| `0006` / `2026` | `Active` | `PENDING` (`BOOK`) | Additional **Authorization → Book** sample |
| `0007` / `2026` | `Active` | `PENDING` (`MODIFY`) | Appears in **Authorization → Modify**; rejection restores original terms |
| `0008` / `2026` | `Active` | `PENDING` (`CANCEL`) | Appears in **Authorization → Cancel**; approval cancels the loan |

### D. Resetting Dummy Data
If you want to reset all booked/modified/authorized mock records back to the original seed data:
1. Open Chrome DevTools (`F12`) → **Console**.
2. Run:
   ```js
   sessionStorage.clear();
   location.reload();
   ```

---

## 4. UseCase Folder Map & Menu Wiring

Every menu button is already wired to its UseCase folder below:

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

---

## 5. Step-by-Step: Replacing Your Stub With a Real UseCase

1. **Pull latest `main` and create your branch:**
   ```bash
   git checkout main
   git pull origin main
   git checkout -b feat/<your-usecase-name>
   ```
2. **Edit only your assigned UseCase file** (`src/UseCase/<UC_ID>/<UC_ID>.js`). Replace the 2-line `createStubUseCase(...)` call with the standard Teresol v2 HOC structure (`defineUseCaseLoader` + `useUseCaseViewManager` + `FsmAjax`).
3. **Import MegaSets from `@teresol-v2/mega-set100X`** (e.g., `import MegaSet1000 from "@teresol-v2/mega-set1000";`).
4. **Populate header/footer dynamically** using `getSessionFooter(store)` from `../../utilities/sessionFooter`:
   ```js
   import { useStore } from "vuex";
   import { getSessionFooter } from "../../utilities/sessionFooter";

   // Inside hocSetup(props):
   const store = useStore();
   const megaSet1005Config = ref({
     screenTitle: "Credit Management - Book Loan",
     ...getSessionFooter(store),
     componentProps: { /* ... */ },
   });
   ```
5. **Write real `fsm.post("<TRANSITION>", payload)` calls:**
   * Do **not** write `if (mock)` branches inside your UseCase.
   * `setupMockAxios.js` automatically intercepts `fsm.post(...)` and calls `src/mock/mockFsmRouter.js`.
   * If `mockFsmRouter.js` returns `{ mBoolean: true, errorMessage: "..." }`, `FsmAjax` automatically throws an `FsmResponseError`, which you catch and show with:
     ```js
     if (FsmAjax.isFsmError(error)) {
       await helper.alert(error, "Message");
     } else {
       await helper.alert(error, "Error");
     }
     ```
6. **Screen navigation & exiting:**
   * Move between MegaSets inside your UseCase using `await activateView("MegaSet1005")`.
   * Return to `CreditManagement` (or `MainMenu`) using:
     ```js
     await fsm.post("MS1000_EXIT_BTN");
     close(false);
     ```
7. **Adding a new mock transition (if needed):**
   * If your UseCase needs a transition not yet listed in `src/mock/mockFsmRouter.js`, add a clean `if (transition === "...")` branch under your `useCaseId` block.
8. **Important Table Gotcha (`MegaSet1006` & `MegaSet1007`):**
   * Always mutate `.tableData` in place (`config.value.componentProps.TransactionTableView.tableData = rows`) rather than replacing the whole `TransactionTableView` object.

---

## 6. Switching to Real Node FSM & Keycloak Later

Once the Node FSM servers are running:
1. Update the `VUE_APP_FSM_URL_*` entries in `.env.development` with the real server ports/URLs.
2. Flip `VUE_APP_USE_MOCK_FSM=false` (and `VUE_APP_USE_MOCK_AUTH=false` when using Keycloak).
3. Restart `npm run serve`. No changes to any UseCase file are required.