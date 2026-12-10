---
to: packages/megaset<%= number %>/src/stories/MegaSet<%= number %>.stories.js
---


// MegaSet<%= number %>.stories.js

import MegaSet<%= number %> from "../MegaSet/MegaSet<%= number %>.vue";
import { ref } from "vue";
import { action } from "@storybook/addon-actions";

export default {
  /* 👇 The title prop is optional.
   * See https://storybook.js.org/docs/vue/configure/overview#configure-story-loading
   * to learn how to generate automatic titles
   */
  title: "MegaSet<%= number %>",
  component: MegaSet<%= number %>,
};

const configurationObject = {
  
};

const Template = (args) => ({
  components: { MegaSet<%= number %> },
  setup() {
    return { args };
  },
  template: `<MegaSet<%= number %> v-bind="args" 
    @NameTextBox-onBlur="NameTextBox-onBlur" 
    @AddressTextBox-onBlur="AddressTextBox-onBlur"
    />`,
  methods: {
    "NameTextBox-onBlur": action("NameTextBox-onBlur"),
    "AddressTextBox-onBlur": action("AddressTextBox-onBlur"),
  },
});

export const Primary = Template.bind({});
Primary.args = { configObj: configurationObject };
