<template>
  <div class="app-shell">
    <section class="app-main">
      <main class="work-area">
  <Form as="el-form" @submit="onSubmit">
    <el-row>
      <el-col :lg="16" :md="16">
        <fieldset>
          <el-row>
            <el-col :lg="24" :md="24">
              <GenericDropDown
                name="BranchDropDown"
                ref="RefBranchDropDown"
                :values="configObject.BranchDropDown.BranchDropDownList"
                v-bind="{ ...BranchDropDown, ...configObject.BranchDropDown }"
                v-if="configObject.BranchDropDown != undefined ? configObject.BranchDropDown.isVisible : false"
                @GenericDropDown-onClick="
                  (val) => {
                    $emit('BranchDropDown-onClick', val);
                  }
                "
                @GenericDropDown-onChange="
                  (val) => {
                    $emit('BranchDropDown-onChange', val);
                  }
                "
                @GenericDropDown-onFocus="
                  (val) => {
                    $emit('BranchDropDown-onFocus', val);
                  }
                "
                @GenericDropDown-onBlur="
                  (val) => {
                    $emit('BranchDropDown-onBlur', val);
                  }
                "
              />

              <GenericDatePicker
            @GenericDatePicker-onBlur="
              (val) => {
                $emit('CurrentDatePicker-onBlur', val);
              }
            "
            name="CurrentDatePicker"
            ref="RefCurrentDatePicker"
            v-bind="{
              ...CurrentDatePicker,
              ...configObject.CurrentDatePicker
            }"
            :values="configObject.CurrentDatePicker.CurrentDatePickerValue"
            v-if="configObject.CurrentDatePicker != undefined ? configObject.CurrentDatePicker.isVisible : false"
          />

              <GenericDatePicker
            @GenericDatePicker-onBlur="
              (val) => {
                $emit('NextDatePicker-onBlur', val);
              }
            "
            name="NextDatePicker"
            ref="RefNextDatePicker"
            v-bind="{
              ...NextDatePicker,
              ...configObject.NextDatePicker
            }"
            :values="configObject.NextDatePicker.NextDatePickerValue"
            v-if="configObject.NextDatePicker != undefined ? configObject.NextDatePicker.isVisible : false"
          />

                <CustomerNumberNumeric6 @CustomerNumberNumeric6-onBlur="(val) => {
                  updateCustomerNumberEntered(val);
                  $emit('CustomerNoTextBox-onBlur', val);
                }
                  " @CustomerNumberNumeric6-onChange="(val) => {
                    updateCustomerNumberEntered(val);
                    $emit('CustomerNoTextBox-onChange', val);
                  }
                    " @CustomerNumberNumeric6-onKeyPress="(val) => {
                        $emit('CustomerNoTextBox-onKeyPress', val);
                      }
                        " @CustomerNumberNumeric6-onKeyUp="(val) => {
                          updateCustomerNumberEntered(val);
                          $emit('CustomerNoTextBox-onKeyUp', val);
                        }
                          " @CustomerNumberNumeric6-onFocus="(val) => {
                            $emit('CustomerNoTextBox-onFocus', val);
                          }
                            " name="CustomerNoTextBox" ref="RefCustomerNoTextBox"
                  v-if="configObject.CustomerNoTextBox != undefined ? configObject.CustomerNoTextBox.isVisible : false"
                  :values="configObject.CustomerNoTextBox.CustomerNoTextBoxValue" v-bind="{
                    ...CustomerNoTextBox,
                    ...configObject.CustomerNoTextBox,
                  }" />

              <AccountNumberWithoutBranchCodeNumericDashes16
                name="AccountNoTextBox"
                ref="RefAccountNoTextBox"
                :values="configObject.AccountNoTextBox.AccountNoTextBoxValue"
                v-bind="{ ...AccountNoTextBox, ...configObject.AccountNoTextBox }"
                v-if="configObject.AccountNoTextBox != undefined ? configObject.AccountNoTextBox.isVisible : false"
                @AccountNumberWithoutBranchCodeNumericDashes16-onChange="
                  (val) => {
                    onAccountNoChange(val);
                  }
                "
                @AccountNumberWithoutBranchCodeNumericDashes16-onBlur="
                  (val) => {
                    updateAccountNumberEntered(val);
                    $emit('AccountNoTextBox-onBlur', val);
                  }
                "
                @AccountNumberWithoutBranchCodeNumericDashes16-onKeyUp="
                  (val, event) => {
                    updateAccountNumberEntered(val);
                    $emit('AccountNoTextBox-onKeyUp', val, event);
                  }
                "
                @AccountNumberWithoutBranchCodeNumericDashes16-onKeyPress="
                  (val, event) => {
                    $emit('AccountNoTextBox-onKeyPress', val, event);
                  }
                "
              />

              <GenericTextBox
                name="LimitTextBox"
                ref="RefLimitTextBox"
                :values="configObject.LimitTextBox.LimitTextBoxValue"
                v-bind="{ ...LimitTextBox, ...configObject.LimitTextBox }"
                v-if="configObject.LimitTextBox != undefined ? configObject.LimitTextBox.isVisible && customerIdentifierEntered : false"
                @GenericTextBox-onChange="(val) => $emit('LimitTextBox-onChange', val)"
                @GenericTextBox-onBlur="(val) => $emit('LimitTextBox-onBlur', val)"
              />

              <AccountTitleString45
                    name="AcTitleTextBox"
                    ref="RefAcTitleTextBox"
                    :values="configObject.AcTitleTextBox.AcTitleTextBoxValue"
                    v-bind="{ ...AcTitleTextBox, ...configObject.AcTitleTextBox }"
                    v-if="configObject.AcTitleTextBox != undefined ? configObject.AcTitleTextBox.isVisible : false"
                    @AccountTitleString45-onChange="
                      (val) => {
                        $emit('AcTitleTextBox-onChange', val);
                      }
                    "
                    @AccountTitleString45-onBlur="
                      (val) => {
                        $emit('AcTitleTextBox-onBlur', val);
                      }
                    "
                    @AccountTitleString45-onKeyUp="
                      (val, event) => {
                        $emit('AcTitleTextBox-onKeyUp', val, event);
                      }
                    "
                    @AccountTitleString45-onKeyPress="
                      (val, event) => {
                        $emit('AcTitleTextBox-onKeyPress', val, event);
                      }
                    "
                  />

            </el-col>
          </el-row>
          <el-row :gutter="5" align="middle">
          <el-col :span="10">
          <GenericTextBox
                @GenericTextBox-onBlur="
                  (val) => {
                    $emit('LoanNumberTextBox-onBlur', val);
                  }
                "
                @GenericTextBox-onChange="
                  (val) => {
                    $emit('LoanNumberTextBox-onChange', val);
                  }
                "
                @GenericTextBox-onKeyUp="
                  (val) => {
                    $emit('LoanNumberTextBox-onKeyUp', val);
                  }
                "
                @GenericTextBox-onKeyPress="
                  (val,event) => {
                    $emit('LoanNumberTextBox-onKeyPress', val,event);
                  }
                "
                @GenericTextBox-onFocus="
                  (val) => {
                    $emit('LoanNumberTextBox-onFocus', val);
                  }
                "
                name="LoanNumberTextBox"
                ref="RefLoanNumberTextBox"
                v-if="configObject.LoanNumberTextBox != undefined ? configObject.LoanNumberTextBox.isVisible : false"
                :values="configObject.LoanNumberTextBox.LoanNumberTextBoxValue"
                v-bind="{ ...LoanNumberTextBox, ...configObject.LoanNumberTextBox }"
              />


              </el-col>
              <el-col :span="10">
                <YearNumeric4
                @YearNumeric4-onChange="
                  (val) => {
                    $emit('LoanYearTextBox-onChange', val);
                  }
                "
                @YearNumeric4-onBlur="
                  (val) => {
                    $emit('LoanYearTextBox-onBlur', val);
                  }
                "
                @YearNumeric4-onKeyPress="
                  (val, event) => {
                    $emit('LoanYearTextBox-onKeyPress', val);
                  }
                "
                @YearNumeric4-onKeyUp="
                  (val, event) => {
                    $emit('LoanYearTextBox-onKeyUp', val);
                  }
                "
                @YearNumeric4-onFocus="
                  (val) => {
                    $emit('LoanYearTextBox-onFocus', val);
                  }
                "
                name="LoanYearTextBox"
                ref="RefLoanYearTextBox"
                :values="configObject.LoanYearTextBox.LoanYearTextBoxValue"
                v-bind="{ ...LoanYearTextBox, ...configObject.LoanYearTextBox }"
                v-if="configObject.LoanYearTextBox != undefined ? configObject.LoanYearTextBox.isVisible : false"
              />
              </el-col>
            </el-row>
        </fieldset>

        <!-- Ok and Exit button -->
        <!--SPACER COLUMN To center the screen-->

        <fieldset>
          <el-row>
            <el-col :lg="24" :md="24">
              <el-row>
                <!-- <el-col :lg="1" :md="1"> </el-col> -->
                <el-col :lg="4" :md="4">
                  <GenericButton
                    name="OkButton"
                    ref="RefOkButton"
                    v-bind="{ ...OkButton, ...configObject.OkButton }"
                    v-if="configObject.OkButton != undefined ? configObject.OkButton.isVisible : false"
                    @GenericButton-onClick="$emit('OkButton-onClick')"
                  />
                </el-col>
                <el-col :lg="16" :md="16"> </el-col>
                <el-col :lg="4" :md="4">
                  <GenericButton
                    name="ExitButton"
                    ref="RefExitButton"
                    v-bind="{ ...ExitButton, ...configObject.ExitButton }"
                    v-if="configObject.ExitButton != undefined ? configObject.ExitButton.isVisible : false"
                    @GenericButton-onClick="$emit('ExitButton-onClick')"
                  />
                </el-col>
              </el-row>
            </el-col>
          </el-row>
        </fieldset>
      </el-col>
    </el-row>
  </Form>
      </main>
    </section>
  </div>
</template>
<script>
import { Form, useForm } from 'vee-validate';
import { reactive, ref } from 'vue';
import {
  GenericDropDown,
  GenericButton,
  AccountNumberWithoutBranchCodeNumericDashes16,
  AccountTitleString45,
  GenericTextBox,
  GenericDatePicker,
  YearNumeric4,
  CustomerNumberNumeric6
} from '@teresol-v2/ui-components';
export default {
  name: 'MegaSet1000',

  components: {
    Form,
    GenericDropDown,
    GenericButton,
    AccountNumberWithoutBranchCodeNumericDashes16,
    AccountTitleString45,
    GenericTextBox,
    GenericDatePicker,
    YearNumeric4,
    CustomerNumberNumeric6
  },
  props: {
    configObj: {}
  },
  setup(props, { emit }) {
    useForm();
    function onSubmit(values) {
      emit('onSubmit', values);
    }
    const configObject = reactive(props.configObj.componentProps);
    const initialAccountNumber = configObject.AccountNoTextBox?.AccountNoTextBoxValue;
    const initialCustomerNumber = configObject.CustomerNoTextBox?.CustomerNoTextBoxValue;
    const customerIdentifierEntered = ref(Boolean(
      String(initialAccountNumber ?? '').trim() ||
      String(initialCustomerNumber ?? '').trim()
    ));

    function updateAccountNumberEntered(value) {
      customerIdentifierEntered.value = Boolean(String(value ?? '').trim());
    }

    function updateCustomerNumberEntered(value) {
      customerIdentifierEntered.value = Boolean(String(value ?? '').trim());
    }

    function onAccountNoChange(value) {
      updateAccountNumberEntered(value);
      emit('AccountNoTextBox-onChange', value);
    }

    return {
      onSubmit,
      configObject,
      customerIdentifierEntered,
      onAccountNoChange,
      updateAccountNumberEntered,
      updateCustomerNumberEntered,
      BranchDropDown: {
        spanInputs: 18,
        spanLabels: 6
      },
      CurrentDatePicker: {
        spanInputs: 18,
        spanLabels: 6
      },
      NextDatePicker: {
        spanInputs: 18,
        spanLabels: 6
      },
      OkButton: {
        spanInputs: 24
      },
      ExitButton: {
        spanInputs: 24
      },
      CustomerNoTextBox: {
        spanInputs: 18,
        spanLabels: 6,
      },
      AccountNoTextBox: {
        spanInputs: 18,
        spanLabels: 6
      },

      LimitTextBox: {
        spanInputs: 18,
        spanLabels: 6
      },

      AcTitleTextBox: {
        spanInputs: 18,
        spanLabels: 6
      },
      LoanNumberTextBox: {
        spanInputs:6,
        spanLabels: 4
      },
      LoanYearTextBox: {
        spanInputs: 6,
        spanLabels: 4
      }
    };
  }
};
</script>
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
