const { defineConfig } = require("@vue/cli-service");
const webpack = require("webpack");

module.exports = defineConfig({
  publicPath: "auto",
  configureWebpack: {
    optimization: {
      splitChunks: false,
    },
    plugins: [
      new webpack.container.ModuleFederationPlugin({
        name: "BO_SP_CREX_RT_UC3_RT1_INQ",
        filename: "remote-entry.js",
        library: { type: "var", name: "BO_SP_CREX_RT_UC3_RT1_INQ" },
        exposes: {},

        shared: require("./shared.json")
      }),
    ],
  },
  transpileDependencies: true,
});
