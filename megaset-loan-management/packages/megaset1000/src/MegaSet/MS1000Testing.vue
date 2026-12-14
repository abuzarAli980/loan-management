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
        componentProps: {
          BranchDropDown: {
            dropDownLabel: 'Branch',
            isVisible: true
          },
          CurrentDateBox: {
            label: 'Current Date',
            isVisible: true
          },
          NextDateBox: {
            label: 'Next Date',
            isVisible: true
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
