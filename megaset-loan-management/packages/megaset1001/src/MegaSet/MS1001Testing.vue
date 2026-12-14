<template>
  <MegaSet1001 :config-obj="configurationObject" />
</template>

<script>
import MegaSet1001 from './MegaSet1001.vue';
import logoSrc from '../assets/bahl-logo.png';

export default {
  name: 'MS1001Testing',
  components: { MegaSet1001 },
  setup() {
    return { configurationObject: { logoSrc } };
  },
};
</script>
