<template>
  <MegaSet1006
    :configObj="configurationObject"
    @onSubmit="onSubmit"
    @TransactionTableView-onCurrentRow="TransactionTableViewOnCurrentRow"
    @ExitButton-onClick="ExitButtonOnClick"
    @NextButton-onClick="NextButtonOnClick"
    @ViewButton-onClick="ViewButtonOnClick"
    @AuthorizeButton-onClick="AuthorizeButtonOnClick"
    @RejectButton-onClick="RejectButtonOnClick"
  />
</template>
<script>
import MegaSet1006 from '../MegaSet/MegaSet1006.vue';
import { reactive } from 'vue';
export default {
  components: {
    MegaSet1006
  },
  methods: {
    onSubmit(val) {
      console.log(val);
    },
    TransactionTableViewOnCurrentRow(val) {
      console.log('TransactionTableViewOnCurrentRow', val);
    },
    ExitButtonOnClick() {
      console.log('ExitButtonOnClick');
    },
    NextButtonOnClick() {
      console.log('NextButtonOnClick');
    },
    ViewButtonOnClick() {
      console.log('ViewButtonOnClick');
    },
    AuthorizeButtonOnClick() {
      console.log('AuthorizeButtonOnClick');
    },
    RejectButtonOnClick() {
      console.log('RejectButtonOnClick');
    }
  },
  setup() {
    return reactive({
      configurationObject: {
        screenTitle: 'Pending Loan List',
        statusDate: 'Sat - 05/11/2022',
        statusUser: '1023 - TESTING',
        componentProps: {
          TransactionTableView: {
            tableWidth: 250,
            tableHeight: '350px',
            tableData: [
              {
              loanNoYear: '0004 / 2026',
                ac_title: 'ABC Company',
                ac_no: '10010081123456011',
              currency: 'PKR',
              status: 'Pending Book',
              amount: '100,000.00',
              }
            ],
            tableColumns: [
              {
              prop: 'loanNoYear',
              label: 'Loan No./Loan Year',
                align: 'center',
              columnsWidth: '15'
              },
              {
                prop: 'ac_title',
                label: 'A/C Title',
                align: 'center',
              columnsWidth: '25'
              },
              {
                prop: 'ac_no',
                label: 'A/C No.',
                align: 'center',
              columnsWidth: '20'
              },
              {
                prop: 'currency',
                label: 'Currency',
                align: 'center',
                columnsWidth: '10'
            },
            {
              prop: 'amount',
              label: 'Amount',
              align: 'center',
              columnsWidth: '15'
            },
            {
              prop: 'status',
              label: 'Status',
              align: 'center',
              columnsWidth: '15'
              }
            ],
            isDisabled: false,
            isVisible: true
          },
          ExitButton: {
            isDisabled: false,
            isVisible: true,
            nativeType: 'Button',
            label: 'Exit'
          },

          NextButton: {
            isDisabled: false,
            isVisible: true,
            nativeType: 'Button',
            label: 'Next'
          },
          ViewButton: {
            isDisabled: false,
            isVisible: true,
            nativeType: 'Button',
            label: 'View'
          },
          AuthorizeButton: {
            isDisabled: false,
            isVisible: true,
            nativeType: 'Button',
            label: 'Authorize'
          },
          RejectButton: {
            isDisabled: false,
            isVisible: true,
            nativeType: 'Button',
            label: 'Reject'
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
