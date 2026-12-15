// MegaSet1007.stories.js

import MegaSet1007 from "../MegaSet/MegaSet1007.vue";
import { ref } from "vue";
import { action } from "@storybook/addon-actions";

export default {
  /* 👇 The title prop is optional.
   * See https://storybook.js.org/docs/vue/configure/overview#configure-story-loading
   * to learn how to generate automatic titles
   */
  title: "MegaSet1007",
  component: MegaSet1007,
};

const configurationObject = {
  screenTitle: "Voucher",
  statusDate: "Sat - 05/11/2022",
  statusUser: "1023 - TESTING",
  componentProps: {
    ExportVoucherTableView: {
      tableWidth: 100,
      tableHeight: "220px",
      tableData: [
        {
          id: 1,
          transaction_code: "36036",
          voucher_no: "1234 / 2022",
          transaction_no: "1",
          account_no: "10010081123456011",
          account_title: "ABC Company",
          currency: "PKR",
          debit_amount: "100000.00",
          credit_amount: "100000.00"
        },
        {
          id: 2,
          transaction_code: "36037",
          voucher_no: "1235 / 2022",
          transaction_no: "2",
          account_no: "10010081123456012",
          account_title: "XYZ Traders",
          currency: "PKR",
          debit_amount: "25000.00",
          credit_amount: "0.00"
        }
      ],
      tableColumns: [
        { prop: "transaction_code", label: "Transaction Code", align: "center", columnsWidth: "10" },
        { prop: "voucher_no", label: "Voucher No.", align: "center", columnsWidth: "10" },
        { prop: "transaction_no", label: "Transaction No.", align: "center", columnsWidth: "10" },
        { prop: "account_no", label: "Account No.", align: "center", columnsWidth: "10" },
        { prop: "account_title", label: "Account Title", align: "center", columnsWidth: "10" },
        { prop: "currency", label: "Currency", align: "center", columnsWidth: "10" },
        { prop: "debit_amount", label: "Debit Amount", align: "center", columnsWidth: "10" },
        { prop: "credit_amount", label: "Credit Amount", align: "center", columnsWidth: "10" }
      ],
      isVisible: true
    },
    OkButton: { isVisible: true, isDisabled: false, nativeType: "button", label: "Ok" },
    PrintButton: { isVisible: true, isDisabled: false, nativeType: "button", label: "Print" },
    section1: { isVisible: true }
  }
};

const Template = (args) => ({
  components: { MegaSet1007 },
  setup() {
    return { args };
  },
  template: `<MegaSet1007 v-bind="args" 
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
