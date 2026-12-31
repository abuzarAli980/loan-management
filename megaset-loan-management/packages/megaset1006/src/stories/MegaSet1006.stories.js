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
  screenTitle: "Pending Loan List",
  statusDate: "Sat - 05/11/2022",
  statusUser: "1023 - TESTING",
  componentProps: {
    TransactionTableView: {
      tableWidth: 100,
      tableHeight: "220px",
      tableData: [
        {
          id: 1,
          loanNoYear: "0004 / 2026",
          ac_title: "ABC Company",
          ac_no: "10010081123456011",
          currency: "PKR",
          status: "Pending Book",
          amount: "100,000.00"
        },
        {
          id: 2,
          loanNoYear: "0007 / 2026",
          ac_title: "XYZ Traders",
          ac_no: "10010081123456012",
          currency: "PKR",
          status: "Pending Modify",
          amount: "50,000.00"
        }
      ],
      tableColumns: [
        { prop: "loanNoYear", label: "Loan No./Loan Year", align: "center", columnsWidth: "15" },
        { prop: "ac_title", label: "A/C Title", align: "center", columnsWidth: "25" },
        { prop: "ac_no", label: "A/C No.", align: "center", columnsWidth: "20" },
        { prop: "currency", label: "Currency", align: "center", columnsWidth: "10" },
        { prop: "amount", label: "Amount", align: "center", columnsWidth: "15" },
        { prop: "status", label: "Status", align: "center", columnsWidth: "15" }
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
