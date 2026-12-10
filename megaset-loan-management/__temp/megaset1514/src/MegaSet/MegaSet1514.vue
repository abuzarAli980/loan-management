<template>
  <Form as="el-form" @submit="onSubmit">
    <fieldset>
      <el-row>
        <el-col :lg="12" :md="12">
          <GenericDatePicker
            @GenericDatePicker-onBlur="
              (val) => {
                $emit('BalancePoolDatePicker-onBlur', val);
              }
            "
            name="BalancePoolDatePicker"
            ref="RefBalancePoolDatePicker"
            v-bind="{
              ...BalancePoolDatePicker,
              ...configObject.BalancePoolDatePicker
            }"
            :values="configObject.BalancePoolDatePicker.BalancePoolDatePickerValue"
            v-if="configObject.BalancePoolDatePicker != undefined ? configObject.BalancePoolDatePicker.isVisible : false"
          />
        </el-col>
      </el-row>
      <el-row>
        <el-col :lg="3" :md="3"></el-col>
        <el-form-item
          >Data Imported Till :
          <legend>{{ configObject.ImportedTill.value }}</legend></el-form-item
        >
      </el-row>
      <el-row>
        <el-col :lg="3" :md="3"></el-col>
        <el-form-item
          >Last Pool Balancing Done Till :
          <legend>{{ configObject.ImportedTill.value }}</legend></el-form-item
        >
      </el-row>
      <el-row>
        <el-col :lg="3" :md="3"></el-col>
        <el-col :lg="4" :md="4">
          <GenericButton
            @GenericButton-onClick="$emit('ExecPoolBalanceButton-onClick')"
            v-if="configObject.ExecPoolBalanceButton != undefined ? configObject.ExecPoolBalanceButton.isVisible : false"
            v-bind="{
              ...ExecPoolBalanceButton,
              ...configObject.ExecPoolBalanceButton
            }"
            name="ExecPoolBalanceButton"
            ref="RefExecPoolBalanceButton"
          /> </el-col
      ></el-row>
    </fieldset>
  </Form>
</template>
<script>
import { Form, useForm } from 'vee-validate';
import { GenericButton, GenericDatePicker } from '@teresol-v2/ui-components';
import { reactive } from 'vue';
export default {
  name: 'MegaSet1514',

  components: {
    Form,
    GenericDatePicker,
    GenericButton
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
      configObject,
      BalancePoolDatePicker: { spanLabels: 6, spanInputs: 15 },
      ExecPoolBalanceButton: { spanInputs: 20 },
    };
  }
};
</script>
