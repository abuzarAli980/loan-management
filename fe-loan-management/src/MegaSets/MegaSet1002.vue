<template>
  <div class="app-shell" ref="screenRef">
    <section class="app-main">
      <header class="title-bar">
        <span>{{ configObj.screenTitle || 'Main Menu' }}</span>
        <span>{{ configObj.versionText || '' }}</span>
      </header>

      <div class="work-area">
        <h1 class="system-heading">{{ configObj.systemTitle || 'BANKING SYSTEM' }}</h1>

        <!-- Main menu -->
        <nav class="menu-list" aria-label="Main Menu">
          <template v-for="menu in menus" :key="menu.key">
            <button
              v-if="configObject[menu.key].isVisible"
              type="button"
              class="menu-btn"
              :class="{ 'is-hover': hoverMenu === menu.key }"
              :name="menu.key"
              :disabled="configObject[menu.key].isDisabled"
              @click="selectMenu(menu.key)"
              @mouseenter="hoverMenu = menu.key"
              @mouseleave="hoverMenu = null"
            >
              {{ configObject[menu.key].label }}
            </button>
          </template>
        </nav>

        <div class="bottom-actions">
          <div class="signoff-tile">
            <GenericButton
              v-if="configObject.SignoffButton.isVisible"
              name="SignoffButton"
              ref="RefSignoffButton"
              v-bind="{ ...SignoffButton, ...configObject.SignoffButton }"
              @GenericButton-onClick="$emit('SignoffButton-onClick')"
            />
          </div>
        </div>
      </div>

      <footer class="status-bar">
        <span class="status-date">{{ configObj.statusDate }}</span>
        <span class="status-user">{{ configObj.statusUser }}</span>
        <span class="status-hint">{{ configObj.statusHint || 'Press SPACE BAR to proceed ...' }}</span>
      </footer>
    </section>
  </div>
</template>

<script>
import { reactive, ref } from 'vue';
import { GenericButton } from '@teresol-v2/ui-components';

export default {
  name: 'MegaSet1002',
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
    'SetDateButton-onClick',
    'CreditManagementButton-onClick',
    'ReportsButton-onClick',
    'SignoffButton-onClick'
  ],
  setup(props, { emit }) {
    const cp = props.configObj.componentProps || {};

    // Safe defaults, overridden by whatever the host passes in componentProps
    const configObject = reactive({
      SetDateButton: { isVisible: true, isDisabled: false, label: 'Set Date', ...cp.SetDateButton },
      CreditManagementButton: { isVisible: true, isDisabled: false, label: 'Credit Management', ...cp.CreditManagementButton },
      ReportsButton: { isVisible: true, isDisabled: false, label: 'Reports', ...cp.ReportsButton },
      SignoffButton: { isVisible: true, isDisabled: false, label: 'Signoff', ...cp.SignoffButton }
    });

    const menus = [
      { key: 'SetDateButton' },
      { key: 'CreditManagementButton' },
      { key: 'ReportsButton' }
    ];

    const hoverMenu = ref(null);
    const screenRef = ref(null);

    const selectMenu = (key) => {
      emit(`${key}-onClick`);
    };

    return {
      configObject,
      menus,
      hoverMenu,
      screenRef,
      selectMenu,
      SignoffButton: {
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
  --menu-hover: #008f78;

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

.status-date,
.status-user {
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
  margin: 40px 0 36px;
  text-align: center;
  font-size: 1.6rem;
}

/* ---------- Main menu ---------- */
.menu-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 36%;
  min-width: 240px;
  max-width: 420px;
  margin: 0 auto;
}

/* Native <button>; `all: unset` wipes any global button / Element Plus styling */
.menu-btn {
  all: unset;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  width: 100%;
  height: 77px;
  background: var(--menu-green);
  color: #000;
  font: bold 14px Arial, Helvetica, sans-serif;
  text-align: center;
  cursor: pointer;
  border: 0;
}

.menu-btn.is-hover {
  background: var(--menu-hover) !important;
  color: #000 !important;
}

.menu-btn:disabled {
  cursor: not-allowed;
  opacity: 0.55;
}

/* ---------- Signoff button ---------- */
.bottom-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: auto;
  padding-top: 24px;
}

.signoff-tile {
  width: 132px;
}

.signoff-tile :deep(.el-row),
.signoff-tile :deep(.el-col) {
  width: 100%;
  margin: 0;
  padding: 0;
}

.signoff-tile :deep(button),
.signoff-tile :deep(button:is(:hover, :focus, :focus-visible, :active)) {
  width: 100%;
  min-height: 60px;
  border: 0 !important;
  border-radius: 0;
  outline: none !important;
  box-shadow: none !important;
}

.signoff-tile :deep(button:not(:disabled)) {
  background-color: var(--menu-green) !important;
  color: #000 !important;
}

.signoff-tile :deep(button:not(:disabled):hover) {
  background-color: var(--menu-hover) !important;
}

@media (max-width: 820px) {
  .menu-list {
    width: 70%;
    min-width: 200px;
  }

  .system-heading {
    font-size: clamp(1.15rem, 4.2vw, 1.6rem);
  }
}
</style>