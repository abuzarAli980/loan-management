<template>
  <MegaSet1508 
    :configObj="configurationObject"
    @onSubmit="onSubmit" 
  />
</template>

<script>
  import MegaSet1508 from '../MegaSet/MegaSet1508.vue';
  import { reactive, ref } from 'vue';
  export default {
    components: {
      MegaSet1508
    },
    methods: {
      onSubmit(val) {
        console.log(val);
      },
    },
    setup() {
      return reactive({
          configurationObject:{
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
              ExitButton: {
                nativeType: 'button',
                label: 'Exit',
                isVisible: ref(true)
              }
            }
          }
      });
    }
  };
</script>