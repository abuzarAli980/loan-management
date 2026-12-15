// src/UseCase/_stubFactory.js
import { h } from "vue";
import {
  useUseCaseViewManager,
  defineUseCaseLoader,
} from "@teresol-v2/usecase-hoc/utils";
import helper from "@teresol-v2/usecase-hoc/helper";

export function createStubUseCase(hocName, displayTitle) {
  const PlaceholderScreen = {
    name: `${hocName}_Stub`,
    emits: ["ExitButton-onClick"],
    render() {
      return h(
        "div",
        { style: "min-height:100vh;background:#a0c8a8;padding:40px;font-family:Arial;" },
        [
          h("h2", `${displayTitle} (${hocName})`),
          h("p", "Stub active — mock FSM INIT succeeded. Replace this file with the real UseCase."),
          h(
            "button",
            {
              style: "padding:10px 20px;background:#009b83;color:#000;font-weight:bold;border:0;cursor:pointer;",
              onClick: () => this.$emit("ExitButton-onClick"),
            },
            "Exit to Menu"
          ),
        ]
      );
    },
  };

  function hocSetup(props) {
    const hocConfig = {
      fsmUrl: props.fsmUrl,
      batchRequired: false,
      activityCode: hocName,
      subActivityCode: "",
    };

    const views = [
      {
        name: "StubView",
        title: displayTitle,
        component: PlaceholderScreen,
        props: {},
        handlers: { "ExitButton-onClick": () => close(false) },
      },
    ];

    const { activateView, close, render } = useUseCaseViewManager(
      hocConfig,
      views,
      () => activateView("StubView"),
      (error, source) => helper.alert(error, `${source} - Error`)
    );

    return render;
  }

  return defineUseCaseLoader(hocName, hocSetup);
}