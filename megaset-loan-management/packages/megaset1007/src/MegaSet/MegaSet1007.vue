<template>
  <Form as="el-form" @submit="onSubmit">
    <el-row>
      <h2>Voucher</h2>
      </el-row>
    <el-row>
      <el-col :md="24" :lg="24" class="transaction-list-table">
        <GenericSortableTableView
          @GenericSortableTableView-onCurrentRow="
            (val) => {
              $emit('ExportVoucherTableView-onCurrentRow', val);
            }
          "
          @GenericSortableTableView-onDoubleClickRow="
            (val) => {
              $emit('ExportVoucherTableView-onDoubleClickRow', val);
            }
          "
          @GenericSortableTableView-onClickRow="
            (val) => {
              $emit('ExportVoucherTableView-onClickRow', val);
            }
          "
          name="ExportVoucherTableView"
          ref="RefExportVoucherTableView"
          v-if="configObject.ExportVoucherTableView != undefined ? configObject.ExportVoucherTableView.isVisible : false"
          v-bind="{ ...ExportVoucherTableView, ...configObject.ExportVoucherTableView }"
        />
      </el-col>
    </el-row>
    <el-row>
      <el-col :sm="20" :md="20" :lg="20">
        <fieldset v-if="configObject.section1 != undefined ? configObject.section1.isVisible : false">
          <el-row>
            <el-col :sm="4" :md="4" :lg="4">
              <GenericButton
                @GenericButton-onClick="$emit('OkButton-onClick')"
                @GenericButton-onFocus="$emit('OkButton-onFocus')"
                name="OkButton"
                ref="RefOkButton"
                v-if="configObject.OkButton != undefined ? configObject.OkButton.isVisible : false"
                v-bind="{
                  ...OkButton,
                  ...configObject.OkButton
                }"
              />
            </el-col>
            <el-col :sm="16" :md="16" :lg="16"></el-col>
            <el-col  :sm="4" :md="4" :lg="4">
              <GenericButton
                @GenericButton-onClick="$emit('PrintButton-onClick')"
                @GenericButton-onFocus="$emit('PrintButton-onFocus')"
                name="PrintButton"
                ref="RefPrintButton"
                v-if="configObject.PrintButton != undefined ? configObject.PrintButton.isVisible : false"
                v-bind="{
                  ...PrintButton,
                  ...configObject.PrintButton
                }"
              />
            </el-col>
          </el-row>
        </fieldset>
      </el-col>
    </el-row>
  </Form>
</template>
<script>
import { Form, useForm } from 'vee-validate';
import { reactive } from 'vue';

import { GenericSortableTableView, GenericButton } from '@teresol-v2/ui-components';
export default {
  name: 'MegaSet1007',

  components: {
    Form,
    GenericSortableTableView,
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
      ExportVoucherTableView: {
        spanLabels: 0,
        spanInputs: 20
      },
      PrintButton: {
        spanInputs: 20
      },
      OkButton: {
        spanInputs: 20
      }
    };
  }
};
</script>
<style>
.transaction-list-table .p-datatable-thead > tr > th,
.transaction-list-table .p-datatable-tbody > tr > td {
  border-right: 1px solid #999 !important;
}
</style>
