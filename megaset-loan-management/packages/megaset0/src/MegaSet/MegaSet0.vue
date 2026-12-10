<template>
<Form as="el-form" @submit="onSubmit">
Megaset0
</Form>
</template>
<script>
import { Form, useForm } from 'vee-validate';
import { reactive } from 'vue';
export default {
  name: 'MegaSet0',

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
