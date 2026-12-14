<template>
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

              <DateDdMmYyyy
                name="CurrentDateBox"
                ref="RefCurrentDateBox"
                :values="configObject.CurrentDateBox.CurrentDateBoxValue"
                v-bind="{ ...CurrentDateBox, ...configObject.CurrentDateBox }"
                v-if="configObject.CurrentDateBox != undefined ? configObject.CurrentDateBox.isVisible : false"
                @DateDdMmYyyy-onChange="
                  (val) => {
                    $emit('CurrentDateBox-onChange', val);
                  }
                "
                @DateDdMmYyyy-onBlur="
                  (val) => {
                    $emit('CurrentDateBox-onBlur', val);
                  }
                "
              />

              <DateDdMmYyyy
                name="NextDateBox"
                ref="RefNextDateBox"
                :values="configObject.NextDateBox.NextDateBoxValue"
                v-bind="{ ...NextDateBox, ...configObject.NextDateBox }"
                v-if="configObject.NextDateBox != undefined ? configObject.NextDateBox.isVisible : false"
                @DateDdMmYyyy-onChange="
                  (val) => {
                    $emit('NextDateBox-onChange', val);
                  }
                "
                @DateDdMmYyyy-onBlur="
                  (val) => {
                    $emit('NextDateBox-onBlur', val);
                  }
                "
              />

              <AccountNumberWithoutBranchCodeNumericDashes16
                name="AccountNoTextBox"
                ref="RefAccountNoTextBox"
                :values="configObject.AccountNoTextBox.AccountNoTextBoxValue"
                v-bind="{ ...AccountNoTextBox, ...configObject.AccountNoTextBox }"
                v-if="configObject.AccountNoTextBox != undefined ? configObject.AccountNoTextBox.isVisible : false"
                @AccountNumberWithoutBranchCodeNumericDashes16-onChange="
                  (val) => {
                    $emit('AccountNoTextBox-onChange', val);
                  }
                "
                @AccountNumberWithoutBranchCodeNumericDashes16-onBlur="
                  (val) => {
                    $emit('AccountNoTextBox-onBlur', val);
                  }
                "
                @AccountNumberWithoutBranchCodeNumericDashes16-onKeyUp="
                  (val, event) => {
                    $emit('AccountNoTextBox-onKeyUp', val, event);
                  }
                "
                @AccountNumberWithoutBranchCodeNumericDashes16-onKeyPress="
                  (val, event) => {
                    $emit('AccountNoTextBox-onKeyPress', val, event);
                  }
                "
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
</template>
<script>
import { Form, useForm } from 'vee-validate';
import { reactive } from 'vue';
import {
  GenericDropDown,
  DateDdMmYyyy,
  GenericButton,
  AccountNumberWithoutBranchCodeNumericDashes16,
  AccountTitleString45,
  GenericTextBox,
  YearNumeric4
} from '@teresol-v2/ui-components';
export default {
  name: 'MegaSet1000',

  components: {
    Form,
    GenericDropDown,
    DateDdMmYyyy,
    GenericButton,
    AccountNumberWithoutBranchCodeNumericDashes16,
    AccountTitleString45,
    GenericTextBox,
    YearNumeric4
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

    return {
      onSubmit,
      configObject,
      BranchDropDown: {
        spanInputs: 18,
        spanLabels: 6
      },
      CurrentDateBox: {
        spanInputs: 18,
        spanLabels: 6
      },
      NextDateBox: {
        spanInputs: 18,
        spanLabels: 6
      },
      OkButton: {
        spanInputs: 24
      },
      ExitButton: {
        spanInputs: 24
      },

      AccountNoTextBox: {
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
