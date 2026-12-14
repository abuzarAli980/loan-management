<template>
  <Form as="el-form" @submit="onSubmit">
    <el-row>
      <h2>Transaction List</h2>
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
                @GenericButton-onClick="$emit('NextButton-onClick')"
                @GenericButton-onFocus="$emit('NextButton-onFocus')"
                name="NextButton"
                ref="RefNextButton"
                v-if="configObject.NextButton != undefined ? configObject.NextButton.isVisible : false"
                v-bind="{
                  ...NextButton,
                  ...configObject.NextButton
                }"
              />
            </el-col>
            <el-col :sm="4" :md="4" :lg="4">
              <GenericButton
                @GenericButton-onClick="$emit('ViewButton-onClick')"
                @GenericButton-onFocus="$emit('ViewButton-onFocus')"
                name="ViewButton"
                ref="RefViewButton"
                v-if="configObject.ViewButton != undefined ? configObject.ViewButton.isVisible : false"
                v-bind="{
                  ...ViewButton,
                  ...configObject.ViewButton
                }"
              />
            </el-col>
            <el-col :sm="4" :md="4" :lg="4">
              <GenericButton
                @GenericButton-onClick="$emit('AuthorizeButton-onClick')"
                @GenericButton-onFocus="$emit('AuthorizeButton-onFocus')"
                name="AuthorizeButton"
                ref="RefAuthorizeButton"
                v-if="configObject.AuthorizeButton != undefined ? configObject.AuthorizeButton.isVisible : false"
                v-bind="{
                  ...AuthorizeButton,
                  ...configObject.AuthorizeButton
                }"
              />
            </el-col>
            <el-col :sm="4" :md="4" :lg="4">
              <GenericButton
                @GenericButton-onClick="$emit('RejectButton-onClick')"
                @GenericButton-onFocus="$emit('RejectButton-onFocus')"
                name="RejectButton"
                ref="RefRejectButton"
                v-if="configObject.RejectButton != undefined ? configObject.RejectButton.isVisible : false"
                v-bind="{
                  ...RejectButton,
                  ...configObject.RejectButton,
                  labelFontWeight: '900'
                }"
              />
            </el-col>
            <el-col :sm="4" :md="4" :lg="4"></el-col>
            <el-col  :sm="4" :md="4" :lg="4">
              <GenericButton
                @GenericButton-onClick="$emit('ExitButton-onClick')"
                @GenericButton-onFocus="$emit('ExitButton-onFocus')"
                name="ExitButton"
                ref="RefExitButton"
                v-if="configObject.ExitButton != undefined ? configObject.ExitButton.isVisible : false"
                v-bind="{
                  ...ExitButton,
                  ...configObject.ExitButton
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
  name: 'MegaSet1006',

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
      ExitButton: {
        spanInputs: 20
      },
      NextButton: {
        spanInputs: 20
      },
      ViewButton: {
        spanInputs: 20
      },
      AuthorizeButton: {
        spanInputs: 20
      },
      RejectButton: {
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
