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
        exposes: {
          "./usecase":
            "./src/UseCase/BO_SP_CREX_RT_UC3_RT1_INQ/BO_SP_CREX_RT_UC3_RT1_INQ.js",
        },

        shared: require("./shared.json")
      }),
    ],
  },
  transpileDependencies: true,
});
