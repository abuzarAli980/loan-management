// MegaSet1006.stories.js

import MegaSet1006 from "../MegaSet/MegaSet1006.vue";
import { ref } from "vue";
import { action } from "@storybook/addon-actions";

export default {
  /* 👇 The title prop is optional.
   * See https://storybook.js.org/docs/vue/configure/overview#configure-story-loading
   * to learn how to generate automatic titles
   */
  title: "MegaSet1006",
  component: MegaSet1006,
};

const configurationObject = {
  screenTitle: "Transaction List",
  statusDate: "Sat - 05/11/2022",
  statusUser: "1023 - TESTING",
  componentProps: {
    TransactionTableView: {
      tableWidth: 100,
      tableHeight: "220px",
      tableData: [
        {
          id: 1,
          transaction_no: "1",
          ac_title: "ABC Company",
          ac_no: "10010081123456011",
          currency: "PKR"
        },
        {
          id: 2,
          transaction_no: "2",
          ac_title: "XYZ Traders",
          ac_no: "10010081123456012",
          currency: "PKR"
        }
      ],
      tableColumns: [
        { prop: "transaction_no", label: "Transaction No.", align: "center", columnsWidth: "10" },
        { prop: "ac_title", label: "A/C Title", align: "center", columnsWidth: "10" },
        { prop: "ac_no", label: "A/C No.", align: "center", columnsWidth: "10" },
        { prop: "currency", label: "Currency", align: "center", columnsWidth: "10" }
      ],
      isVisible: true
    },
    NextButton: { isVisible: true, isDisabled: false, nativeType: "button", label: "Next" },
    ViewButton: { isVisible: true, isDisabled: false, nativeType: "button", label: "View" },
    AuthorizeButton: { isVisible: true, isDisabled: false, nativeType: "button", label: "Authorize" },
    RejectButton: { isVisible: true, isDisabled: false, nativeType: "button", label: "Reject" },
    ExitButton: { isVisible: true, isDisabled: false, nativeType: "button", label: "Exit" },
    section1: { isVisible: true }
  }
};

const Template = (args) => ({
  components: { MegaSet1006 },
  setup() {
    return { args };
  },
  template: `<MegaSet1006 v-bind="args" 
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
