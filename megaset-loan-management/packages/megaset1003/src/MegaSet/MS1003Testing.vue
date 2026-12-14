<template>
  <MegaSet1003 :configObj="configurationObject"
    @onSubmit="onSubmit" />
  </template>

<script>
import { reactive } from 'vue';
import MegaSet1003 from './MegaSet1003.vue';

export default {
  name: 'MS1003Testing',
  components: { MegaSet1003 },

  setup() {
    const configurationObject = reactive({
      screenTitle: 'Credit Management',
      systemTitle: 'BANKING SYSTEM',
      screenHeading: 'CREDIT MANAGEMENT',
      versionText: '',
      statusDate: 'Thu - 17/09/2020',
      statusUser: '5016 - TESTING',
      statusHint: 'Press SPACE BAR to proceed ...',
      menuOptions: ['Book', 'Modify', 'Cancel', 'Inquiry', 'Recovery'],
      componentProps: {
        LimitsButton: { isVisible: true, isDisabled: false, label: 'Limits' },
        LoansButton: { isVisible: true, isDisabled: false, label: 'Loans' },
        AuthorizationButton: { isVisible: true, isDisabled: false, label: 'Authorization' },
        BackButton: { isVisible: true, isDisabled: false, label: 'Back' }
      }
    });

    return { configurationObject };
  }
};
</script>


