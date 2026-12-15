import { nextTick, ref } from "vue";
import {
  FsmAjax,
  useUseCaseViewManager,
  defineUseCaseComponent,
  defineUseCaseLoader,
} from "@teresol-v2/usecase-hoc/utils";

import helper from "@teresol-v2/usecase-hoc/helper";

import MegaSet197 from "@teresol-v2/mega-set197";
import MegaSet223 from "@teresol-v2/mega-set223";
import MegaSet198 from "@teresol-v2/mega-set198";

const {
  formatCurrency,
  formatQuantity,
  isEmpty,
} = require("../../utilities/machineUtils.js");

// UseCase HOC Name
const hocName = "BO_SP_CREX_RT_UC3_RT1_INQ";

FsmAjax.prototype.postBtn = function (data) {
  return this.post(data.transition.toString(), data.data);
};

FsmAjax.prototype.MS197ExitButton = function () {
  return this.post("MS197_EXIT_BTN");
};

FsmAjax.prototype.MS198ExitButton = function () {
  return this.post("MS198_EXIT_BTN");
};

FsmAjax.prototype.MS223ExitButton = function () {
  return this.post("MS223_EXIT_BTN");
};

function hocSetup(props, { attrs, slots, emit, expose }) {
  // UseCase Config
  const hocConfig = {
    fsmUrl: props.fsmUrl,
    batchRequired: false,
    activityCode: "BCYEXG1I",
    subActivityCode: "",
  };
  // FSM AJAX helper
  const fsm = new FsmAjax(hocConfig);
  const hocProxy = {
    helper,
    fsm,
    activateView(view) {
      activateView(view);
    },
    close() {
      close();
    },
  };

  const header = FsmAjax.header;

  const ms197 = {
    currencyDefaultValue: ref("ALL"),
    currencyDataList: [],
    selectionRdBtnValue: ref("latest"),

    getCurrency(data) {
      let AllCurrency;
      if (data.Currency != undefined && data.Currency != "") {
        let currency = data.Currency.map((item) => {
          return {
            value: item.currencyName + "-" + item.currencyCode,
            option: item.currencyName + "-" + item.currencyCode,
          };
        });
        AllCurrency = [
          { value: "ALL", option: "ALL" },
          ...currency,
        ];
      } else {
        AllCurrency = [
          { value: "ALL", option: "ALL" }, ,
        ];
      }
      megaSet197Config.value.componentProps.CurrencyDropDown.list = AllCurrency;
    },

    async MS197_OK_BUTTON() {
      let curr;
      if (ms197.currencyDefaultValue.value == "ALL") {
        curr = "ALL";
      }
      else {
        curr = ms197.currencyDefaultValue.value.split("-")[1];
      }
      let selRdBtn = ms197.selectionRdBtnValue.value;
      try {
        var payloadset = {
          transition: "MS197_OK_BTN",
          data: { curr, selRdBtn },
        };
        let response = await fsm.postBtn(payloadset);
        console.log("Response", response);
        if (ms197.selectionRdBtnValue.value == "date") {
          if (isEmpty(response)) {
            megaSet198Config.value.componentProps.CurrencyDropDown.defaultValue = "ALL"
          }
          else {
            megaSet198Config.value.componentProps.CurrencyDropDown.defaultValue = response.specificCurrency;
          }
          await activateView("MegaSet198");
          activeView.value.$ref.$refs.RefDateTextBox.$refs.DateDdMmYyyy.ref.focus();
        }
        else {
          ms223.setGridData(response);
          megaSet223Config.value.componentProps.CriteriaTextBox.CriteriaTextBoxValue = response.SelectionRadio;
          await activateView("MegaSet223");
          activeView.value.$ref.$refs.RefBackButton.$refs.GenericButton.ref.focus();
        }

      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          console.log("FSM Error", error);
          helper.alert("Record does not exist");
        } else {
          helper.alert(error, "Error");
        }
      }
    },

    async MS197_EXIT_BUTTON(val) {
      try {
        await fsm.MS197ExitButton();
        close(false);
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          console.log("FSM Error", error);
          helper.alert(error, "Message");
        } else {
          helper.alert(error, "Error");
        }
      }
    },

    MS197_CURR_DROPDOWN_CHANGE(val) {
      ms197.currencyDefaultValue.value = val;
      console.log("Curr Change", ms197.currencyDefaultValue.value);
    },

    MS197_SELECTION_RADIOBTN_CHANGE(val) {
      ms197.selectionRdBtnValue.value = val;
      console.log("Selection Change", ms197.selectionRdBtnValue.value);
    },

    // MS197_SELECTION_RADIOBTN_CLICK(val) {
    //   ms197.selectionRdBtnValue.value = val;
    //   console.log("Selection Click", ms197.selectionRdBtnValue.value);
    // },

  };

  const ms223 = {
    critertiaDefaultValue: ref(""),
    totalPages: ref("1"),
    currPage: ref("1"),
    paginationVisibilty: ref(true),

    setGridData(response) {
      if (response.totalPages == null) {
        megaSet223Config.value.componentProps.PaginationComponent.isVisible = false;
      }
      else {
        megaSet223Config.value.componentProps.PaginationComponent.isVisible = true;
      }
      if (!isEmpty(response.totalPages)) {
        ms223.totalPages.value = response.totalPages ?? 0;
        ms223.currPage.value = response.pageno == 0 ? 1 : response.pageno;
      }
      else {
        ms223.totalPages.value = 0;
        ms223.currPage.value = 0;
      }
      if (response.tableData?.length) {
        let newData = [];
        for (const obj of response.tableData) {
          let object = {
            code: padStr(obj.currencyCode, 3),
            CurrencyDeccription: ms197.currencyDefaultValue.value.split("-")[0],
            date: formatDate(obj.res_currencyPostDateD, "YYYY-MM-DD", "DD/MM/YYYY"),
            Buying: formatRate(obj.spotBuyRate),
            Selling: formatRate(obj.spotSelRate),
            Time: obj.transectionTime,
            Fwd7Day: formatRate(obj.res_fwd7Day),
            Fwd1Mth: formatRate(obj.res_fwd1Mth),
            Fwd2Mth: formatRate(obj.res_fwd2Mth),
            Fwd3Mth: formatRate(obj.res_fwd3Mth),
            Fwd4Mth: formatRate(obj.res_fwd4Mth),
            Fwd5Mth: formatRate(obj.res_fwd5Mth),
            Fwd6Mth: formatRate(obj.res_fwd6Mth),
            Fwd1Yer: formatRate(obj.res_fwd1Yer),
          };

          newData.push(object);
        }
        megaSet223Config.value.componentProps.GenericTable.tableData = newData;

        helper.adjustTableCols(
          megaSet223Config.value.componentProps,
          "GenericTable",
          ""
        )
      }
      else {
        megaSet223Config.value.componentProps.GenericTable.tableData = [];

        helper.adjustTableCols(
          megaSet223Config.value.componentProps,
          "GenericTable",
          ""
        )
      }
    },
    async MS223_BACK_BUTTON() {
      try{
        await fsm.postBtn({ transition: "MS223_BACK_BTN", data: {}});
        if (ms197.selectionRdBtnValue.value == "date") {
          activateView("MegaSet198");
        }
        else {
          activateView("MegaSet197");
        }
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          console.log("FSM Error", error);
          helper.alert(error, "Message");
        } else {
          helper.alert(error, "Error");
        }
      }
    },




    async MS223_EXIT_BUTTON() {
      try {
        await fsm.MS223ExitButton();
        close(false);
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          console.log("FSM Error", error);
          helper.alert(error, "Message");
        } else {
          helper.alert(error, "Error");
        }
      }
    },

    async onPagination(val) {
      let paginatedValue = val;
      try {
        var payloadset = {
          transition: "MS223_PAGINATION_BTN",
          data: { paginatedValue },
        };
        let response = await fsm.postBtn(payloadset);
        megaSet223Config.value.componentProps.GenericTable.tableData = [];
        ms223.setGridData(response);
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          console.log("FSM Error", error);
          helper.alert(error, "Message");
        } else {
          helper.alert(error, "Error");
        }
      }
    },
  }

  const ms198 = {
    dateTxtBoxValue: ref(""),
    okBtnIsDisable: ref(true),

    MS198_DATE_TXTBOX_CHANGE(val) {
      ms198.dateTxtBoxValue.value = val;
      ms198.okBtnIsDisable.value = false;
    },

    dateValidation(date) {
      if (date.split("-")[2] > 31 || date.split("-")[0] < 1) {
        helper.alert("Invalid Day");
        ms198.dateTxtBoxValue.value = "";
        ms198.okBtnIsDisable.value = true;
        return false;
      }
      if (date.split("-")[1] > 12 || date.split("-")[1] < 1) {
        helper.alert("Invalid Month");
        ms198.dateTxtBoxValue.value = "";
        ms198.okBtnIsDisable.value = true;
        return false;
      }
      if (date.split("-")[0] < 2001) {
        helper.alert("Invalid Year");
        ms198.dateTxtBoxValue.value = "";
        ms198.okBtnIsDisable.value = true;
        return false;
      }
      return true;
    },

    async MS198_OK_BUTTON() {
      let date = formatDate(ms198.dateTxtBoxValue.value, "DD/MM/YYYY", "YYYY-MM-DD");
      let dateValidation = ms198.dateValidation(date);
      if (!dateValidation) {
        return;
      }
      try {
        var payloadset = {
          transition: "MS198_OK_BTN",
          data: { date },
        };
        let response = await fsm.postBtn(payloadset);
        console.log("Response", response);
        ms223.setGridData(response);
        megaSet223Config.value.componentProps.CriteriaTextBox.CriteriaTextBoxValue = response.SelectionRadio;
        await activateView("MegaSet223");
        activeView.value.$ref.$refs.RefBackButton.$refs.GenericButton.ref.focus();
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          console.log("FSM Error", error);
          helper.alert("Record does not exist");
        } else {
          helper.alert(error, "Error");
        }
      }
    },

    async MS198_BACK_BUTTON() {
      try {
        await fsm.postBtn({ transition: "MS198_BACK_BTN", data: {} });
        activateView("MegaSet197")
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          console.log("FSM Error", error);
          helper.alert(error, "Message");
        } else {
          helper.alert(error, "Error");
        }
      }
    },

    async MS198_EXIT_BUTTON() {
      try {
        await fsm.MS198ExitButton();
        close(false);
      } catch (error) {
        if (FsmAjax.isFsmError(error)) {
          console.log("FSM Error", error);
          helper.alert(error, "Message");
        } else {
          helper.alert(error, "Error");
        }
      }
    },

  };

  const megaSet197Config = ref({
    screenTitle: "Back Office - Inquiry Exchange Rates 1",
    componentProps: {
      CurrencyDropDown: {
        dropDownLabel: ref("Currency"),
        defaultValue: ms197.currencyDefaultValue,
        isDisabled: ref(false),
        isVisible: ref(true),
        list: [
          {
            value: "ALL",
            option: "ALL",
          },
          {
            value: "HALF",
            option: "HALF",
          },
        ],
        backgroundColor: ref("white"),
      },
      SelectionRadioButton: {
        isDisabled: ref(false),
        isVisible: ref(true),
        radioValue: ms197.selectionRdBtnValue,
        radioLabel: ref(""),
        radioGroup: [
          {
            value: "latest",
            label: "Latest",
            isDisabled: false,
          },
          {
            value: "date",
            label: "Date",
            isDisabled: false,
          },
          {
            value: "all date",
            label: "All Date",
            isDisabled: false,
          },
        ],
      },
      OKButton: {
        isDisabled: ref(false),
        colorinput: ref("black"),
        colorLabel: ref("black"),
        label: ref("OK"),
        isVisible: ref(true),
      },
      ExitButton: {
        isDisabled: ref(false),
        colorinput: ref("black"),
        colorLabel: ref("black"),
        label: ref("Exit"),
        isVisible: ref(true),
      },
    },
  });

  const megaSet223Config = ref({
    screenTitle: "Back Office - Inquiry - Currency Exchange Rates 1",
    componentProps: {
      CriteriaTextBox: {
        backgroundColor: 'white',
        label: "Criteria",
        CriteriaTextBoxValue: ms223.critertiaDefaultValue,
        inputLength: ref(12),
        isDisabled: false,
        isVisible: true,
      },
      GenericTable: {
        isVisible: true,
        label: '',
        tableWidth: 100,
        tableHeight: '300px',
        tableColumns: [
          {
            prop: "code",
            label: "Code",
            align: "left",
            columnsWidth: "50",


          },
          {
            prop: "CurrencyDeccription",
            label: "Currency Description",
            align: "left",
            columnsWidth: "100",


          },
          {
            prop: "date",
            label: "Date",
            align: "left",
            columnsWidth: "50%",


          },
          {
            prop: "Buying",
            label: "Buying",
            align: "right",
            columnsWidth: "100%",

          },
          {
            prop: "Selling",
            label: "Selling",
            align: "right",
            columnsWidth: "100%",


          },
          {
            prop: "Time",
            label: "Time",
            align: "left",
            columnsWidth: "100%",


          },
          {
            prop: "Fwd7Day",
            label: "Fwd_7Day",
            align: "right",
            columnsWidth: "100%",


          },
          {
            prop: "Fwd1Mth",
            label: "Fwd_1Mth",
            align: "right",
            columnsWidth: "100%",


          },
          {
            prop: "Fwd2Mth",
            label: "Fwd_2Mth",
            align: "right",
            columnsWidth: "100%",


          },
          {
            prop: "Fwd3Mth",
            label: "Fwd_3Mth",
            align: "right",
            columnsWidth: "100%",


          },
          {
            prop: "Fwd4Mth",
            label: "Fwd_4Mth",
            align: "right",
            columnsWidth: "100%",


          },
          {
            prop: "Fwd5Mth",
            label: "Fwd_5Mth",
            align: "right",
            columnsWidth: "100%",


          },
          {
            prop: "Fwd6Mth",
            label: "Fwd_6Mth",
            align: "right",
            columnsWidth: "100%",


          },
          {
            prop: "Fwd1Yer",
            label: "Fwd_1Yer",
            align: "right",
            columnsWidth: "100%",


          },

        ],
        tableData: [
          {
            code: "ERU",
            CurrencyDeccription: "0.00",
            date: "05/08/2023",
            Buying: "0.00",
            Selling: "-16,400.00",
            Time: "17:23:35",
            Fwd7Day: "0.00",
            Fwd1Mth: "0.00",
            Fwd2Mth: "-1,770,000000.00",
            Fwd3Mth: "0.00",
            Fwd4Mth: "-1,770,000000.00",
            Fwd5Mth: "121232",
            Fwd6Mth: "2423423",
            Fwd1Yer: "121232321",
          },
        ]
      },

      PaginationComponent: {
        totalPages: ms223.totalPages,
        currPage: ms223.currPage,
        isDisabled: false,
        isVisible: true,
        // currentPage: 1
      },


      ExitButton: {
        label: "Exit",
        backgroundColor: "white",
        isDisabled: false,
        isVisible: true,
      },


      BackButton: {
        label: "Back",
        backgroundColor: "white",
        isDisabled: false,
        isVisible: true,
      },

    },
  });

  const megaSet198Config = ref({
    screenTitle: "Back Office - Inquiry Exchange Rates 1",
    componentProps: {
      BackButton: {
        isDisable: ref(false),
        isVisible: ref(true),
        label: "Back"
      },
      ExitButton: {
        isDisable: ref(false),
        isVisible: ref(true),
        label: "Exit"
      },
      OkButton: {
        isDisabled: ms198.okBtnIsDisable,
        isVisible: ref(true),
        label: "Ok"
      },
      CurrencyDropDown: {
        isDisabled: true,
        defaultValue: ms197.currencyDefaultValue,
        isVisible: true,
        list: [
          {
            value: "ALL",
            option: "ALL",
          },
        ],
      },
      DateTextBox: {
        isDisable: ref(true),
        isVisible: ref(true),
        backgroundColor: "white",
        values: ms198.dateTxtBoxValue,
        inputLength: ref(8)
      },

      Section1: {
        isVisible: ref(true),
      },
      Section2: {
        isVisible: ref(true),
      },
      Section3: {
        isVisible: ref(true),
      },
    },
  });

  const MegaSet197Handlers = {
    "OKButton-onClick": (val) => ms197.MS197_OK_BUTTON(val),

    "ExitButton-onClick": (val) => ms197.MS197_EXIT_BUTTON(val),

    "CurrencyDropDown-onChange": (val) => ms197.MS197_CURR_DROPDOWN_CHANGE(val),

    "SelectionRadioButton-onChange": (val) => ms197.MS197_SELECTION_RADIOBTN_CHANGE(val),

    // "SelectionRadioButton-onClick": (val) => ms197.MS197_SELECTION_RADIOBTN_CLICK(val),
  };

  const MegaSet223Handlers = {
    "BackButton-onClick": () => ms223.MS223_BACK_BUTTON(),

    "ExitButton-onClick": () => ms223.MS223_EXIT_BUTTON(),

    "onPagination-currentPage": (val) => ms223.onPagination(val),
  };

  const MegaSet198Handlers = {
    "DateTextBox-onChange": (val) => ms198.MS198_DATE_TXTBOX_CHANGE(val),
    "OkButton-onClick": () => ms198.MS198_OK_BUTTON(),
    "BackButton-onClick": () => ms198.MS198_BACK_BUTTON(),
    "ExitButton-onClick": () => ms198.MS198_EXIT_BUTTON(),
  };
  // UseCase Views
  const views = [
    {
      name: "MegaSet197",
      title: megaSet197Config.value.screenTitle,
      component: MegaSet197,
      props: { configObj: megaSet197Config },
      handlers: MegaSet197Handlers,
    },
    {
      name: "MegaSet223",
      title: megaSet223Config.value.screenTitle,
      component: MegaSet223,
      props: { configObj: megaSet223Config },
      handlers: MegaSet223Handlers,
    },
    {
      name: "MegaSet198",
      title: megaSet198Config.value.screenTitle,
      component: MegaSet198,
      props: { configObj: megaSet198Config },
      handlers: MegaSet198Handlers,
    }
  ];
  // UseCase View Manager
  const { activateView, reinitialize, close, render, activeView, $refs } =
    useUseCaseViewManager(hocConfig, views, onInitialized, onError);

  // On UseCase Initialized
  function onInitialized(data) {
    ms197.getCurrency(data);
    activateView("MegaSet197");
  }

  // On UseCase (Initialize / Dispose) Error
  function onError(error, source) {
    helper.alert(error, `${source} - Error`);
  }
  // Return render function
  return render;
}

export const padStr = (str, size) => {
  if (str !== null && str !== undefined) {
    while (str.toString().length < size) {
      str = "0" + str;
    }
  }
  return str;
};

let dated = new Date();
var defaultDateFormat = "DD/MM/YYYY";

function formatDate(date, currentDateFormat, newFormat) {
  if (!date) return;

  const parts = date.split(/[-/]/); // Supports "-" or "/" as delimiters
  let day, month, year;

  switch (currentDateFormat) {
    case "DD/MM/YYYY":
      [day, month, year] = parts;
      break;
    case "MM/DD/YYYY":
      [month, day, year] = parts;
      break;
    case "YYYY/MM/DD":
    case "YYYY-MM-DD":
      [year, month, day] = parts;
      break;
    default:
      throw new Error("Invalid date format");
  }

  day = parseInt(day, 10);
  month = parseInt(month, 10);
  year = parseInt(year, 10);

  const formattedDate = newFormat
    .replace("DD", day.toString().padStart(2, "0"))
    .replace("MM", month.toString().padStart(2, "0"))
    .replace("YYYY", year.toString());

  return formattedDate;
}

function formatRate(value) {
  return value != null && value !== ""
    ? parseFloat(value).toLocaleString("en-US", {
      minimumFractionDigits: 5,
      maximumFractionDigits: 5,
    })
    : "";
}


const UseCaseLoader = defineUseCaseLoader(hocName, hocSetup);
export default UseCaseLoader;
