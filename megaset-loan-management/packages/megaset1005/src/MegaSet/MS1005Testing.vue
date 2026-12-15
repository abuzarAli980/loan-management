<template>
  <MegaSet1005
    :configObj="configurationObject"
    @onSubmit="onSubmit"
    @DealAmountTextBox-onBlur="(val) => logEvent('DealAmountTextBox-onBlur', val)"
    @DealAmountTextBox-onKeyUp="(val) => logEvent('DealAmountTextBox-onKeyUp', val)"
    @DocRefPart1TextBox-onBlur="(val) => logEvent('DocRefPart1TextBox-onBlur', val)"
    @DocRefPart2TextBox-onBlur="(val) => logEvent('DocRefPart2TextBox-onBlur', val)"
    @DocRefPart3TextBox-onBlur="(val) => logEvent('DocRefPart3TextBox-onBlur', val)"
    @RemarksTextBox-onBlur="(val) => logEvent('RemarksTextBox-onBlur', val)"
    @NoOfDaysTextBox-onBlur="(val) => logEvent('NoOfDaysTextBox-onBlur', val)"
    @BaseDropDown-onChange="(val) => logEvent('BaseDropDown-onChange', val)"
    @BaseRateTextBox-onBlur="(val) => logEvent('BaseRateTextBox-onBlur', val)"
    @SpreadRateTextBox-onBlur="(val) => logEvent('SpreadRateTextBox-onBlur', val)"
    @OdRateTextBox-onBlur="(val) => logEvent('OdRateTextBox-onBlur', val)"
    @BookButton-onClick="() => logEvent('BookButton-onClick')"
    @ModifyButton-onClick="() => logEvent('ModifyButton-onClick')"
    @CancelButton-onClick="() => logEvent('CancelButton-onClick')"
    @BackButton-onClick="() => logEvent('BackButton-onClick')"
    @ExitButton-onClick="() => logEvent('ExitButton-onClick')"
  />
</template>

<script>
import MegaSet1005 from '../MegaSet/MegaSet1005.vue';
import { reactive } from 'vue';

export default {
  components: {
    MegaSet1005
  },
  methods: {
    onSubmit(val) {
      console.log('onSubmit:', val);
    },
    logEvent(eventName, val) {
      console.log(eventName, val);
    }
  },
  setup() {
    return reactive({
      configurationObject: {
        screenTitle: 'Credit Management - Book Loan',
        statusDate: 'Sat - 05/11/2022',
        statusUser: '1023 - TESTING',
        componentProps: {
          // Section visibility (section1 is OFF for Book Loan)
          section1: { isVisible: false },
          section2: { isVisible: true },
          section3: { isVisible: true },
          section4: { isVisible: true },
          section5: { isVisible: true },
          section6: { isVisible: true },
          section7: { isVisible: true },

          // Section 1: Header (Hidden in Book)
          LoanNoYearTextBox: {
            label: 'Loan No. and Year',
            isVisible: false,
            LoanNoYearTextBoxValue: ''
          },
          StatusTextBox: {
            label: 'Status',
            isVisible: false,
            StatusTextBoxValue: ''
          },

          // Section 2: A/C Information (Disabled display fields)
          AccountNoTextBox: {
            label: 'A/C No.',
            isDisabled: true,
            isVisible: true,
            AccountNoTextBoxValue: '',
          },
          AccountTitleTextBox: {
            label: 'A/C Title',
            isDisabled: true,
            isVisible: true,
            AccountTitleTextBoxValue: '',
          },
          AccountCurrencyTextBox: {
            label: 'A/C Currency',
            isDisabled: true,
            isVisible: true,
            AccountCurrencyTextBoxValue: 'PAKISTANI RUPEES-586'
          },

          // Section 3: GL & Limits (Disabled display fields)
          AssetGlTextBox: {
            label: 'Asset GL',
            isDisabled: true,
            isVisible: true,
            AssetGlTextBoxValue: '',
            placeholder: 'A01001011000'
          },
          TotalLimitAmountTextBox: {
            label: 'Total Limit Amount',
            isDisabled: true,
            isVisible: true,
            TotalLimitAmountTextBoxValue: '',
            placeholder: '0.00'
          },
          IncomeGlTextBox: {
            label: 'Income GL',
            isDisabled: true,
            isVisible: true,
            IncomeGlTextBoxValue: '',
            placeholder: 'I01001011000'
          },
          LimitBalanceTextBox: {
            label: 'Limit Balance',
            isDisabled: true,
            isVisible: true,
            LimitBalanceTextBoxValue: '',
            placeholder: '0.00'
          },

          // Section 4: Deal Details
          GrantDateTextBox: {
            label: 'Grant Date',
            isDisabled: true,
            isVisible: true,
            GrantDateTextBoxValue: '',
            placeholder: 'DD/MM/YYYY'
          },
          DealAmountTextBox: {
            label: 'Deal Amount',
            isDisabled: false,
            isVisible: true,
            mandatory: true,
            inputLength: 2,
            dataType: 'decimal',
            placeholder: '0.00',
            DealAmountTextBoxValue: ''
          },
          DocRefPart1TextBox: {
            label: 'Document Ref. No.',
            isDisabled: false,
            isVisible: true,
            DocRefPart1TextBoxValue: ''
          },
          DocRefPart2TextBox: {
            label: '',
            isDisabled: false,
            isVisible: true,
            DocRefPart2TextBoxValue: ''
          },
          DocRefPart3TextBox: {
            label: '',
            isDisabled: false,
            isVisible: true,
            DocRefPart3TextBoxValue: ''
          },
          RemarksTextBox: {
            label: 'Remarks',
            isDisabled: false,
            isVisible: true,
            dataType: 'alphanumeric',
            RemarksTextBoxValue: ''
          },
          AccrualTextBox: {
            label: 'Accrual',
            isDisabled: true,
            isVisible: true,
            AccrualTextBoxValue: '0.00'
          },

          // Section 5: Repayment & Markup
          RepaymentRadioButton: {
            isDisabled: true,
            values: '',
            isVisible: true,
            bottomMargin: 0,
            dataType: 'bool',
            radioDisplay: 'block',
            RepaymentRadioButtonValue: 'Lump Sum',
            radioGroup: [
              { value: 'Lump Sum', label: 'Lump Sum', isDisabled: true }
            ]
          },
          TenorRadioButton: {
            isDisabled: true,
            values: '',
            isVisible: true,
            bottomMargin: 0,
            dataType: 'bool',
            radioDisplay: 'block',
            TenorRadioButtonValue: 'Days',
            radioGroup: [
              { value: 'Days', label: 'Days', isDisabled: true }
            ]
          },
          NoOfDaysTextBox: {
            label: 'No. of Days',
            isDisabled: false,
            isVisible: true,
            NoOfDaysTextBoxValue: ''
          },
          MaturityDateTextBox: {
            label: 'Mat Dt',
            isDisabled: true,
            isVisible: true,
            MaturityDateTextBoxValue: ''
          },
          BaseDropDown: {
            dropDownLabel: 'Base',
            isDisabled: false,
            isVisible: true,
            mandatory: true,
            BaseDropDownValue: 'FIXED RATE',
            BaseDropDownList: [
              { value: 'FIXED RATE', option: 'FIXED RATE' },
              { value: '1 Month KIBOR', option: '1 Month KIBOR' },
              { value: '3 Month KIBOR', option: '3 Month KIBOR' },
              { value: '6 Month KIBOR', option: '6 Month KIBOR' }
            ]
          },
          BaseRateTextBox: {
            label: 'Base Rate',
            isDisabled: false,
            isVisible: true,
            BaseRateTextBoxValue: ''
          },
          SpreadRateTextBox: {
            label: 'Spread Rate',
            isDisabled: false,
            isVisible: true,
            SpreadRateTextBoxValue: ''
          },
          ApplicableRateTextBox: {
            label: 'Applicable Rate',
            isDisabled: true,
            isVisible: true,
            ApplicableRateTextBoxValue: ''
          },
          // OdRateTextBox: {
          //   label: 'OD Rate',
          //   isDisabled: false,
          //   isVisible: true,
          //   mandatory: true,
          //   inputLength: 5,
          //   dataType: 'numeric',
          //   OdRateTextBoxValue: '2.00'
          // },

          // Section 6: Totals
          ProfitAmountTextBox: {
            label: 'Profit Amount',
            isDisabled: true,
            isVisible: true,
            ProfitAmountTextBoxValue: '0.00'
          },
          ReceivableAmountTextBox: {
            label: 'Receivable Amt. at mat.',
            isDisabled: true,
            isVisible: true,
            ReceivableAmountTextBoxValue: '0.00'
          },

          // Section 7: Buttons (Book visible & starts disabled until mandatory fields filled)
          BookButton: {
            label: 'Book',
            isDisabled: true,
            isVisible: true
          },
          ModifyButton: {
            label: 'Modify',
            isDisabled: true,
            isVisible: false
          },
          CancelButton: {
            label: 'Cancel',
            isDisabled: false,
            isVisible: false
          },
          BackButton: {
            label: 'Back',
            isDisabled: false,
            isVisible: true
          },
          ExitButton: {
            label: 'Exit',
            isDisabled: false,
            isVisible: true
          }
        }
      }
    });
  }
};
</script>