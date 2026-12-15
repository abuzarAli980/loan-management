<template>
  <div class="app-shell" ref="screenRef">
    <section class="app-main">
      <header class="title-bar">
        <span>{{ configObj.screenTitle || 'Credit Management' }}</span>
        <span>{{ configObj.versionText || '' }}</span>
      </header>

      <div class="work-area">
        <h1 class="system-heading">{{ configObj.systemTitle || 'BANKING SYSTEM' }}</h1>
        <h2 class="screen-heading">{{ configObj.screenHeading || 'CREDIT MANAGEMENT' }}</h2>

        <!-- Main menu -->
        <nav class="menu-list" ref="menuListRef" aria-label="Credit Management menu">
          <div
            v-for="menu in menus"
            :key="menu.key"
            class="menu-item"
            :class="{ 'is-active': activeMenu === menu.key }"
          >
            <button
              v-if="configObject[menu.key].isVisible"
              type="button"
              class="menu-btn"
              :class="{ 'is-hover': hoverMenu === menu.key }"
              :name="menu.key"
              :disabled="configObject[menu.key].isDisabled"
              @click="toggleMenu(menu.key)"
              @mouseenter="hoverMenu = menu.key"
              @mouseleave="hoverMenu = null"
            >
              {{ configObject[menu.key].label }}
            </button>

            <!-- Small popup menu -->
            <ul class="submenu" v-if="activeMenu === menu.key">
              <li v-for="option in menu.options" :key="option">
                <button
                  type="button"
                  class="submenu-btn"
                  :class="{ 'is-hover': hoverOption === menu.key + option, 'option-active': activeOption === option }"
                  :name="menu.key + '-' + option"
                  @click="selectOption(menu.key, option)"
                  @mouseenter="hoverOption = menu.key + option"
                  @mouseleave="hoverOption = null"
                >
                  {{ option }}
                </button>
              </li>
            </ul>
          </div>
        </nav>

        <div class="bottom-actions">
          <div class="back-tile">
            <GenericButton
              v-if="configObject.BackButton.isVisible"
              name="BackButton"
              ref="RefBackButton"
              v-bind="{ ...BackButton, ...configObject.BackButton }"
              @GenericButton-onClick="$emit('BackButton-onClick')"
            />
          </div>
        </div>
      </div>

      <footer class="status-bar">
        <span class="status-date">{{ configObj.statusDate }}</span>
        <span>{{ configObj.statusUser }}</span>
        <span class="status-hint">{{ configObj.statusHint || 'Press SPACE BAR to proceed ...' }}</span>
      </footer>
    </section>
  </div>
</template>

<script>
import { reactive, ref, onMounted, onBeforeUnmount } from 'vue';
import { GenericButton } from '@teresol-v2/ui-components';

const DEFAULT_OPTIONS = ['Book', 'Modify', 'Cancel', 'Inquiry'];

export default {
  name: 'MegaSet1003',
  components: {
    GenericButton
  },
  props: {
    configObj: {
      type: Object,
      default: () => ({})
    }
  },
  emits: [
    'LimitsButton-onClick',
    'AssignMaintainButton-onClick',
    'LoansButton-onClick',
    'AuthorizationButton-onClick',
    'MenuOption-onClick',
    'BackButton-onClick'
  ],
  setup(props, { emit }) {
    const cp = props.configObj.componentProps || {};

    // Safe defaults, overridden by whatever the host passes in componentProps
    const configObject = reactive({
      LimitsButton: { isVisible: true, isDisabled: false, label: 'Limits', ...cp.LimitsButton },
      LoansButton: { isVisible: true, isDisabled: false, label: 'Loans', ...cp.LoansButton },
      AuthorizationButton: { isVisible: true, isDisabled: false, label: 'Authorization', ...cp.AuthorizationButton },
      BackButton: { isVisible: true, isDisabled: false, label: 'Back', ...cp.BackButton }
    });

    const options = props.configObj.menuOptions || DEFAULT_OPTIONS;
    const loanOptions = options.filter((option) => option.toLowerCase() !== 'recovery');
    const authorizationOptions = options.filter(
      (option) => !['limit', 'limits', 'recovery', 'inquiry'].includes(option.toLowerCase())
    );

    const menus = [
      { key: 'LimitsButton', name: 'Limits', options: ['Assign / Maintain'] },
      { key: 'LoansButton', name: 'Loans', options: loanOptions },
      { key: 'AuthorizationButton', name: 'Authorization', options: authorizationOptions }
    ];

    const activeMenu = ref(null);
    const activeOption = ref(null); // nothing selected initially
    const hoverMenu = ref(null);
    const hoverOption = ref(null);
    const screenRef = ref(null);
    const menuListRef = ref(null);

    const toggleMenu = (key) => {
      if (activeMenu.value === key) {
        activeMenu.value = null;
        activeOption.value = null;
        hoverOption.value = null;
        return;
      }
      activeMenu.value = key;
      activeOption.value = null;
      hoverOption.value = null;
      emit(`${key}-onClick`);
    };

    const selectOption = (key, option) => {
      activeOption.value = option;
      if (key === 'LimitsButton') {
        emit('AssignMaintainButton-onClick');
      } else {
        emit('MenuOption-onClick', {
          menu: menus.find((m) => m.key === key).name,
          option
        });
      }
    };

    // Close the popup when clicking anywhere outside the menu
    const handleOutsideClick = (event) => {
      if (menuListRef.value && !menuListRef.value.contains(event.target)) {
        activeMenu.value = null;
        activeOption.value = null;
      }
    };

    onMounted(() => document.addEventListener('click', handleOutsideClick));
    onBeforeUnmount(() => document.removeEventListener('click', handleOutsideClick));

    return {
      configObject,
      menus,
      activeMenu,
      activeOption,
      hoverMenu,
      hoverOption,
      screenRef,
      menuListRef,
      toggleMenu,
      selectOption,
      BackButton: {
        spanInputs: 24,
        nativeType: 'button',
        backgroundColor: '#009b83',
        labelColor: '#000000',
        labelFontWeight: 'bold'
      }
    };
  }
};
</script>

<style scoped>
.app-shell {
  --menu-green: #009b83;
  --popup-green: #00b99a;
  --hover-green: #2d6a12;
  --hover-text: #f4f0c0;
  --menu-hover: #008578;      /* slightly darker main button on hover */
  --active-border: #dcdcdc;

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
  background: var(--menu-green);
  font-size: 0.75rem;
  font-weight: 700;
}

.title-bar {
  justify-content: space-between;
}

.status-date {
  min-width: 30%;
}

.status-hint {
  margin-inline-start: auto;
}

.work-area {
  position: relative;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  width: min(100%, 90rem);
  margin-inline: auto;
  padding: 12px clamp(16px, 2vw, 28px) 24px;
}

.system-heading {
  margin: 0 0 14px;
  font-size: 1.6rem;
}

.screen-heading {
  margin: 0 0 14px;
  font-size: 1.15rem;
}

/* ---------- Main menu ---------- */
.menu-list {
  width: 28%;
  min-width: 240px;
  max-width: 420px;
  margin: 90px auto 0;
}

.menu-item {
  position: relative;
  margin-bottom: 4px;
}

/* All menu buttons are native <button>s; `all: unset` wipes any global
   button / Element Plus styling so only the rules below apply. */
.menu-btn,
.submenu-btn {
  all: unset;
  display: block;
  box-sizing: border-box;
  width: 100%;
  cursor: pointer;
  text-align: center;
}

/* Main buttons: flat, NO border until clicked (2px reserved so nothing jumps) */
.menu-btn {
  height: 40px;
  line-height: 36px;
  background: var(--menu-green);
  color: #000;
  font: bold 14px/36px Arial, Helvetica, sans-serif;
  border: 2px solid transparent;
}

/* Hover = slightly darker teal */
.menu-btn.is-hover {
  background: var(--menu-hover) !important;
  color: #000 !important;
}

/* Border only on the clicked / open button */
.menu-item.is-active .menu-btn {
  border-color: var(--active-border) !important;
}

/* ---------- Small popup menu ---------- */
.submenu {
  position: absolute;
  top: 0;
  left: calc(100% - 22px);
  z-index: 100;
  width: 140px;
  margin: 0;
  padding: 2px;
  list-style: none;
  box-sizing: border-box;
  background: var(--popup-green);
  border: 0;
}

.submenu li {
  margin: 0;
  padding: 0;
}

.submenu-btn {
  height: 22px;
  padding: 0 6px;
  background: transparent;
  color: #000;
  font: bold 12px/18px Arial, Helvetica, sans-serif;
  text-align: left;
  border: 0;
}

/* Hover / clicked = dark green */
.submenu-btn.is-hover,
.submenu-btn.option-active {
  background: var(--hover-green) !important;
  color: var(--hover-text) !important;
}

/* ---------- Back button ---------- */
.bottom-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: auto; /* pushes Back to the bottom of the work area */
  padding-top: 24px;
}

.back-tile {
  width: 132px;
}

.back-tile :deep(.el-row),
.back-tile :deep(.el-col) {
  width: 100%;
  margin: 0;
  padding: 0;
}

.back-tile :deep(button),
.back-tile :deep(button:is(:hover, :focus, :focus-visible, :active)) {
  width: 100%;
  min-height: 60px;
  border: 0 !important;
  border-radius: 0;
  outline: none !important;
  box-shadow: none !important;
}

.back-tile :deep(button:not(:disabled)) {
  background-color: var(--menu-green) !important;
  color: #000 !important;
}

.back-tile :deep(button:not(:disabled):hover) {
  background-color: var(--menu-hover) !important;
}

@media (max-width: 820px) {
  .menu-list {
    width: 65%;
    min-width: 200px;
  }

  .submenu {
    width: 130px;
  }

  .system-heading {
    font-size: clamp(1.15rem, 4.2vw, 1.6rem);
  }
}
</style>


