<template>
  <MegaSet1007
    :configObj="configurationObject"
    @onSubmit="onSubmit"
    @ExportVoucherTableView-onCurrentRow="ExportVoucherTableViewOnCurrentRow"
    @PrintButton-onClick="PrintButtonOnClick"
    @OkButton-onClick="OkButtonOnClick"
  />
</template>
<script>
import MegaSet1007 from '../MegaSet/MegaSet1007.vue';
import { reactive } from 'vue';
export default {
  components: {
    MegaSet1007
  },
  methods: {
    onSubmit(val) {
      console.log(val);
    },
    ExportVoucherTableViewOnCurrentRow(val) {
      console.log('ExportVoucherTableViewOnCurrentRow', val);
    },
    PrintButtonOnClick() {
      console.log('PrintButtonOnClick');
    },
    OkButtonOnClick() {
      console.log('OkButtonOnClick');
    }
  },
  setup() {
    return reactive({
      configurationObject: {
        screenTitle: 'Voucher',
        statusDate: 'Sat - 05/11/2022',
        statusUser: '1023 - TESTING',
        componentProps: {
          ExportVoucherTableView: {
            tableWidth: 250,
            tableHeight: '350px',
            tableData: [
              {
                id: 1,
                transaction_code: '36036',
                voucher_no: '1234 / 2022',
                transaction_no: '1',
                account_no: '10010081123456011',
                account_title: 'ABC Company',
                currency: 'PKR',
                debit_amount: '100000.00',
                credit_amount: '100000.00'
              },
              {
                id: 2,
                transaction_code: '36037',
                voucher_no: '1235 / 2022',
                transaction_no: '2',
                account_no: '10010081123456012',
                account_title: 'XYZ Traders',
                currency: 'PKR',
                debit_amount: '25000.00',
                credit_amount: '0.00'
              },
              {
                id: 3,
                transaction_code: '36038',
                voucher_no: '1236 / 2022',
                transaction_no: '3',
                account_no: '10010081123456013',
                account_title: 'Sample Services',
                currency: 'PKR',
                debit_amount: '0.00',
                credit_amount: '25000.00'
              }
            ],
            tableColumns: [
              {
                prop: 'transaction_code',
                label: 'Transaction Code',
                align: 'center',
                columnsWidth: '10'
              },
              {
                prop: 'voucher_no',
                label: 'Voucher No.',
                align: 'center',
                columnsWidth: '10'
              },
              {
                prop: 'transaction_no',
                label: 'Transaction No.',
                align: 'center',
                columnsWidth: '10'
              },
              {
                prop: 'account_no',
                label: 'Account No.',
                align: 'center',
                columnsWidth: '10'
              },
              {
                prop: 'account_title',
                label: 'Account Title',
                align: 'center',
                columnsWidth: '10'
              },
              {
                prop: 'currency',
                label: 'Currency',
                align: 'center',
                columnsWidth: '10'
              },
              {
                prop: 'debit_amount',
                label: 'Debit Amount',
                align: 'center',
                columnsWidth: '10'
              },
              {
                prop: 'credit_amount',
                label: 'Credit Amount',
                align: 'center',
                columnsWidth: '10'
              },
            ],
            isDisabled: false,
            isVisible: true
          },
          PrintButton: {
            isDisabled: false,
            isVisible: true,
            nativeType: 'Button',
            label: 'Print'
          },

          OkButton: {
            isDisabled: false,
            isVisible: true,
            nativeType: 'Button',
            label: 'Ok'
          },
          section1: {
            isVisible: true
          }
        }
      }
    });
  }
};
</script>
