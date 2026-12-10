---
to: packages/megaset<%= number %>/src/MegaSet/MegaSet<%= number %>.vue
---

<template>
<Form as="el-form" @submit="onSubmit">
Megaset<%= number %>
</Form>
</template>
<script>
import { Form, useForm } from 'vee-validate';
import { reactive } from 'vue';
export default {
  name: 'MegaSet<%= number %>',

  components: {
    Form,
  },
  props: {
    configObj: {}
  },
  setup(props, { emit }) {
    useForm();
    function onSubmit(values) {
      emit('onSubmit', values);
    }
    const configObject = reactive({
      ...props.configObj.componentProps
    });

    return {
      onSubmit,
      configObject
    };
  }
};
</script>
