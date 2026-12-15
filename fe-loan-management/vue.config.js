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
        name: "CM_LMT_UC1_AssignLimit",
        filename: "remote-entry.js",
        library: { type: "var", name: "CM_LMT_UC1_AssignLimit" },
        exposes: {
          "./usecase":
            "./src/UseCase/CM_LMT_UC1_AssignLimit/CM_LMT_UC1_AssignLimit.js",
        },

        shared: require("./shared.json")
      }),
    ],
  },
  transpileDependencies: true,
});
