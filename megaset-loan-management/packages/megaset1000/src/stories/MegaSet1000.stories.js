// MegaSet1000.stories.js

import MegaSet1000 from '../MegaSet/MegaSet1000.vue';
import { ref } from 'vue';
import { action } from '@storybook/addon-actions';

export default {
  /* 👇 The title prop is optional.
   * See https://storybook.js.org/docs/vue/configure/overview#configure-story-loading
   * to learn how to generate automatic titles
   */
  title: 'MegaSet1000',
  component: MegaSet1000
};

const screenStatus = {
  screenTitle: 'Loan Information',
  statusDate: 'Sat - 05/11/2022',
  statusUser: '1023 - TESTING'
};

const configurationObject = {
  ...screenStatus,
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
    CustomerNoTextBox: {
      label: "Customer No.",
      dataType: "alphaNumeric",
      inputLength: 30,
      textColor: "black",
      labelColor: "black",
      labelFontWeight: "",
      mandatory: false,
      backgroundColor: "white",
      textAlignment: "left",
      CustomerNoTextBoxValue: "",
      isDisabled: false,
      isVisible: true,
    },

    AccountNoTextBox: {
      label: 'Customer A/c No',
      isVisible: true
    },

    AcTitleTextBox: {
      isVisible: true,
      label: 'Account Title'
    },

    LoanNumberTextBox: {
            LoanNumberTextBoxValue: '',
            isVisible: true,
            label: 'Loan No.',
            inputLength: 4,
            dataType: 'alphaNumeric',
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
};

const configurationObject1 = {
  ...screenStatus,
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
  }
};

const configurationObject2 = {
  ...screenStatus,
  componentProps: {
    BranchDropDown: {
      dropDownLabel: 'Branch',
      isVisible: true
    },
    CustomerNoTextBox: {
      label: "Customer No.",
      dataType: "alphaNumeric",
      inputLength: 30,
      textColor: "black",
      labelColor: "black",
      labelFontWeight: "",
      mandatory: false,
      backgroundColor: "white",
      textAlignment: "left",
      CustomerNoTextBoxValue: "",
      isDisabled: false,
      isVisible: true,
    },
    LimitTextBox: {
      LimitTextBoxValue: '',
      label: 'Limit',
      inputLength: 15,
      dataType: 'numeric',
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
  }
};

const configurationObject3 = {
  ...screenStatus,
  componentProps: {
    AccountNoTextBox: {
      label: 'Customer A/c No',
      isVisible: true
    },
    AcTitleTextBox: {
      isVisible: true,
      label: 'Account Title'
    },
    OkButton: {
      isVisible: true,
      label: 'Ok'
    },
    ExitButton: {
      isVisible: true,
      label: 'Exit'
    },
  }
};

const configurationObject4 = {
  ...screenStatus,
  componentProps: {
    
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
    OkButton: {
      isVisible: true,
      label: 'Ok'
    },
    ExitButton: {
      isVisible: true,
      label: 'Exit',
    },
  }
};

const Template = (args) => ({
  components: { MegaSet1000 },
  setup() {
    return {
      args
    };
  },
  template: `<MegaSet1000 v-bind="args"/>`,
  // methods: {
  //   'NameTextBox-onBlur': action('NameTextBox-onBlur'),
  //   'AddressTextBox-onBlur': action('AddressTextBox-onBlur')
  // }
});

// const Template1 = (args) => ({
//   components: { MegaSet1000 },
//   setup() {
//     return { args };
//   },
//   template: `<MegaSet1000 v-bind="args"
//     @NameTextBox-onBlur="NameTextBox-onBlur"
//     @AddressTextBox-onBlur="AddressTextBox-onBlur"
//     />`,
//   methods: {
//     'NameTextBox-onBlur': action('NameTextBox-onBlur'),
//     'AddressTextBox-onBlur': action('AddressTextBox-onBlur')
//   }
// });

export const Primary = Template.bind({});
Primary.args = { configObj: configurationObject };

export const SS_UTIL_130_Set1 = Template.bind({});
SS_UTIL_130_Set1.args = { configObj: configurationObject1 };

export const SS_UTIL_130_Set2 = Template.bind({});
SS_UTIL_130_Set2.args = { configObj: configurationObject2 };

export const SS_UTIL_130_Set3 = Template.bind({});
SS_UTIL_130_Set3.args = { configObj: configurationObject3 };

export const SS_UTIL_130_Set4 = Template.bind({});
SS_UTIL_130_Set4.args = { configObj: configurationObject4 };
