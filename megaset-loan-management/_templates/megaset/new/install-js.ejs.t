---
to: packages/megaset<%= number %>/src/install.js
---

import MegaSet<%= number %> from './MegaSet/MegaSet<%= number %>.vue'

function install(Vue) {
	if (install.installed) return;
	install.installed = true;

	Vue.component("MegaSet<%= number %>",MegaSet<%= number %>);
}

const plugin = {
	install,
};

let GlobalVue = null;
if (typeof window !== "undefined") {
	GlobalVue = window.Vue;
} else if (typeof global !== "undefined") {
	GlobalVue = global.vue;
}
if (GlobalVue) {
	GlobalVue.use(plugin);
}

MegaSet<%= number %>.install = install;

export default MegaSet<%= number %>;