// MegaSet1508.stories.js

import MegaSet1508 from "../MegaSet/MegaSet1508.vue";
import { ref } from "vue";
import { action } from "@storybook/addon-actions";

export default {
  /* 👇 The title prop is optional.
   * See https://storybook.js.org/docs/vue/configure/overview#configure-story-loading
   * to learn how to generate automatic titles
   */
  title: "MegaSet1508",
  component: MegaSet1508,
};

const configurationObject = {
  screenTitle: 'Megaset1508',
  componentProps: {
    PoolCodeDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Pool Code',
      defaultValue: ref('Select'),
      ddoptions: [
        {
          value: 'Code 1',
          option: 'Code 1'
        },
        {
          value: 'Code 2',
          option: 'Code 2'
        },
        {
          value: 'Code 3',
          option: 'Code 3'
        },
        {
          value: 'Code 4',
          option: 'Code 4'
        }
      ]
    },
    PoolDescriptionTextBox: {
      isVisible: ref(true),
      isDisabled: ref(false),
      mandatory: ref(false),
      label: 'Pool Description',
      PoolDescriptionTextBoxValue: '',
      inputLength: 300,
    },
    AccTypeAlphaNumEle: {
      AccTypeAlphaNumEleValue: 'asdasds',
      isVisible: true,
      spanInputLeft:4,
      spanInputRight:16,
      spanInputButton:4,
      spanLabels:8,
      spanInputs:13,
      label: 'Account Type',
      isDisabled: true,
      isDisabledRight: true,
      isDisabledLeft: true,
      mandatory: ref(true)
    },
    FacilityTypeDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Facility Type',
      defaultValue: ref('Select'),
      ddoptions: [
        {
          value: 'Type 1',
          option: 'Type 1'
        },
        {
          value: 'Type 2',
          option: 'Type 2'
        },
        {
          value: 'Type 3',
          option: 'Type 3'
        },
        {
          value: 'Type 4',
          option: 'Type 4'
        }
      ]
    },
    FinancingSBPCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Financing From SBP",
      values: "",
    },
    AccrualParticipationCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Accrual Participation",
      values: "",
    },
    AllowedAccountLevelCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Partially Allowed In Account Level",
      values: "",
    },
    AllowedDealLevelCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Partially Allowed In Deal Level",
      values: "",
    },
    AddButton: {
      nativeType: 'button',
      label: 'Add',
      isVisible: ref(true)
    },
    AccCodeDescriptionTable: {
      isDisabled: ref(false),
      isVisible: ref(true),
      tableData: [
        {
          id: '1',
          Account_Code: '801',
          Description: 'BAL OTHR BNK SAV IBB - 1'
        },
        {
          id: '2',
          Account_Code: '802',
          Description: 'BAL OTHR BNK SAV IBB - 2'
        },
        {
          id: '3',
          Account_Code: '803',
          Description: 'BAL OTHR BNK SAV IBB - 3'
        }
      ],
      tableColumns: [
        {
          prop: 'Account_Code',
          label: 'Account Code',
          align: 'left',
          columnsWidth: '15'
        },
        {
          prop: 'Description',
          label: 'Description',
          align: 'left',
          columnsWidth: '80'
        }
      ]
    },
    UpdateButton: {
      nativeType: 'button',
      label: 'Update',
      isVisible: ref(true)
    },
    DeleteButton: {
      nativeType: 'button',
      label: 'Delete',
      isVisible: ref(true)
    },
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
    SaveButton: {
      nativeType: 'submit',
      label: 'Save',
      isVisible: ref(true)
    },
    BackButton: {
      nativeType: 'button',
      label: 'Back',
      isVisible: ref(true)
    },
    ExitButton: {
      nativeType: 'button',
      label: 'Exit',
      isVisible: ref(true)
    }
  }
};

const configurationObject_1 = {
  screenTitle: 'Megaset1508',
  componentProps: {
    PoolCodeDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Pool Code',
      defaultValue: ref('Select'),
      ddoptions: [
        {
          value: 'Code 1',
          option: 'Code 1'
        },
        {
          value: 'Code 2',
          option: 'Code 2'
        },
        {
          value: 'Code 3',
          option: 'Code 3'
        },
        {
          value: 'Code 4',
          option: 'Code 4'
        }
      ]
    },
    PoolDescriptionTextBox: {
      isVisible: ref(true),
      isDisabled: ref(false),
      mandatory: ref(false),
      label: 'Pool Description',
      PoolDescriptionTextBoxValue: '',
      inputLength: 300,
    },
    AccTypeAlphaNumEle: {
      AccTypeAlphaNumEleValue: 'asdasds',
      isVisible: true,
      spanInputLeft:4,
      spanInputRight:16,
      spanInputButton:4,
      spanLabels:8,
      spanInputs:13,
      label: 'Account Type',
      isDisabled: true,
      isDisabledRight: true,
      isDisabledLeft: true,
      mandatory: ref(true)
    },
    FacilityTypeDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Facility Type',
      defaultValue: ref('Select'),
      ddoptions: [
        {
          value: 'Type 1',
          option: 'Type 1'
        },
        {
          value: 'Type 2',
          option: 'Type 2'
        },
        {
          value: 'Type 3',
          option: 'Type 3'
        },
        {
          value: 'Type 4',
          option: 'Type 4'
        }
      ]
    },
    FinancingSBPCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Financing From SBP",
      values: "",
    },
    AccrualParticipationCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Accrual Participation",
      values: "",
    },
    AllowedAccountLevelCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Partially Allowed In Account Level",
      values: "",
    },
    AllowedDealLevelCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Partially Allowed In Deal Level",
      values: "",
    },
    AddButton: {
      nativeType: 'button',
      label: 'Add',
      isVisible: ref(true)
    },
    AccCodeDescriptionTable: {
      isDisabled: ref(false),
      isVisible: ref(true),
      tableData: [
        {
          id: '1',
          Account_Code: '801',
          Description: 'BAL OTHR BNK SAV IBB - 1'
        },
        {
          id: '2',
          Account_Code: '802',
          Description: 'BAL OTHR BNK SAV IBB - 2'
        },
        {
          id: '3',
          Account_Code: '803',
          Description: 'BAL OTHR BNK SAV IBB - 3'
        }
      ],
      tableColumns: [
        {
          prop: 'Account_Code',
          label: 'Account Code',
          align: 'left',
          columnsWidth: '15'
        },
        {
          prop: 'Description',
          label: 'Description',
          align: 'left',
          columnsWidth: '80'
        }
      ]
    },
    UpdateButton: {
      nativeType: 'button',
      label: 'Update',
      isVisible: ref(true)
    },
    DeleteButton: {
      nativeType: 'button',
      label: 'Delete',
      isVisible: ref(true)
    },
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
    SaveButton: {
      nativeType: 'submit',
      label: 'Save',
      isVisible: ref(true)
    },
    BackButton: {
      nativeType: 'button',
      label: 'Back',
      isVisible: ref(true)
    },
    ExitButton: {
      nativeType: 'button',
      label: 'Exit',
      isVisible: ref(true)
    }
  }
};

const configurationObject_2 = {
  screenTitle: 'Megaset1508',
  componentProps: {
    PoolCodeDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Pool Code',
      defaultValue: ref('Select'),
      ddoptions: [
        {
          value: 'Code 1',
          option: 'Code 1'
        },
        {
          value: 'Code 2',
          option: 'Code 2'
        },
        {
          value: 'Code 3',
          option: 'Code 3'
        },
        {
          value: 'Code 4',
          option: 'Code 4'
        }
      ]
    },
    PoolDescriptionTextBox: {
      isVisible: ref(true),
      isDisabled: ref(false),
      mandatory: ref(false),
      label: 'Pool Description',
      PoolDescriptionTextBoxValue: '',
      inputLength: 300,
    },
    AccTypeAlphaNumEle: {
      AccTypeAlphaNumEleValue: 'asdasds',
      isVisible: true,
      spanInputLeft:4,
      spanInputRight:16,
      spanInputButton:4,
      spanLabels:8,
      spanInputs:13,
      label: 'Account Type',
      isDisabled: true,
      isDisabledRight: true,
      isDisabledLeft: true,
      mandatory: ref(true)
    },
    FacilityTypeDropDown: {
      isDisabled: ref(false),
      mandatory: ref(true),
      isVisible: ref(true),
      dropDownLabel: 'Facility Type',
      defaultValue: ref('Select'),
      ddoptions: [
        {
          value: 'Type 1',
          option: 'Type 1'
        },
        {
          value: 'Type 2',
          option: 'Type 2'
        },
        {
          value: 'Type 3',
          option: 'Type 3'
        },
        {
          value: 'Type 4',
          option: 'Type 4'
        }
      ]
    },
    FinancingSBPCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Financing From SBP",
      values: "",
    },
    AccrualParticipationCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Accrual Participation",
      values: "",
    },
    AllowedAccountLevelCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Partially Allowed In Account Level",
      values: "",
    },
    AllowedDealLevelCheckBox: {
      isDisabled: false,
      isVisible: true,
      checkBoxLabel: "Partially Allowed In Deal Level",
      values: "",
    },
    AddButton: {
      nativeType: 'button',
      label: 'Add',
      isVisible: ref(false)
    },
    AccCodeDescriptionTable: {
      isDisabled: ref(false),
      isVisible: ref(true),
      tableData: [
        {
          id: '1',
          Account_Code: '801',
          Description: 'BAL OTHR BNK SAV IBB - 1'
        },
        {
          id: '2',
          Account_Code: '802',
          Description: 'BAL OTHR BNK SAV IBB - 2'
        },
        {
          id: '3',
          Account_Code: '803',
          Description: 'BAL OTHR BNK SAV IBB - 3'
        }
      ],
      tableColumns: [
        {
          prop: 'Account_Code',
          label: 'Account Code',
          align: 'left',
          columnsWidth: '15'
        },
        {
          prop: 'Description',
          label: 'Description',
          align: 'left',
          columnsWidth: '80'
        }
      ]
    },
    UpdateButton: {
      nativeType: 'button',
      label: 'Update',
      isVisible: ref(false)
    },
    DeleteButton: {
      nativeType: 'button',
      label: 'Delete',
      isVisible: ref(false)
    },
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
    SaveButton: {
      nativeType: 'submit',
      label: 'Save',
      isVisible: ref(true)
    },
    BackButton: {
      nativeType: 'button',
      label: 'Back',
      isVisible: ref(true)
    },
    ExitButton: {
      nativeType: 'button',
      label: 'Exit',
      isVisible: ref(true)
    }
  }
};

const Template = (args) => ({
  components: { MegaSet1508 },
  setup() {
    return { args };
  },
  template: `<MegaSet1508 v-bind="args" 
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

export const MS_1508_1 = Template.bind({});
MS_1508_1.args = { configObj: configurationObject_1 };

export const MS_1508_2 = Template.bind({});
MS_1508_2.args = { configObj: configurationObject_2 };