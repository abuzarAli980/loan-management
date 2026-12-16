const path = require("path");
const { defineConfig } = require("@vue/cli-service");
const webpack = require("webpack");

const useMockAuth = process.env.VUE_APP_USE_MOCK_AUTH === "true";
const sharedDeps = { ...require("./shared.json") };

// Prevent Module Federation from overriding the local mock alias in dev mock mode
if (useMockAuth) {
  delete sharedDeps["@teresol/vue-keycloak"];
}

module.exports = defineConfig({
  publicPath: "auto",
  devServer: {
    historyApiFallback: true,
  },
  configureWebpack: {
    resolve: {
      alias: useMockAuth
        ? {
            "@teresol/vue-keycloak": path.resolve(
              __dirname,
              "src/mock/mockKeycloak.js"
            ),
          }
        : {},
    },
    optimization: {
      splitChunks: false,
    },
    plugins: [
      new webpack.container.ModuleFederationPlugin({
        name: "BO_SP_CREX_RT_UC3_RT1_INQ",
        filename: "remote-entry.js",
        library: { type: "var", name: "BO_SP_CREX_RT_UC3_RT1_INQ" },
        exposes: {},
        shared: sharedDeps,
      }),
    ],
  },
  transpileDependencies: true,
});