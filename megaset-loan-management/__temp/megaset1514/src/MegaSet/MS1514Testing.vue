<template>
  <MegaSet1514 :configObj="configurationObject" @onSubmit="onSubmit" />
</template>
<script>
import MegaSet1514 from '../MegaSet/MegaSet1514.vue';
import { reactive } from 'vue';
export default {
  components: {
    MegaSet1514
  },
  methods: {
    onSubmit(val) {
      console.log(val);
    }
  },
  setup() {
    return reactive({
      configurationObject: {
        screenTitle: 'Daily Pool Balancing',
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
      }
    });
  }
};
</script>
