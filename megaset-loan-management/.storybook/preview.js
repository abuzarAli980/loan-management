// import ElementPlus from 'element-plus';
// import { VueMaskDirective } from 'v-mask';
// const vMaskV2 = VueMaskDirective;
// const vMaskV3 = {
//     beforeMount: vMaskV2.bind,
//     updated: vMaskV2.componentUpdated,
//     unmounted: vMaskV2.unbind
// }; 
// storybookApp.use(ElementPlus);
// storybookApp.directive('mask', vMaskV3)
// export const parameters = {
//   actions: { argTypesRegex: "^on[A-Z].*" },
//   controls: {
//     matchers: {
//       color: /(background|color)$/i,
//       date: /Date$/,
//     },
//   },
// }
import { app } from '@storybook/vue3'; //I use Vue3
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import Maska from "maska";
import PrimeVue from 'primevue/config';
import 'primevue/resources/themes/saga-blue/theme.css'
import 'primevue/resources/primevue.min.css'
import 'primeicons/primeicons.css'
import '/node_modules/primeflex/primeflex.css'
import './style.css'

// To register individual components where they are used (serve.vue) instead of using the
// library as a whole, comment/remove this import and it's corresponding "app.use" call
import { VueMaskDirective } from 'v-mask';
const vMaskV2 = VueMaskDirective;
const vMaskV3 = {
    beforeMount: vMaskV2.bind,
    updated: vMaskV2.componentUpdated,
    unmounted: vMaskV2.unbind
}; 

app.use(ElementPlus);
app.use(Maska);
app.directive('mask', vMaskV3);
app.use(PrimeVue);

export const parameters = {
  actions: { argTypesRegex: "^on[A-Z].*" },
  controls: {
    matchers: {
      color: /(background|color)$/i,
      date: /Date$/,
    },
  },
}
