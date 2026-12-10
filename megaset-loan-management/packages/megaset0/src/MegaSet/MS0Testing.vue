<template>
<MegaSet0 :configObj="configurationObject"
  @onSubmit="onSubmit" />
</template>
<script>
import MegaSet0 from '../MegaSet/MegaSet0.vue';
import { reactive } from 'vue';
export default {
  components: {
    MegaSet0
  },
  methods: {
    onSubmit(val) {
      console.log(val);
    },
  },
  setup() {
    return reactive({
        configurationObject:{}
    });
  }
};
</script>