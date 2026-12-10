<template>
  <Form as="el-form" @submit="onSubmit">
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
        <el-col :lg="12" :md="12">
          <GenericTextBox
            v-bind="{...PoolDescriptionTextBox, ...configObject.PoolDescriptionTextBox}"
            @GenericTextBox-onBlur="
              (val) => {
                $emit('PoolDescriptionTextBox-onBlur', val);
              }
            "
            @GenericTextBox-onKeyPress="
              (val) => {
                $emit('PoolDescriptionTextBox-onKeyPress', val);
              }
            "
            @GenericTextBox-onKeyDown="
              (val) => {
                $emit('PoolDescriptionTextBox-onKeyDown', val);
              }
            "
            @GenericTextBox-onKeyUp="
              (val) => {
                $emit('PoolDescriptionTextBox-onKeyUp', val);
              }
            "
            name="PoolDescriptionTextBox"
            ref="RefPoolDescriptionTextBox"
            :values="configObject.PoolDescriptionTextBox.PoolDescriptionTextBoxValue"
            v-if="configObject.PoolDescriptionTextBox != undefined ? configObject.PoolDescriptionTextBox.isVisible : false"
          />
        </el-col>
      </el-row>
      <el-row>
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
        <el-col :lg="12" :md="12">
          <GenericDropDown
            v-bind="{ ...FacilityTypeDropDown, ...configObject.FacilityTypeDropDown }"
            @GenericDropDown-onChange="(val) => $emit('FacilityTypeDropDown-onChange', val)"
            :values="configObject.FacilityTypeDropDown.ddoptions"
            name="FacilityTypeDropDown"
            ref="RefFacilityTypeDropDown"
            v-if="configObject.FacilityTypeDropDown != undefined ? configObject.FacilityTypeDropDown.isVisible : false"
          />
        </el-col>
      </el-row>
      <el-row>
        <el-col :lg="4" :md="4"></el-col>
        <el-col :lg="8" :md="8">
          <GenericCheckBox 
            @GenericCheckBox-onChange="$emit('FinancingSBPCheckBox-onChange')"
            name="FinancingSBPCheckBox" 
            ref="ReffinancingSBPCheckBox" 
            v-bind="{...FinancingSBPCheckBox, ...configObject.FinancingSBPCheckBox}" 
            v-if="configObject.FinancingSBPCheckBox != undefined ? configObject.FinancingSBPCheckBox.isVisible : false"
          />
        </el-col>
        <el-col :lg="4" :md="4"></el-col>
        <el-col :lg="8" :md="8">
          <GenericCheckBox 
            @GenericCheckBox-onChange="$emit('AccrualParticipationCheckBox-onChange')"
            name="AccrualParticipationCheckBox" 
            ref="RefAccrualParticipationCheckBox" 
            v-bind="{...AccrualParticipationCheckBox, ...configObject.AccrualParticipationCheckBox}" 
            v-if="configObject.AccrualParticipationCheckBox != undefined ? configObject.AccrualParticipationCheckBox.isVisible : false"
          />
        </el-col>
      </el-row>
      <el-row>
        <el-col :lg="4" :md="4"></el-col>
        <el-col :lg="8" :md="8">
          <GenericCheckBox 
            @GenericCheckBox-onChange="$emit('AllowedAccountLevelCheckBox-onChange')"
            name="AllowedAccountLevelCheckBox" 
            ref="RefAllowedAccountLevelCheckBox" 
            v-bind="{...AllowedAccountLevelCheckBox, ...configObject.AllowedAccountLevelCheckBox}" 
            v-if="configObject.AllowedAccountLevelCheckBox != undefined ? configObject.AllowedAccountLevelCheckBox.isVisible : false"
          />
        </el-col>
        <el-col :lg="4" :md="4"></el-col>
        <el-col :lg="8" :md="8">
          <GenericCheckBox 
            @GenericCheckBox-onChange="$emit('AllowedDealLevelCheckBox-onChange')"
            name="AllowedDealLevelCheckBox" 
            ref="RefAllowedDealLevelCheckBox" 
            v-bind="{...AllowedDealLevelCheckBox, ...configObject.AllowedDealLevelCheckBox}" 
            v-if="configObject.AllowedDealLevelCheckBox != undefined ? configObject.AllowedDealLevelCheckBox.isVisible : false"
          />
        </el-col>
      </el-row>
      <br>
      <el-row>
        <el-col :lg="14" :md="14"></el-col>
        <el-col :lg="3" :md="3">
          <GenericButton
            @GenericButton-onClick="
              () => {
                $emit('AddButton-onClick');
              }
            "
            v-bind="{ ...AddButton, ...configObject.AddButton }"
            name="AddButton"
            ref="RefAddButton"
            v-if="configObject.AddButton != undefined ? configObject.AddButton.isVisible : false"
          />
        </el-col>
        <el-col :lg="3" :md="3">
          <GenericButton
            @GenericButton-onClick="
              () => {
                $emit('UpdateButton-onClick');
              }
            "
            v-bind="{ ...UpdateButton, ...configObject.UpdateButton }"
            name="UpdateButton"
            ref="RefUpdateButton"
            v-if="configObject.UpdateButton != undefined ? configObject.UpdateButton.isVisible : false"
          />
        </el-col>
        <el-col :lg="3" :md="3">
          <GenericButton
            @GenericButton-onClick="
              () => {
                $emit('DeleteButton-onClick');
              }
            "
            v-bind="{ ...DeleteButton, ...configObject.DeleteButton }"
            name="DeleteButton"
            ref="RefDeleteButton"
            v-if="configObject.DeleteButton != undefined ? configObject.DeleteButton.isVisible : false"
          />
        </el-col>
      </el-row>
    </fieldset>
    <br><br>
    <el-row>
      <el-col :lg="24" :md="24">
        <GenericSortableTableView
          @GenericSortableTableView-onClickRow="
            (val) => {
              $emit('AccCodeDescriptionTable-onClickRow', val);
            }
          "
          @GenericSortableTableView-onCurrentRow="(val) => $emit('AccCodeDescriptionTable-onCurrentRow', val)"
          @GenericSortableTableView-onDoubleClickRow="(val) => $emit('AccCodeDescriptionTable-onDoubleClickRow', val)"
          v-bind="{ ...AccCodeDescriptionTable, ...configObject.AccCodeDescriptionTable }"
          name="AccCodeDescriptionTable"
          ref="RefAccCodeDescriptionTable"
          v-if="configObject.AccCodeDescriptionTable != undefined ? configObject.AccCodeDescriptionTable.isVisible : false"
        />
      </el-col>
    </el-row>
    <br><br>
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
        <el-col :lg="17" :md="17"></el-col>
        <el-col :lg="3" :md="3">
          <GenericButton
            @GenericButton-onClick="
              () => {
                $emit('ExitButton-onClick');
              }
            "
            v-bind="{ ...ExitButton, ...configObject.ExitButton }"
            name="ExitButton"
            ref="RefExitButton"
            v-if="configObject.ExitButton != undefined ? configObject.ExitButton.isVisible : false"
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
    GenericSortableTableView,
    GenericDropDown,
    GenericCompositeAlphaNumericSpecialWithButton,
    GenericCheckBox
  } from "@teresol-v2/ui-components";
  export default {
    name: 'MegaSet1508',

    components: {
      Form,
      GenericTextBox,
      GenericButton,
      GenericSortableTableView,
      GenericDropDown,
      GenericCompositeAlphaNumericSpecialWithButton,
      GenericCheckBox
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
        PoolCodeDropDown: {
          spanInputs: ref(13),
          spanLabels: ref(8)
        },
        PoolDescriptionTextBox: {
          spanInputs: ref(13),
          spanLabels: ref(8)
        },
        FacilityTypeDropDown: {
          spanInputs: ref(13),
          spanLabels: ref(8)
        },
        FinancingSBPCheckBox: {
          spanInputs: ref(13),
          spanLabels: ref(8)
        },
        AccrualParticipationCheckBox: {
          spanInputs: ref(13),
          spanLabels: ref(8)
        },
        AllowedAccountLevelCheckBox: {
          spanInputs: ref(13),
          spanLabels: ref(8)
        },
        AllowedDealLevelCheckBox: {
          spanInputs: ref(13),
          spanLabels: ref(8)
        },
        AddButton: {
          spanLabels: ref(8),
          spanInputs: ref(20)
        },
        UpdateButton: {
          spanLabels: ref(8),
          spanInputs: ref(20)
        },
        DeleteButton: {
          spanLabels: ref(8),
          spanInputs: ref(20)
        },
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
        SaveButton: {
          spanLabels: ref(8),
          spanInputs: ref(20)
        },
        ExitButton: {
          spanLabels: ref(8),
          spanInputs: ref(20)
        }
      };
    }
  };
</script>
