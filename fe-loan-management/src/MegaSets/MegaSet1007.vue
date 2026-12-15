<template>
  <div class="app-shell">
    <section class="app-main">
      <header class="title-bar">
        <span>{{ configObj.screenTitle || 'Voucher' }}</span>
        <span>{{ configObj.versionText || '' }}</span>
      </header>
      <main class="work-area">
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
      </main>
      <footer class="status-bar">
        <span class="status-date">{{ configObj.statusDate || '' }}</span>
        <span class="status-user">{{ configObj.statusUser || '' }}</span>
        <span class="status-hint">{{ configObj.statusHint || 'Press SPACE BAR to proceed ...' }}</span>
      </footer>
    </section>
  </div>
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
<style scoped>
.app-shell {
  display: grid;
  min-height: 100vh;
  background: #a0c8a8;
  color: black;
  font-family: Arial, Helvetica, sans-serif;
}

.app-main {
  display: grid;
  grid-template-rows: auto 1fr auto;
}

.title-bar,
.status-bar {
  display: flex;
  gap: 24px;
  padding: 3px 10px;
  background: #009b83;
  font-size: 0.75rem;
  font-weight: 700;
}

.title-bar {
  justify-content: space-between;
}

.status-date,
.status-user {
  min-width: 30%;
}

.status-hint {
  margin-inline-start: auto;
}

.work-area {
  box-sizing: border-box;
  width: min(100%, 90rem);
  margin-inline: auto;
  padding: 12px clamp(16px, 2vw, 28px) 24px;
}
</style>
