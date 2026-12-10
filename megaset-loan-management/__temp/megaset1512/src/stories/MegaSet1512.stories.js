// MegaSet1512.stories.js

import MegaSet1512 from "../MegaSet/MegaSet1512.vue";
import { ref } from "vue";
import { action } from "@storybook/addon-actions";

export default {
  /* 👇 The title prop is optional.
   * See https://storybook.js.org/docs/vue/configure/overview#configure-story-loading
   * to learn how to generate automatic titles
   */
  title: "MegaSet1512",
  component: MegaSet1512,
};

const configurationObject = {
  screenTitle: 'Megaset1512',
  componentProps: {
    RemarksTextBox: {
      isVisible: ref(true),
      isDisabled: ref(false),
      label: 'Remarks',
      RemarksTextBoxValue: '',
      inputLength: 30,
      mandatory: ref(true)
    },
    AuthorizeButton: {
      nativeType: 'button',
      label: 'Authorize',
      isVisible: ref(true)
    },
    RejectButton: {
      nativeType: 'button',
      label: 'Reject',
      isVisible: ref(true)
    },
    PoolCodeDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Pool Code',
      defaultValue: ref('TestB'),
      ddoptions: [
        {
          value: 'TestA',
          option: 'TestA'
        },
        {
          value: 'TestB',
          option: 'TestB'
        },
        {
          value: 'TestC',
          option: 'TestC'
        }
      ]
    },
    BranchDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Branch',
      defaultValue: ref('5001 - IB-SHAHRA-E-FAISAL'),
      ddoptions: [
        {
          value: '5001 - IB-SHAHRA-E-FAISAL',
          option: '5001 - IB-SHAHRA-E-FAISAL'
        },
        {
          value: '5002 - IC-GULISTAN-E-JAUHAR',
          option: '5002 - IC-GULISTAN-E-JAUHAR'
        },
        {
          value: '5003 - IP-NIPA',
          option: '5003 - IP-NIPA'
        }
      ]
    },
    AccTypeAlphaNumEle: {
      AccTypeAlphaNumEleValue: 'asdasds',
      isVisible: true,
      spanInputLeft:4,
      spanInputRight:16,
      spanInputButton:4,
      spanLabels:8,
      spanInputs:15,
      label: 'Account Type',
      isDisabled: true,
      isDisabledRight: true,
      isDisabledLeft: true,
      mandatory: ref(true)
    },
    CustomerNumAlphaNumEle: {
      CustomerNumAlphaNumEleValue: 'asdasds',
      isVisible: true,
      spanInputLeft:4,
      spanInputRight:16,
      spanInputButton:4,
      spanLabels:8,
      spanInputs:15,
      label: 'Customer No',
      isDisabled: true,
      isDisabledRight: true,
      isDisabledLeft: true,
      mandatory: ref(true)
    },
    AccountNumAlphaNumEle: {
      AccountNumAlphaNumEleValue: 'asdasds',
      isVisible: true,
      spanInputLeft:0,
      spanInputRight:20,
      spanInputButton:4,
      spanLabels:8,
      spanInputs:15,
      label: 'Account No',
      isDisabled: true,
      isDisabledRight: true,
      isDisabledLeft: true,
      mandatory: ref(true)
    },
    OwnBankDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Own Bank',
      defaultValue: ref('Bank Al Habib Limited'),
      ddoptions: [
        {
          value: 'Bank Al Habib Limited',
          option: 'Bank Al Habib Limited'
        },
        {
          value: 'HBL',
          option: 'HBL'
        },
        {
          value: 'JS Bank',
          option: 'JS Bank'
        }
      ]
    },
    PSRBankTextBox: {
      label: "Profit Sharing Ratio (PSR) Bank",
      dataType: "alphaNumeric",
      inputLength: 30,
      textColor: "black",
      labelColor: "black",
      labelFontWeight: "",
      mandatory: true,
      backgroundColor: "white",
      autoFocusTextBox: "Currency",
      textAlignment: "left",
      inputColor: "black",
      PSRBankTextBoxValue: "20.00000",
      isDisabled: false,
      isVisible: true,
    },
    OwnCustomerWeightageTextBox: {
      label: "Own Customer Weightage",
      dataType: "alphaNumeric",
      inputLength: 30,
      textColor: "black",
      labelColor: "black",
      labelFontWeight: "",
      mandatory: false,
      backgroundColor: "white",
      autoFocusTextBox: "Currency",
      textAlignment: "left",
      inputColor: "black",
      OwnCustomerWeightageTextBoxValue: "80.00000",
      isDisabled: false,
      isVisible: true,
    },
    SaveButton: {
      nativeType: 'submit',
      label: 'Save',
      isVisible: ref(true)
    },
    BackButton: {
      nativeType: 'button',
      label: 'Back',
      isVisible: ref(true)
    }
  }
};

const configurationObject_1 = {
  screenTitle: 'Megaset1512',
  componentProps: {
    RemarksTextBox: {
      isVisible: ref(false),
      isDisabled: ref(false),
      label: 'Remarks',
      RemarksTextBoxValue: '',
      inputLength: 30,
      mandatory: ref(true)
    },
    AuthorizeButton: {
      nativeType: 'button',
      label: 'Authorize',
      isVisible: ref(true)
    },
    RejectButton: {
      nativeType: 'button',
      label: 'Reject',
      isVisible: ref(true)
    },
    PoolCodeDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Pool Code',
      defaultValue: ref('TestB'),
      ddoptions: [
        {
          value: 'TestA',
          option: 'TestA'
        },
        {
          value: 'TestB',
          option: 'TestB'
        },
        {
          value: 'TestC',
          option: 'TestC'
        }
      ]
    },
    BranchDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Branch',
      defaultValue: ref('5001 - IB-SHAHRA-E-FAISAL'),
      ddoptions: [
        {
          value: '5001 - IB-SHAHRA-E-FAISAL',
          option: '5001 - IB-SHAHRA-E-FAISAL'
        },
        {
          value: '5002 - IC-GULISTAN-E-JAUHAR',
          option: '5002 - IC-GULISTAN-E-JAUHAR'
        },
        {
          value: '5003 - IP-NIPA',
          option: '5003 - IP-NIPA'
        }
      ]
    },
    AccTypeAlphaNumEle: {
      AccTypeAlphaNumEleValue: 'asdasds',
      isVisible: true,
      spanInputLeft:4,
      spanInputRight:16,
      spanInputButton:4,
      spanLabels:8,
      spanInputs:15,
      label: 'Account Type',
      isDisabled: true,
      isDisabledRight: true,
      isDisabledLeft: true,
      mandatory: ref(true)
    },
    CustomerNumAlphaNumEle: {
      CustomerNumAlphaNumEleValue: 'asdasds',
      isVisible: true,
      spanInputLeft:4,
      spanInputRight:16,
      spanInputButton:4,
      spanLabels:8,
      spanInputs:15,
      label: 'Customer No',
      isDisabled: true,
      isDisabledRight: true,
      isDisabledLeft: true,
      mandatory: ref(true)
    },
    AccountNumAlphaNumEle: {
      AccountNumAlphaNumEleValue: 'asdasds',
      isVisible: true,
      spanInputLeft:0,
      spanInputRight:20,
      spanInputButton:4,
      spanLabels:8,
      spanInputs:15,
      label: 'Account No',
      isDisabled: true,
      isDisabledRight: true,
      isDisabledLeft: true,
      mandatory: ref(true)
    },
    OwnBankDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Own Bank',
      defaultValue: ref('Bank Al Habib Limited'),
      ddoptions: [
        {
          value: 'Bank Al Habib Limited',
          option: 'Bank Al Habib Limited'
        },
        {
          value: 'HBL',
          option: 'HBL'
        },
        {
          value: 'JS Bank',
          option: 'JS Bank'
        }
      ]
    },
    PSRBankTextBox: {
      label: "Profit Sharing Ratio (PSR) Bank",
      dataType: "alphaNumeric",
      inputLength: 30,
      textColor: "black",
      labelColor: "black",
      labelFontWeight: "",
      mandatory: true,
      backgroundColor: "white",
      autoFocusTextBox: "Currency",
      textAlignment: "left",
      inputColor: "black",
      PSRBankTextBoxValue: "20.00000",
      isDisabled: false,
      isVisible: true,
    },
    OwnCustomerWeightageTextBox: {
      label: "Own Customer Weightage",
      dataType: "alphaNumeric",
      inputLength: 30,
      textColor: "black",
      labelColor: "black",
      labelFontWeight: "",
      mandatory: false,
      backgroundColor: "white",
      autoFocusTextBox: "Currency",
      textAlignment: "left",
      inputColor: "black",
      OwnCustomerWeightageTextBoxValue: "80.00000",
      isDisabled: false,
      isVisible: true,
    },
    SaveButton: {
      nativeType: 'submit',
      label: 'Save',
      isVisible: ref(true)
    },
    BackButton: {
      nativeType: 'button',
      label: 'Back',
      isVisible: ref(true)
    }
  }
};

const Template = (args) => ({
  components: { MegaSet1512 },
  setup() {
    return { args };
  },
  template: `<MegaSet1512 v-bind="args" 
    @NameTextBox-onBlur="NameTextBox-onBlur" 
    @AddressTextBox-onBlur="AddressTextBox-onBlur"
    />`,
  methods: {
    "NameTextBox-onBlur": action("NameTextBox-onBlur"),
    "AddressTextBox-onBlur": action("AddressTextBox-onBlur"),
  },
});

export const Primary = Template.bind({});
Primary.args = { configObj: configurationObject };

export const MS_1512_1 = Template.bind({});
MS_1512_1.args = { configObj: configurationObject_1 };
