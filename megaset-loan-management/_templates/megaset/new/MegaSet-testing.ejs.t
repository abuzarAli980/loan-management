---
to: packages/megaset<%= number %>/src/MegaSet/MS<%= number %>Testing.vue
---

<template>
<MegaSet<%= number %> :configObj="configurationObject"
  @onSubmit="onSubmit" />
</template>
<script>
import MegaSet<%= number %> from '../MegaSet/MegaSet<%= number %>.vue';
import { reactive } from 'vue';
export default {
  components: {
    MegaSet<%= number %>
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