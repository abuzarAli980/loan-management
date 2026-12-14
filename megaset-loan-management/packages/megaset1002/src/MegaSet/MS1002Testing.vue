<template>
  <MegaSet1002
    :configObj="configurationObject"
    @SetDateButton-onClick="onEvent('SetDateButton-onClick')"
    @CreditManagementButton-onClick="onEvent('CreditManagementButton-onClick')"
    @ReportsButton-onClick="onEvent('ReportsButton-onClick')"
    @SignoffButton-onClick="onEvent('SignoffButton-onClick')" 
  />
</template>

<script>
import { reactive } from 'vue';
import MegaSet1002 from './MegaSet1002.vue';

export default {
  name: 'MS1002Testing',
  components: { MegaSet1002 },
  setup() {
    const configurationObject = reactive({
      screenTitle: 'Main Menu',
      systemTitle: 'BANKING SYSTEM',
      versionText: '',
      statusDate: 'Sat - 05/11/2022',
      statusUser: '1023 - TSTING',
      statusHint: 'Press SPACE BAR to proceed ...',
      componentProps: {
        SetDateButton: { isVisible: true, isDisabled: false, label: 'Set Date' },
        CreditManagementButton: { isVisible: true, isDisabled: false, label: 'Credit Management' },
        ReportsButton: { isVisible: true, isDisabled: false, label: 'Reports' },
        SignoffButton: { isVisible: true, isDisabled: false, label: 'Signoff' }
      }
    });

    // Placeholder until FE / FSM is connected
    const onEvent = (name) => console.log('[MS1002Testing]', name);

    return { configurationObject, onEvent };
  }
};
</script>