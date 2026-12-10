import MegaSet1514 from "../MegaSet/MegaSet1514.vue";
import { ref } from "vue";
import { action } from "@storybook/addon-actions";

export default {
  title: "MegaSet1514",
  component: MegaSet1514,
};

const configurationObject = {
  componentProps: {
    BalancePoolDatePicker: {
      BalancePoolDatePickerValue: '',
      isVisible: true,
      mandatory: true,
      datePickerLabel: 'Pool Balancing Date',
      isDisabled: false
    },
    ImportedTill: {
      value: 'Thu, Jan 16, 2025'
    },
    ExecPoolBalanceButton: {
      isVisible: true,
      label: 'Execute Pool Balancing',
      isDisabled: false,
      nativeType: 'submit'
    },
  }
};

const Template = (args) => ({
  components: { MegaSet1514 },
  setup() {
    return { args };
  },
  template: `<MegaSet1514 v-bind="args" 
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
