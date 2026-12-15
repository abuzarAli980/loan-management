<template>
  <div class="app-shell">
    <section class="app-main">
      <header class="title-bar">
        <span>{{ configObj.screenTitle || 'Transaction List' }}</span>
        <span>{{ configObj.versionText || '' }}</span>
      </header>
      <main class="work-area">
  <Form as="el-form" @submit="onSubmit">
    <el-row>
      <h2>Transaction List</h2>
      </el-row>
    <el-row>
      <el-col :md="24" :lg="24" class="transaction-list-table">
        <GenericSortableTableView
          @GenericSortableTableView-onCurrentRow="
            (val) => {
              $emit('TransactionTableView-onCurrentRow', val);
            }
          "
          @GenericSortableTableView-onDoubleClickRow="
            (val) => {
              $emit('TransactionTableView-onDoubleClickRow', val);
            }
          "
          @GenericSortableTableView-onClickRow="
            (val) => {
              $emit('TransactionTableView-onClickRow', val);
            }
          "
          name="TransactionTableView"
          ref="RefTransactionTableView"
          v-if="configObject.TransactionTableView != undefined ? configObject.TransactionTableView.isVisible : false"
          v-bind="{ ...TransactionTableView, ...configObject.TransactionTableView }"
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
      TransactionTableView: {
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
