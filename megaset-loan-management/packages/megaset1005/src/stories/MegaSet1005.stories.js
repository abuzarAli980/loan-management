import MegaSet1005 from '../MegaSet/MegaSet1005.vue';
import { action } from '@storybook/addon-actions';

export default {
  title: 'MegaSet1005',
  component: MegaSet1005
};

// Reusable helper: starts from an existing booked loan with everything disabled,
// then applies only what changes for Book, Modify, Cancel, or Inquire.
function buildLoanConfig(screenTitle, overrides = {}) {
  const baseProps = {
    section1: { isVisible: true },
    section2: { isVisible: true },
    section3: { isVisible: true },
    section4: { isVisible: true },
    section5: { isVisible: true },
    section6: { isVisible: true },
    section7: { isVisible: true },

    LoanNoYearTextBox: { label: 'Loan No. and Year', isVisible: true, LoanNoYearTextBoxValue: '0001 / 2026' },
    StatusTextBox: { label: 'Status', isVisible: true, StatusTextBoxValue: 'Active' },

    AccountNoTextBox: { label: 'A/C No.', isDisabled: true, isVisible: true, AccountNoTextBoxValue: '10010081123456000' },
    AccountTitleTextBox: { label: 'A/C Title', isDisabled: true, isVisible: true, AccountTitleTextBoxValue: 'ABC COMPANY' },
    AccountCurrencyTextBox: { label: 'A/C Currency', isDisabled: true, isVisible: true, AccountCurrencyTextBoxValue: 'PAKISTANI RUPEES-586' },

    AssetGlTextBox: { label: 'Asset GL', isDisabled: true, isVisible: true, AssetGlTextBoxValue: 'A01001011000' },
    TotalLimitAmountTextBox: { label: 'Total Limit Amount', isDisabled: true, isVisible: true, TotalLimitAmountTextBoxValue: '500,000.00' },
    IncomeGlTextBox: { label: 'Income GL', isDisabled: true, isVisible: true, IncomeGlTextBoxValue: 'I01001011000' },
    LimitBalanceTextBox: { label: 'Limit Balance', isDisabled: true, isVisible: true, LimitBalanceTextBoxValue: '400,000.00' },

    GrantDateTextBox: { label: 'Grant Date', isDisabled: true, isVisible: true, GrantDateTextBoxValue: '19/10/2020' },
    DealAmountTextBox: { label: 'Deal Amount', isDisabled: true, isVisible: true, mandatory: false, inputLength: 15, dataType: 'numeric', DealAmountTextBoxValue: '10,000.00' },
    DocRefPart1TextBox: { label: 'Document Ref. No.', isDisabled: true, isVisible: true, mandatory: false, inputLength: 4, dataType: 'alphabetic', DocRefPart1TextBoxValue: 'ABCD' },
    DocRefPart2TextBox: { label: '', isDisabled: true, isVisible: true, mandatory: false, inputLength: 4, dataType: 'numeric', DocRefPart2TextBoxValue: '1234' },
    DocRefPart3TextBox: { label: '', isDisabled: true, isVisible: true, mandatory: false, inputLength: 4, dataType: 'numeric', DocRefPart3TextBoxValue: '2026' },
    RemarksTextBox: { label: 'Remarks', isDisabled: true, isVisible: true, mandatory: false, inputLength: 250, dataType: 'alphanumeric', RemarksTextBoxValue: 'Working capital financing' },
    AccrualTextBox: { label: 'Accrual', isDisabled: true, isVisible: true, AccrualTextBoxValue: '5.47' },

    RepaymentRadioButton: {
      isDisabled: true, values: '', isVisible: true, bottomMargin: 1, dataType: 'bool', radioDisplay: 'block',
      RepaymentRadioButtonValue: 'Lump Sum',
      radioGroup: [{ value: 'Lump Sum', label: 'Lump Sum', isDisabled: true }]
    },
    TenorRadioButton: {
      isDisabled: true, values: '', isVisible: true, bottomMargin: 1, dataType: 'bool', radioDisplay: 'block',
      TenorRadioButtonValue: 'Days',
      radioGroup: [{ value: 'Days', label: 'Days', isDisabled: true }]
    },
    NoOfDaysTextBox: { label: 'No. of Days', isDisabled: true, isVisible: true, mandatory: false, inputLength: 3, dataType: 'numeric', NoOfDaysTextBoxValue: '100' },
    MaturityDateTextBox: { label: 'Mat Dt', isDisabled: true, isVisible: true, MaturityDateTextBoxValue: '27/01/2021' },

    BaseDropDown: {
      dropDownLabel: 'Base', isDisabled: true, isVisible: true, mandatory: false,
      BaseDropDownValue: 'FIXED RATE',
      BaseDropDownList: [
        { value: 'FIXED RATE', option: 'FIXED RATE' },
        { value: '1 Month KIBOR', option: '1 Month KIBOR' },
        { value: '3 Month KIBOR', option: '3 Month KIBOR' },
        { value: '6 Month KIBOR', option: '6 Month KIBOR' }
      ]
    },
    BaseRateTextBox: { label: 'Base Rate', isDisabled: true, isVisible: true, inputLength: 5, dataType: 'numeric', BaseRateTextBoxValue: '0.00' },
    SpreadRateTextBox: { label: 'Spread Rate', isDisabled: true, isVisible: true, inputLength: 5, dataType: 'numeric', SpreadRateTextBoxValue: '2.00' },
    ApplicableRateTextBox: { label: 'Applicable Rate', isDisabled: true, isVisible: true, ApplicableRateTextBoxValue: '2.00' },
    OdRateTextBox: { label: 'OD Rate', isDisabled: true, isVisible: true, inputLength: 5, dataType: 'numeric', OdRateTextBoxValue: '5.00' },

    ProfitAmountTextBox: { label: 'Profit Amount', isDisabled: true, isVisible: true, ProfitAmountTextBoxValue: '54.79' },
    ReceivableAmountTextBox: { label: 'Receivable Amt. at mat.', isDisabled: true, isVisible: true, ReceivableAmountTextBoxValue: '10,054.79' },

    BookButton: { label: 'Book', isDisabled: true, isVisible: false },
    ModifyButton: { label: 'Modify', isDisabled: true, isVisible: false },
    CancelButton: { label: 'Cancel', isDisabled: false, isVisible: false },
    BackButton: { label: 'Back', isDisabled: false, isVisible: true },
    ExitButton: { label: 'Exit', isDisabled: false, isVisible: false }
  };

  // Merge each overridden component cleanly
  const merged = { ...baseProps };
  for (const [key, patch] of Object.entries(overrides)) {
    merged[key] = { ...baseProps[key], ...patch };
  }

  return {
    screenTitle,
    statusDate: 'Sat - 05/11/2022',
    statusUser: '1023 - TESTING',
    componentProps: merged
  };
}

const Template = (args) => ({
  components: { MegaSet1005 },
  setup() {
    return { args };
  },
  template: `<MegaSet1005 v-bind="args"
    @BookButton-onClick="bookClicked"
    @ModifyButton-onClick="modifyClicked"
    @CancelButton-onClick="cancelClicked"
    @BackButton-onClick="backClicked"
    @ExitButton-onClick="exitClicked"
  />`,
  methods: {
    bookClicked: action('BookButton-onClick'),
    modifyClicked: action('ModifyButton-onClick'),
    cancelClicked: action('CancelButton-onClick'),
    backClicked: action('BackButton-onClick'),
    exitClicked: action('ExitButton-onClick')
  }
});

// 1. BOOK LOAN
export const BookLoan = Template.bind({});
BookLoan.args = {
  configObj: buildLoanConfig('Credit Management - Book Loan', {
    section1: { isVisible: false },
    LoanNoYearTextBox: { isVisible: false },
    StatusTextBox: { isVisible: false },
    DealAmountTextBox: { isDisabled: false, mandatory: true, DealAmountTextBoxValue: '' },
    DocRefPart1TextBox: { isDisabled: false, mandatory: true, DocRefPart1TextBoxValue: '' },
    DocRefPart2TextBox: { isDisabled: false, mandatory: true, DocRefPart2TextBoxValue: '' },
    DocRefPart3TextBox: { isDisabled: false, mandatory: true, DocRefPart3TextBoxValue: '' },
    RemarksTextBox: { isDisabled: false, mandatory: true, RemarksTextBoxValue: '' },
    NoOfDaysTextBox: { isDisabled: false, mandatory: true, NoOfDaysTextBoxValue: '' },
    BaseDropDown: { isDisabled: false, mandatory: true },
    BaseRateTextBox: { isDisabled: false, mandatory: true, BaseRateTextBoxValue: '' },
    SpreadRateTextBox: { isDisabled: false, mandatory: true, SpreadRateTextBoxValue: '2.00' },
    OdRateTextBox: { isDisabled: false, mandatory: true, OdRateTextBoxValue: '2.00' },
    ProfitAmountTextBox: { ProfitAmountTextBoxValue: '0.00' },
    ReceivableAmountTextBox: { ReceivableAmountTextBoxValue: '0.00' },
    BookButton: { isVisible: true, isDisabled: true },
    ExitButton: { isDisabled: false, isVisible: true }
  })
};

// 2. MODIFY LOAN
export const ModifyLoan = Template.bind({});
ModifyLoan.args = {
  configObj: buildLoanConfig('Credit Management - Loan Modify', {
    DocRefPart1TextBox: { isDisabled: false, mandatory: true },
    DocRefPart2TextBox: { isDisabled: false, mandatory: true },
    DocRefPart3TextBox: { isDisabled: false, mandatory: true },
    RemarksTextBox: { isDisabled: false, mandatory: true },
    NoOfDaysTextBox: { isDisabled: false, mandatory: true }, // per note on p.11
    ModifyButton: { isVisible: true, isDisabled: true },   // enabled once user modifies a field
    ExitButton: { isDisabled: false, isVisible: true }
  })
};

// 3. CANCEL LOAN
export const CancelLoan = Template.bind({});
CancelLoan.args = {
  configObj: buildLoanConfig('Credit Management - Loan Cancel', {
    CancelButton: { isVisible: true, isDisabled: false },
    ExitButton: { isDisabled: false, isVisible: true }
  })
};

// 4. INQUIRE LOAN
export const InquireLoan = Template.bind({});
InquireLoan.args = {
  configObj: buildLoanConfig('Credit Management - Loan Inquire', {
    ExitButton: { isDisabled: false, isVisible: true }
    // Everything disabled, Book/Modify/Cancel all hidden; only Back & Exit visible
  })
};

// 5 . VIEW IN AUTHORIZE
export const ViewAuthorizeLoan = Template.bind({});
ViewAuthorizeLoan.args = {
  configObj: buildLoanConfig('Authorize - Loan Inquire', {
    ExitButton: { isDisabled: true, isVisible: false }
    // Everything disabled, Book/Modify/Cancel all hidden; only Back visible
  })
};