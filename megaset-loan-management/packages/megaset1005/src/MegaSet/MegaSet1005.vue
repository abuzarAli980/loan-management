<template>
  <div class="app-shell">
    <section class="app-main">
      <header class="title-bar">
        <span>{{ configObj.screenTitle || '' }}</span>
        <span>{{ configObj.versionText || '' }}</span>
      </header>
      <main class="work-area">
  <Form as="el-form" @submit="onSubmit">
    <!-- SECTION 1: Top Header (Hidden in Book; Visible in Modify, Cancel, Inquire) -->
    <fieldset
      class="header-section"
      v-if="configObject.section1 != undefined ? configObject.section1.isVisible : false"
    >
      <el-row>
        <el-col :md="14" :lg="14">
          <el-form-item
            class="bold-header"
            v-if="configObject.LoanNoYearTextBox != undefined ? configObject.LoanNoYearTextBox.isVisible : false"
          >
            {{ configObject.LoanNoYearTextBox.label }}:
            {{ configObject.LoanNoYearTextBox.LoanNoYearTextBoxValue }}
          </el-form-item>
        </el-col>
        <el-col :md="10" :lg="10">
          <el-form-item
            class="bold-header"
            v-if="configObject.StatusTextBox != undefined ? configObject.StatusTextBox.isVisible : false"
          >
            {{ configObject.StatusTextBox.label }}:
            {{ configObject.StatusTextBox.StatusTextBoxValue }}
          </el-form-item>
        </el-col>
      </el-row>
    </fieldset>

    <!-- SECTION 2: A/C Information -->
    <fieldset
      class="black-fieldset"
      v-if="configObject.section2 != undefined ? configObject.section2.isVisible : false"
    >
      <legend>A/C Information</legend>
      <el-row :gutter="12">
        <el-col :md="12" :lg="12">
          <GenericTextBox
            @GenericTextBox-onBlur="(val) => $emit('AccountNoTextBox-onBlur', val)"
            name="AccountNoTextBox"
            ref="RefAccountNoTextBox"
            v-if="configObject.AccountNoTextBox != undefined ? configObject.AccountNoTextBox.isVisible : false"
            v-bind="{ ...AccountNoTextBox, ...configObject.AccountNoTextBox }"
            :values="configObject.AccountNoTextBox.AccountNoTextBoxValue"
          />
        </el-col>
        <el-col :md="12" :lg="12">
          <GenericTextBox
            @GenericTextBox-onBlur="(val) => $emit('AccountTitleTextBox-onBlur', val)"
            name="AccountTitleTextBox"
            ref="RefAccountTitleTextBox"
            v-if="configObject.AccountTitleTextBox != undefined ? configObject.AccountTitleTextBox.isVisible : false"
            v-bind="{ ...AccountTitleTextBox, ...configObject.AccountTitleTextBox }"
            :values="configObject.AccountTitleTextBox.AccountTitleTextBoxValue"
          />
        </el-col>
        <el-col :md="12" :lg="12">
          <GenericTextBox
            @GenericTextBox-onBlur="(val) => $emit('AccountCurrencyTextBox-onBlur', val)"
            name="AccountCurrencyTextBox"
            ref="RefAccountCurrencyTextBox"
            v-if="configObject.AccountCurrencyTextBox != undefined ? configObject.AccountCurrencyTextBox.isVisible : false"
            v-bind="{ ...AccountCurrencyTextBox, ...configObject.AccountCurrencyTextBox }"
            :values="configObject.AccountCurrencyTextBox.AccountCurrencyTextBoxValue"
          />
        </el-col>
      </el-row>
    </fieldset>

    <!-- SECTION 3: GL Accounts & Limits -->
    <fieldset
      v-if="configObject.section3 != undefined ? configObject.section3.isVisible : false"
    >
      <el-row :gutter="12">
        <el-col :md="12" :lg="12" class="bold-label">
          <GenericTextBox
            @GenericTextBox-onBlur="(val) => $emit('AssetGlTextBox-onBlur', val)"
            name="AssetGlTextBox"
            ref="RefAssetGlTextBox"
            v-if="configObject.AssetGlTextBox != undefined ? configObject.AssetGlTextBox.isVisible : false"
            v-bind="{ ...AssetGlTextBox, ...configObject.AssetGlTextBox }"
            :values="configObject.AssetGlTextBox.AssetGlTextBoxValue"
          />
        </el-col>
        <el-col :md="12" :lg="12">
          <GenericTextBox
            @GenericTextBox-onBlur="(val) => $emit('TotalLimitAmountTextBox-onBlur', val)"
            name="TotalLimitAmountTextBox"
            ref="RefTotalLimitAmountTextBox"
            v-if="configObject.TotalLimitAmountTextBox != undefined ? configObject.TotalLimitAmountTextBox.isVisible : false"
            v-bind="{ ...TotalLimitAmountTextBox, ...configObject.TotalLimitAmountTextBox }"
            :values="configObject.TotalLimitAmountTextBox.TotalLimitAmountTextBoxValue"
          />
        </el-col>
        <el-col :md="12" :lg="12" class="bold-label">
          <GenericTextBox
            @GenericTextBox-onBlur="(val) => $emit('IncomeGlTextBox-onBlur', val)"
            name="IncomeGlTextBox"
            ref="RefIncomeGlTextBox"
            v-if="configObject.IncomeGlTextBox != undefined ? configObject.IncomeGlTextBox.isVisible : false"
            v-bind="{ ...IncomeGlTextBox, ...configObject.IncomeGlTextBox }"
            :values="configObject.IncomeGlTextBox.IncomeGlTextBoxValue"
          />
        </el-col>
        <el-col :md="12" :lg="12">
          <GenericTextBox
            @GenericTextBox-onBlur="(val) => $emit('LimitBalanceTextBox-onBlur', val)"
            name="LimitBalanceTextBox"
            ref="RefLimitBalanceTextBox"
            v-if="configObject.LimitBalanceTextBox != undefined ? configObject.LimitBalanceTextBox.isVisible : false"
            v-bind="{ ...LimitBalanceTextBox, ...configObject.LimitBalanceTextBox }"
            :values="configObject.LimitBalanceTextBox.LimitBalanceTextBoxValue"
          />
        </el-col>
      </el-row>
    </fieldset>

    <!-- SECTION 4: Deal Info (Grant Date, Deal Amount, 3-Box Document Ref No., Remarks, Accrual) -->
    <fieldset
      v-if="configObject.section4 != undefined ? configObject.section4.isVisible : false"
    >
      <el-row :gutter="12">
        <!-- Left Side: Grant Date & Deal Amount -->
        <el-col :md="10" :lg="10">
          <el-row>
            <el-col :md="24" :lg="24">
              <GenericTextBox
                @GenericTextBox-onBlur="(val) => $emit('GrantDateTextBox-onBlur', val)"
                name="GrantDateTextBox"
                ref="RefGrantDateTextBox"
                v-if="configObject.GrantDateTextBox != undefined ? configObject.GrantDateTextBox.isVisible : false"
                v-bind="{ ...GrantDateTextBox, ...configObject.GrantDateTextBox }"
                :values="configObject.GrantDateTextBox.GrantDateTextBoxValue"
              />
            </el-col>
            <el-col :md="24" :lg="24">
              <AmountNumericDecimal12Point2
                @AmountNumericDecimal12Point2-onBlur="(val) => $emit('DealAmountTextBox-onBlur', val)"
                @AmountNumericDecimal12Point2-onChange="(val) => $emit('DealAmountTextBox-onChange', val)"
                @AmountNumericDecimal12Point2-onKeyUp="(val) => $emit('DealAmountTextBox-onKeyUp', val)"
                name="DealAmountTextBox"
                ref="RefDealAmountTextBox"
                v-if="configObject.DealAmountTextBox != undefined ? configObject.DealAmountTextBox.isVisible : false"
                v-bind="{ ...DealAmountTextBox, ...configObject.DealAmountTextBox }"
                :values="configObject.DealAmountTextBox.DealAmountTextBoxValue"
              />
            </el-col>
          </el-row>
        </el-col>

        <!-- Right Side: Document Ref. No. (3 Boxes), Remarks, Accrual -->
        <el-col :md="14" :lg="14">
          <el-row :gutter="4">
            <el-col :md="12" :lg="12">
              <GenericTextBox
                @GenericTextBox-onBlur="(val) => $emit('DocRefPart1TextBox-onBlur', val)"
                @GenericTextBox-onChange="(val) => $emit('DocRefPart1TextBox-onChange', val)"
                @GenericTextBox-onKeyUp="(val) => $emit('DocRefPart1TextBox-onKeyUp', val)"
                name="DocRefPart1TextBox"
                ref="RefDocRefPart1TextBox"
                v-if="configObject.DocRefPart1TextBox != undefined ? configObject.DocRefPart1TextBox.isVisible : false"
                v-bind="{ ...DocRefPart1TextBox, ...configObject.DocRefPart1TextBox }"
                :values="configObject.DocRefPart1TextBox.DocRefPart1TextBoxValue"
              />
            </el-col>
            <el-col :md="5" :lg="5">
              <GenericTextBox
                @GenericTextBox-onBlur="(val) => $emit('DocRefPart2TextBox-onBlur', val)"
                @GenericTextBox-onChange="(val) => $emit('DocRefPart2TextBox-onChange', val)"
                @GenericTextBox-onKeyUp="(val) => $emit('DocRefPart2TextBox-onKeyUp', val)"
                name="DocRefPart2TextBox"
                ref="RefDocRefPart2TextBox"
                v-if="configObject.DocRefPart2TextBox != undefined ? configObject.DocRefPart2TextBox.isVisible : false"
                v-bind="{ ...DocRefPart2TextBox, ...configObject.DocRefPart2TextBox }"
                :values="configObject.DocRefPart2TextBox.DocRefPart2TextBoxValue"
              />
            </el-col>
            <el-col :md="2" :lg="2" class="slash-separator">
              <span>/</span>
            </el-col>
            <el-col :md="5" :lg="5">
              <GenericTextBox
                @GenericTextBox-onBlur="(val) => $emit('DocRefPart3TextBox-onBlur', val)"
                @GenericTextBox-onChange="(val) => $emit('DocRefPart3TextBox-onChange', val)"
                @GenericTextBox-onKeyUp="(val) => $emit('DocRefPart3TextBox-onKeyUp', val)"
                name="DocRefPart3TextBox"
                ref="RefDocRefPart3TextBox"
                v-if="configObject.DocRefPart3TextBox != undefined ? configObject.DocRefPart3TextBox.isVisible : false"
                v-bind="{ ...DocRefPart3TextBox, ...configObject.DocRefPart3TextBox }"
                :values="configObject.DocRefPart3TextBox.DocRefPart3TextBoxValue"
              />
            </el-col>

            <el-col :md="24" :lg="24">
              <GenericTextBox
                @GenericTextBox-onBlur="(val) => $emit('RemarksTextBox-onBlur', val)"
                @GenericTextBox-onChange="(val) => $emit('RemarksTextBox-onChange', val)"
                @GenericTextBox-onKeyUp="(val) => $emit('RemarksTextBox-onKeyUp', val)"
                name="RemarksTextBox"
                ref="RefRemarksTextBox"
                v-if="configObject.RemarksTextBox != undefined ? configObject.RemarksTextBox.isVisible : false"
                v-bind="{ ...RemarksTextBox, ...configObject.RemarksTextBox }"
                :values="configObject.RemarksTextBox.RemarksTextBoxValue"
              />
            </el-col>

            <el-col :md="24" :lg="24">
              <GenericTextBox
                @GenericTextBox-onBlur="(val) => $emit('AccrualTextBox-onBlur', val)"
                name="AccrualTextBox"
                ref="RefAccrualTextBox"
                v-if="configObject.AccrualTextBox != undefined ? configObject.AccrualTextBox.isVisible : false"
                v-bind="{ ...AccrualTextBox, ...configObject.AccrualTextBox }"
                :values="configObject.AccrualTextBox.AccrualTextBoxValue"
              />
            </el-col>
          </el-row>
        </el-col>
      </el-row>
    </fieldset>

    <!-- SECTION 5: Repayment (with nested Tenor) & Markup -->
    <fieldset
      class="plain-fieldset"
      v-if="configObject.section5 != undefined ? configObject.section5.isVisible : false"
    >
      <el-row :gutter="12">
        <!-- Left Panel: Repayment -->
        <el-col :md="11" :lg="11">
          <fieldset class="black-fieldset">
            <legend>Repayment</legend>
            <el-row>
              <el-col :md="24" :lg="24">
                <GenericRadioButton
                  @GenericRadioButton-onChange="(val) => $emit('RepaymentRadioButton-onChange', val)"
                  @GenericRadioButton-onClick="(val) => $emit('RepaymentRadioButton-onClick', val)"
                  @GenericRadioButton-onFocus="(val) => $emit('RepaymentRadioButton-onFocus', val)"
                  name="RepaymentRadioButton"
                  ref="RefRepaymentRadioButton"
                  v-bind="{ ...RepaymentRadioButton, ...configObject.RepaymentRadioButton }"
                  :values="configObject.RepaymentRadioButton.RepaymentRadioButtonValue"
                  v-if="configObject.RepaymentRadioButton != undefined ? configObject.RepaymentRadioButton.isVisible : false"
                />
              </el-col>
            </el-row>

            <fieldset>
            <fieldset class="black-fieldset nested-fieldset">
              <legend>Tenor</legend>
              <el-row :gutter="8">
                <el-col :md="24" :lg="24">
                  <GenericRadioButton
                    @GenericRadioButton-onChange="(val) => $emit('TenorRadioButton-onChange', val)"
                    @GenericRadioButton-onClick="(val) => $emit('TenorRadioButton-onClick', val)"
                    @GenericRadioButton-onFocus="(val) => $emit('TenorRadioButton-onFocus', val)"
                    name="TenorRadioButton"
                    ref="RefTenorRadioButton"
                    v-bind="{ ...TenorRadioButton, ...configObject.TenorRadioButton }"
                    :values="configObject.TenorRadioButton.TenorRadioButtonValue"
                    v-if="configObject.TenorRadioButton != undefined ? configObject.TenorRadioButton.isVisible : false"
                  />
                </el-col>
                <el-col :md="12" :lg="12">
                  <GenericTextBox
                    @GenericTextBox-onBlur="(val) => $emit('NoOfDaysTextBox-onBlur', val)"
                    @GenericTextBox-onChange="(val) => $emit('NoOfDaysTextBox-onChange', val)"
                    @GenericTextBox-onKeyUp="(val) => $emit('NoOfDaysTextBox-onKeyUp', val)"
                    name="NoOfDaysTextBox"
                    ref="RefNoOfDaysTextBox"
                    v-if="configObject.NoOfDaysTextBox != undefined ? configObject.NoOfDaysTextBox.isVisible : false"
                    v-bind="{ ...NoOfDaysTextBox, ...configObject.NoOfDaysTextBox }"
                    :values="configObject.NoOfDaysTextBox.NoOfDaysTextBoxValue"
                  />
                </el-col>
                <el-col :md="12" :lg="12">
                  <GenericTextBox
                    @GenericTextBox-onBlur="(val) => $emit('MaturityDateTextBox-onBlur', val)"
                    name="MaturityDateTextBox"
                    ref="RefMaturityDateTextBox"
                    v-if="configObject.MaturityDateTextBox != undefined ? configObject.MaturityDateTextBox.isVisible : false"
                    v-bind="{ ...MaturityDateTextBox, ...configObject.MaturityDateTextBox }"
                    :values="configObject.MaturityDateTextBox.MaturityDateTextBoxValue"
                  />
                </el-col>
              </el-row>
            </fieldset>
            </fieldset>
          </fieldset>
        </el-col>

        <!-- Right Panel: Markup -->
        <el-col :md="13" :lg="13">
          <fieldset class="black-fieldset">
            <legend>Markup</legend>
            <el-row :gutter="8">
              <el-col :md="24" :lg="24" class="bold-value">
                <GenericDropDown
                  @GenericDropDown-onChange="(val) => $emit('BaseDropDown-onChange', val)"
                  v-bind="{ ...BaseDropDown, ...configObject.BaseDropDown }"
                  v-if="configObject.BaseDropDown != undefined ? configObject.BaseDropDown.isVisible : false"
                  :defaultValue="configObject.BaseDropDown.BaseDropDownValue"
                  :values="configObject.BaseDropDown.BaseDropDownList"
                  name="BaseDropDown"
                  ref="RefBaseDropDown"
                />
              </el-col>

              <el-col :md="10" :lg="10">
                <GenericTextBox
                  @GenericTextBox-onBlur="(val) => $emit('BaseRateTextBox-onBlur', val)"
                  @GenericTextBox-onChange="(val) => $emit('BaseRateTextBox-onChange', val)"
                  @GenericTextBox-onKeyUp="(val) => $emit('BaseRateTextBox-onKeyUp', val)"
                  name="BaseRateTextBox"
                  ref="RefBaseRateTextBox"
                  v-if="configObject.BaseRateTextBox != undefined ? configObject.BaseRateTextBox.isVisible : false"
                  v-bind="{ ...BaseRateTextBox, ...configObject.BaseRateTextBox }"
                  :values="configObject.BaseRateTextBox.BaseRateTextBoxValue"
                />
              </el-col>
              <el-col :md="14" :lg="14">
                <GenericTextBox
                  @GenericTextBox-onBlur="(val) => $emit('SpreadRateTextBox-onBlur', val)"
                  @GenericTextBox-onChange="(val) => $emit('SpreadRateTextBox-onChange', val)"
                  @GenericTextBox-onKeyUp="(val) => $emit('SpreadRateTextBox-onKeyUp', val)"
                  name="SpreadRateTextBox"
                  ref="RefSpreadRateTextBox"
                  v-if="configObject.SpreadRateTextBox != undefined ? configObject.SpreadRateTextBox.isVisible : false"
                  v-bind="{ ...SpreadRateTextBox, ...configObject.SpreadRateTextBox }"
                  :values="configObject.SpreadRateTextBox.SpreadRateTextBoxValue"
                />
              </el-col>

              <el-col :md="10" :lg="10"></el-col>
              <el-col :md="14" :lg="14">
                <GenericTextBox
                  @GenericTextBox-onBlur="(val) => $emit('ApplicableRateTextBox-onBlur', val)"
                  name="ApplicableRateTextBox"
                  ref="RefApplicableRateTextBox"
                  v-if="configObject.ApplicableRateTextBox != undefined ? configObject.ApplicableRateTextBox.isVisible : false"
                  v-bind="{ ...ApplicableRateTextBox, ...configObject.ApplicableRateTextBox }"
                  :values="configObject.ApplicableRateTextBox.ApplicableRateTextBoxValue"
                />
              </el-col>

              <!-- <el-col :md="10" :lg="10"></el-col>
              <el-col :md="14" :lg="14">
                <GenericTextBox
                  @GenericTextBox-onBlur="(val) => $emit('OdRateTextBox-onBlur', val)"
                  @GenericTextBox-onChange="(val) => $emit('OdRateTextBox-onChange', val)"
                  @GenericTextBox-onKeyUp="(val) => $emit('OdRateTextBox-onKeyUp', val)"
                  name="OdRateTextBox"
                  ref="RefOdRateTextBox"
                  v-if="configObject.OdRateTextBox != undefined ? configObject.OdRateTextBox.isVisible : false"
                  v-bind="{ ...OdRateTextBox, ...configObject.OdRateTextBox }"
                  :values="configObject.OdRateTextBox.OdRateTextBoxValue"
                />
              </el-col> -->
            </el-row>
          </fieldset>
        </el-col>
      </el-row>
    </fieldset>

    <!-- SECTION 6: Calculated Totals (Profit Amount & Receivable Amt. at Maturity) -->
    <fieldset
      class="plain-fieldset"
      v-if="configObject.section6 != undefined ? configObject.section6.isVisible : false"
    >
      <el-row>
        <el-col :md="11" :lg="11">
          <fieldset class="black-fieldset">
            <el-row>
              <el-col :md="24" :lg="24">
                <GenericTextBox
                  @GenericTextBox-onBlur="(val) => $emit('ProfitAmountTextBox-onBlur', val)"
                  name="ProfitAmountTextBox"
                  ref="RefProfitAmountTextBox"
                  v-if="configObject.ProfitAmountTextBox != undefined ? configObject.ProfitAmountTextBox.isVisible : false"
                  v-bind="{ ...ProfitAmountTextBox, ...configObject.ProfitAmountTextBox }"
                  :values="configObject.ProfitAmountTextBox.ProfitAmountTextBoxValue"
                />
              </el-col>
              <el-col :md="24" :lg="24">
                <GenericTextBox
                  @GenericTextBox-onBlur="(val) => $emit('ReceivableAmountTextBox-onBlur', val)"
                  name="ReceivableAmountTextBox"
                  ref="RefReceivableAmountTextBox"
                  v-if="configObject.ReceivableAmountTextBox != undefined ? configObject.ReceivableAmountTextBox.isVisible : false"
                  v-bind="{ ...ReceivableAmountTextBox, ...configObject.ReceivableAmountTextBox }"
                  :values="configObject.ReceivableAmountTextBox.ReceivableAmountTextBoxValue"
                />
              </el-col>
            </el-row>
          </fieldset>
        </el-col>
      </el-row>
    </fieldset>

    <!-- SECTION 7: Action Buttons Footer -->
    <fieldset
      v-if="configObject.section7 != undefined ? configObject.section7.isVisible : false"
    >
      <el-row :gutter="8">
        <el-col :md="3" :lg="3">
          <GenericButton
            @GenericButton-onClick="$emit('BookButton-onClick')"
            name="BookButton"
            ref="RefBookButton"
            v-bind="{ ...BookButton, ...configObject.BookButton }"
            v-if="configObject.BookButton != undefined ? configObject.BookButton.isVisible : false"
          />
          <GenericButton
            @GenericButton-onClick="$emit('ModifyButton-onClick')"
            name="ModifyButton"
            ref="RefModifyButton"
            v-bind="{ ...ModifyButton, ...configObject.ModifyButton }"
            v-if="configObject.ModifyButton != undefined ? configObject.ModifyButton.isVisible : false"
          />
          <GenericButton
            @GenericButton-onClick="$emit('CancelButton-onClick')"
            name="CancelButton"
            ref="RefCancelButton"
            v-bind="{ ...CancelButton, ...configObject.CancelButton }"
            v-if="configObject.CancelButton != undefined ? configObject.CancelButton.isVisible : false"
          />
        </el-col>

        <el-col :md="15" :lg="15"></el-col>

        <el-col :md="3" :lg="3">
          <GenericButton
            @GenericButton-onClick="$emit('BackButton-onClick')"
            name="BackButton"
            ref="RefBackButton"
            v-bind="{ ...BackButton, ...configObject.BackButton }"
            v-if="configObject.BackButton != undefined ? configObject.BackButton.isVisible : false"
          />
        </el-col>
        <el-col :md="3" :lg="3">
          <GenericButton
            @GenericButton-onClick="$emit('ExitButton-onClick')"
            name="ExitButton"
            ref="RefExitButton"
            v-bind="{ ...ExitButton, ...configObject.ExitButton }"
            v-if="configObject.ExitButton != undefined ? configObject.ExitButton.isVisible : false"
          />
        </el-col>
      </el-row>
    </fieldset>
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
import {
  GenericTextBox,
  GenericButton,
  GenericDropDown,
  GenericRadioButton,
  AmountNumericDecimal12Point2
} from '@teresol-v2/ui-components';

export default {
  name: 'MegaSet1005',
  components: {
    Form,
    GenericTextBox,
    GenericButton,
    GenericDropDown,
    GenericRadioButton,
    AmountNumericDecimal12Point2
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

      // Section 2: A/C Information
      AccountNoTextBox: { spanLabels: 8, spanInputs: 16 },
      AccountTitleTextBox: { spanLabels: 6, spanInputs: 18 },
      AccountCurrencyTextBox: { spanLabels: 8, spanInputs: 16 },

      // Section 3: GL & Limits
      AssetGlTextBox: { spanLabels: 7, spanInputs: 16},
      TotalLimitAmountTextBox: { spanLabels: 9, spanInputs: 15 },
      IncomeGlTextBox: { spanLabels: 7, spanInputs: 16 },
      LimitBalanceTextBox: { spanLabels: 9, spanInputs: 15 },

      // Section 4: Deal Details
      GrantDateTextBox: { spanLabels: 9, spanInputs: 5 },
      DealAmountTextBox: { spanLabels: 9, spanInputs: 15 },
      DocRefPart1TextBox: { spanLabels: 12, spanInputs: 12, mandatory: true, inputLength: 4, dataType: 'alphabetic' },
      DocRefPart2TextBox: { spanLabels: 0, spanInputs: 24, mandatory: true, inputLength: 4, dataType: 'numeric' },
      DocRefPart3TextBox: { spanLabels: 0, spanInputs: 24, mandatory: true, inputLength: 4, dataType: 'numeric' },
      RemarksTextBox: { spanLabels: 6, spanInputs: 18, mandatory: true, inputLength: 250, dataType: 'alphanumeric' },
      AccrualTextBox: { spanLabels: 6, spanInputs: 12 },

      // Section 5: Repayment & Markup
      RepaymentRadioButton: { spanInputs: 24 },
      TenorRadioButton: { spanInputs: 24 },
      NoOfDaysTextBox: { spanLabels: 11, spanInputs: 13, mandatory: true, inputLength: 3, dataType: 'numeric'},
      MaturityDateTextBox: { spanLabels: 9, spanInputs: 15 },
      BaseDropDown: { spanLabels: 3, spanInputs: 18 },
      BaseRateTextBox: { spanLabels: 8, spanInputs: 13, mandatory: true, inputLength: 5, dataType: 'decimal' },
      SpreadRateTextBox: { spanLabels: 11, spanInputs: 13, mandatory: true, inputLength: 5, dataType: 'decimal' },
      ApplicableRateTextBox: { spanLabels: 11, spanInputs: 13, mandatory: true, inputLength: 6, dataType: 'decimal' },
      // OdRateTextBox: { spanLabels: 11, spanInputs: 13 },

      // Section 6: Totals
      ProfitAmountTextBox: { spanLabels: 11, spanInputs: 13 },
      ReceivableAmountTextBox: { spanLabels: 11, spanInputs: 13 },

      // Section 7: Buttons
      BookButton: { spanInputs: 24, nativeType: 'button' },
      ModifyButton: { spanInputs: 24, nativeType: 'button' },
      CancelButton: { spanInputs: 24, nativeType: 'button' },
      BackButton: { spanInputs: 24, nativeType: 'button' },
      ExitButton: { spanInputs: 24, nativeType: 'button' }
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

.plain-fieldset,
.header-section {
  border: none;
  padding: 4px 0;
  margin-bottom: 6px;
}

.black-fieldset {
  border: 1px solid #000000;
  padding: 8px 12px;
  margin-bottom: 8px;
}

.black-fieldset legend {
  font-weight: 700;
  color: #000000;
  padding: 0 6px;
  width: auto;
}

.nested-fieldset {
  margin-top: 6px;
}

.bold-header {
  font-weight: 700;
  color: #000000;
}

.bold-label :deep(.el-form-item__label),
.bold-label :deep(label) {
  font-weight: 700 !important;
  color: #000000;
}

.bold-value :deep(.el-input__inner),
.bold-value :deep(input) {
  font-weight: 700 !important;
}

.slash-separator {
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  padding-bottom: 14px;
}
</style>