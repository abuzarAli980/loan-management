<template>
  <Form as="el-form" @submit="onSubmit">
    <fieldset v-if="configObject.RemarksTextBox != undefined ? configObject.RemarksTextBox.isVisible : false">
      <el-row>
        <el-col :lg="24" :md="24">
          <GenericTextBox
            v-bind="{...RemarksTextBox, ...configObject.RemarksTextBox}"
            @GenericTextBox-onBlur="
              (val) => {
                $emit('RemarksTextBox-onBlur', val);
              }
            "
            @GenericTextBox-onKeyPress="
              (val) => {
                $emit('RemarksTextBox-onKeyPress', val);
              }
            "
            @GenericTextBox-onKeyDown="
              (val) => {
                $emit('RemarksTextBox-onKeyDown', val);
              }
            "
            @GenericTextBox-onKeyUp="
              (val) => {
                $emit('RemarksTextBox-onKeyUp', val);
              }
            "
            name="RemarksTextBox"
            ref="RefRemarksTextBox"
            :values="configObject.RemarksTextBox.RemarksTextBoxValue"
            v-if="configObject.RemarksTextBox != undefined ? configObject.RemarksTextBox.isVisible : false"
          />
        </el-col>
      </el-row>
      <br>  
      <el-row>
        <el-col :lg="4" :md="4"></el-col>
        <el-col :lg="3" :md="3">
          <GenericButton
            @GenericButton-onClick="
              () => {
                $emit('AuthorizeButton-onClick');
              }
            "
            v-bind="{ ...AuthorizeButton, ...configObject.AuthorizeButton }"
            name="AuthorizeButton"
            ref="RefAuthorizeButton"
            v-if="configObject.AuthorizeButton != undefined ? configObject.AuthorizeButton.isVisible : false"
          />
        </el-col>
        <el-col :lg="3" :md="3">
          <GenericButton
            @GenericButton-onClick="
              () => {
                $emit('RejectButton-onClick');
              }
            "
            v-bind="{ ...RejectButton, ...configObject.RejectButton }"
            name="RejectButton"
            ref="RefRejectButton"
            v-if="configObject.RejectButton != undefined ? configObject.RejectButton.isVisible : false"
          />
        </el-col>
      </el-row>
    </fieldset>
    <br><br>
    <fieldset>
      <el-row>
        <el-col :lg="12" :md="12">
          <GenericDropDown
            v-bind="{ ...PoolCodeDropDown, ...configObject.PoolCodeDropDown }"
            @GenericDropDown-onChange="(val) => $emit('PoolCodeDropDown-onChange', val)"
            :values="configObject.PoolCodeDropDown.ddoptions"
            name="PoolCodeDropDown"
            ref="RefPoolCodeDropDown"
            v-if="configObject.PoolCodeDropDown != undefined ? configObject.PoolCodeDropDown.isVisible : false"
          />
        </el-col>
      </el-row>
      <el-row>
        <el-col :lg="12" :md="12">
          <GenericDropDown
            v-bind="{ ...BranchDropDown, ...configObject.BranchDropDown }"
            @GenericDropDown-onChange="(val) => $emit('BranchDropDown-onChange', val)"
            :values="configObject.BranchDropDown.ddoptions"
            name="BranchDropDown"
            ref="RefBranchDropDown"
            v-if="configObject.BranchDropDown != undefined ? configObject.BranchDropDown.isVisible : false"
          />
        </el-col>
        <el-col :lg="12" :md="12">
          <GenericCompositeAlphaNumericSpecialWithButton
            @GenericCompositeAlphaNumericSpecialWithButtonLeft-onChange="
              (val) => {
                $emit('AccTypeAlphaNumEle-onBlur', val);
              }
            "
            @BrowseButton-onClick="
              () => {
                $emit('AccTypeAlphaNumEleBrowseButton-onClick');
              }
            "
            :isDisabledRight="true"
            :isDisabledLeft="true"
            :label="configObject.AccTypeAlphaNumEle.label"
            :spanInputLeft="configObject.AccTypeAlphaNumEle.spanInputLeft"
            :spanInputRight="configObject.AccTypeAlphaNumEle.spanInputRight"
            :spanInputButton="configObject.AccTypeAlphaNumEle.spanInputButton"
            :spanLabels="configObject.AccTypeAlphaNumEle.spanLabels"
            :spanInputs="configObject.AccTypeAlphaNumEle.spanInputs"
            name="AccTypeAlphaNumEle"
            ref="RefAccTypeAlphaNumEle"
            :values="configObject.AccTypeAlphaNumEle.AccTypeAlphaNumEleValue"
            v-if="configObject.AccTypeAlphaNumEle != undefined ? configObject.AccTypeAlphaNumEle.isVisible : false"
          />
        </el-col>
      </el-row>
      <el-row>
        <el-col :lg="12" :md="12">
          <GenericCompositeAlphaNumericSpecialWithButton
            @GenericCompositeAlphaNumericSpecialWithButtonLeft-onChange="
              (val) => {
                $emit('CustomerNumAlphaNumEle-onBlur', val);
              }
            "
            @BrowseButton-onClick="
              () => {
                $emit('CustomerNumAlphaNumEleBrowseButton-onClick');
              }
            "
            :isDisabledRight="true"
            :isDisabledLeft="true"
            :label="configObject.CustomerNumAlphaNumEle.label"
            :spanInputLeft="configObject.CustomerNumAlphaNumEle.spanInputLeft"
            :spanInputRight="configObject.CustomerNumAlphaNumEle.spanInputRight"
            :spanInputButton="configObject.CustomerNumAlphaNumEle.spanInputButton"
            :spanLabels="configObject.CustomerNumAlphaNumEle.spanLabels"
            :spanInputs="configObject.CustomerNumAlphaNumEle.spanInputs"
            name="CustomerNumAlphaNumEle"
            ref="RefCustomerNumAlphaNumEle"
            :values="configObject.CustomerNumAlphaNumEle.CustomerNumAlphaNumEleValue"
            v-if="configObject.CustomerNumAlphaNumEle != undefined ? configObject.CustomerNumAlphaNumEle.isVisible : false"
          />
        </el-col>
        <el-col :lg="12" :md="12">
          <GenericCompositeAlphaNumericSpecialWithButton
            @GenericCompositeAlphaNumericSpecialWithButtonLeft-onChange="
              (val) => {
                $emit('AccountNumAlphaNumEle-onBlur', val);
              }
            "
            @BrowseButton-onClick="
              () => {
                $emit('AccountNumAlphaNumEleBrowseButton-onClick');
              }
            "
            :isDisabledRight="true"
            :isDisabledLeft="true"
            :label="configObject.AccountNumAlphaNumEle.label"
            :spanInputLeft="configObject.AccountNumAlphaNumEle.spanInputLeft"
            :spanInputRight="configObject.AccountNumAlphaNumEle.spanInputRight"
            :spanInputButton="configObject.AccountNumAlphaNumEle.spanInputButton"
            :spanLabels="configObject.AccountNumAlphaNumEle.spanLabels"
            :spanInputs="configObject.AccountNumAlphaNumEle.spanInputs"
            name="AccountNumAlphaNumEle"
            ref="RefAccountNumAlphaNumEle"
            :values="configObject.AccountNumAlphaNumEle.AccountNumAlphaNumEleValue"
            v-if="configObject.AccountNumAlphaNumEle != undefined ? configObject.AccountNumAlphaNumEle.isVisible : false"
          />
        </el-col>
      </el-row>
      <el-row>
        <el-col :lg="12" :md="12">
          <GenericDropDown
            v-bind="{ ...OwnBankDropDown, ...configObject.OwnBankDropDown }"
            @GenericDropDown-onChange="(val) => $emit('OwnBankDropDown-onChange', val)"
            :values="configObject.OwnBankDropDown.ddoptions"
            name="OwnBankDropDown"
            ref="RefOwnBankDropDown"
            v-if="configObject.OwnBankDropDown != undefined ? configObject.OwnBankDropDown.isVisible : false"
          />
        </el-col>
        <el-col :lg="12" :md="12">
          <AmountNumericDecimal3Point5 
            @AmountNumericDecimal3Point5-onBlur="(val) => {
              $emit('PSRBankTextBox-onBlur', val);
              }
            " 
            @AmountNumericDecimal3Point5-onChange="(val) => {
              $emit('PSRBankTextBox-onChange', val);
              }
            " 
            @AmountNumericDecimal3Point5-onKeyPress="(val) => {
              $emit('PSRBankTextBox-onKeyPress', val);
              }
            " 
            @AmountNumericDecimal3Point5-onKeyUp="(val) => {
              $emit('PSRBankTextBox-onKeyUp', val);
              }
            " 
            @AmountNumericDecimal3Point5-onFocus="(val) => {
              $emit('PSRBankTextBox-onFocus', val);
              }
            " 
            name="PSRBankTextBox" 
            ref="RefPSRBankTextBox"
            v-if="configObject.PSRBankTextBox != undefined ? configObject.PSRBankTextBox.isVisible : false"
            :values="configObject.PSRBankTextBox.PSRBankTextBoxValue" 
            v-bind="{...PSRBankTextBox, ...configObject.PSRBankTextBox}" 
          />
        </el-col>
      </el-row>
      <el-row>
        <el-col :lg="12" :md="12">
          <AmountNumericDecimal3Point5 
            @AmountNumericDecimal3Point5-onBlur="(val) => {
              $emit('OwnCustomerWeightageTextBox-onBlur', val);
              }
            " 
            @AmountNumericDecimal3Point5-onChange="(val) => {
              $emit('OwnCustomerWeightageTextBox-onChange', val);
              }
            " 
            @AmountNumericDecimal3Point5-onKeyPress="(val) => {
              $emit('OwnCustomerWeightageTextBox-onKeyPress', val);
              }
            " 
            @AmountNumericDecimal3Point5-onKeyUp="(val) => {
              $emit('OwnCustomerWeightageTextBox-onKeyUp', val);
              }
            " 
            @AmountNumericDecimal3Point5-onFocus="(val) => {
              $emit('OwnCustomerWeightageTextBox-onFocus', val);
              }
            " 
            name="OwnCustomerWeightageTextBox" 
            ref="RefOwnCustomerWeightageTextBox"
            v-if="configObject.OwnCustomerWeightageTextBox != undefined ? configObject.OwnCustomerWeightageTextBox.isVisible : false"
            :values="configObject.OwnCustomerWeightageTextBox.OwnCustomerWeightageTextBoxValue" 
            v-bind="{...OwnCustomerWeightageTextBox, ...configObject.OwnCustomerWeightageTextBox}" 
          />
        </el-col>
      </el-row>
    </fieldset>
    <br><br>
    <fieldset>
      <el-row>
        <el-col :lg="3" :md="3">
          <GenericButton
            @GenericButton-onClick="
              () => {
                $emit('SaveButton-onClick');
              }
            "
            v-bind="{ ...SaveButton, ...configObject.SaveButton }"
            name="SaveButton"
            ref="RefSaveButton"
            v-if="configObject.SaveButton != undefined ? configObject.SaveButton.isVisible : false"
          />
        </el-col>
        <el-col :lg="18" :md="18"></el-col>
        <el-col :lg="3" :md="3">
          <GenericButton
            @GenericButton-onClick="
              () => {
                $emit('BackButton-onClick');
              }
            "
            v-bind="{ ...BackButton, ...configObject.BackButton }"
            name="BackButton"
            ref="RefBackButton"
            v-if="configObject.BackButton != undefined ? configObject.BackButton.isVisible : false"
          />
        </el-col>
      </el-row>
    </fieldset>
  </Form>
</template>

<script>
  import { Form, useForm } from 'vee-validate';
  import { reactive, ref } from 'vue';
  import {
    GenericTextBox,
    GenericButton,
    GenericDropDown,
    GenericCompositeAlphaNumericSpecialWithButton,
    AmountNumericDecimal3Point5
  } from "@teresol-v2/ui-components";
  export default {
    name: 'MegaSet1512',

    components: {
      Form,
      GenericTextBox,
      GenericButton,
      GenericDropDown,
      GenericCompositeAlphaNumericSpecialWithButton,
      AmountNumericDecimal3Point5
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
        RemarksTextBox: {
          spanInputs: ref(7),
          spanLabels: ref(4)
        },
        AuthorizeButton: {
          spanLabels: ref(8),
          spanInputs: ref(20)
        },
        RejectButton: {
          spanLabels: ref(8),
          spanInputs: ref(20)
        },
        PoolCodeDropDown: {
          spanInputs: ref(15),
          spanLabels: ref(8)
        },
        BranchDropDown: {
          spanInputs: ref(15),
          spanLabels: ref(8)
        },
        OwnBankDropDown: {
          spanInputs: ref(15),
          spanLabels: ref(8)
        },
        PSRBankTextBox: {
          spanInputs: ref(15),
          spanLabels: ref(8)
        },
        OwnCustomerWeightageTextBox: {
          spanInputs: ref(15),
          spanLabels: ref(8)
        },
        SaveButton: {
          spanLabels: ref(8),
          spanInputs: ref(20)
        },
        BackButton: {
          spanLabels: ref(8),
          spanInputs: ref(20)
        }
      };
    }
  };
</script>
