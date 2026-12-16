<template>
  <MegaSet1000 :configObj="configurationObject" @onSubmit="onSubmit" />
</template>
<script>
import MegaSet1000 from '../MegaSet/MegaSet1000.vue';
import { reactive } from 'vue';
export default {
  components: {
    MegaSet1000
  },
  methods: {
    onSubmit(val) {
      console.log(val);
    }
  },
  setup() {
    return reactive({
      configurationObject: {
        screenTitle: 'Loan Information',
        statusDate: 'Sat - 05/11/2022',
        statusUser: '1023 - TESTING',
        componentProps: {
          BranchDropDown: {
            dropDownLabel: 'Branch',
            isVisible: true
          },

          CurrentDatePicker: {
              CurrentDatePickerValue: '',
              isVisible: true,
              datePickerLabel: 'Current Date',
              mandatory: true,
              isDisabled: false
            },
          NextDatePicker: {
              NextDatePickerValue: '',
              isVisible: true,
              datePickerLabel: 'Next Date',
              mandatory: true,
              isDisabled: false
            },
          OkButton: {
            isVisible: true,
            label: 'Ok'
          },
          ExitButton: {
            isVisible: true,
            label: 'Exit'
          },
          AccountNoTextBox: {
            label: 'Customer A/c No',
            isVisible: true
          },
          AcTitleTextBox: {
            isVisible: true,
            label: 'A/C Title'
          },

          LoanNumberTextBox: {
            LoanNumberTextBoxValue: '',
            isVisible: true,
            label: 'Loan No.',
            dataType: 'alphaNumeric',
            inputLength: 4,
            backgroundColor: 'White',
            isDisabled: false
          },
          LoanYearTextBox: {
            isDisabled: false,
            isVisible: true,
            backgroundColor: 'white',
            label: '/',
            LoanYearTextBoxValue: '2022'
          },
        }
      }
    });
  }
};
</script>
