import vue from "rollup-plugin-vue"
import PostCSS from 'rollup-plugin-postcss';
import { nodeResolve } from '@rollup/plugin-node-resolve';
import commonjs from '@rollup/plugin-commonjs';
import babel from '@rollup/plugin-alias'
import alias from '@rollup/plugin-alias'
import * as fs from "fs";
import path from "path";
import terser  from '@rollup/plugin-terser';


const PACKAGE_NAME = process.cwd();
const pkg = JSON.parse(fs.readFileSync(path.join(PACKAGE_NAME, 'package.json'), 'utf-8'));

const pkgNameTemp = (pkg.name.split('/')[1]).split('-');
const name = pkgNameTemp[0].charAt(0).toUpperCase() + pkgNameTemp[0].slice(1) +
    pkgNameTemp[1].charAt(0).toUpperCase() + pkgNameTemp[1].slice(1);

const lib = pkgNameTemp[0] + '-' + pkgNameTemp[1];

const globals = {
    'tslib': 'tslib',
    'vue-property-decorator': 'vuePropertyDecorator',
    '@mmit/logging': 'logging',
    'spark-md5': 'SparkMD5',
};

export default {
    input: path.join(PACKAGE_NAME, 'src/install.js'), // our source file

    output: [
        {
            // Keep the bundle as an ES module file, suitable for other bundlers
            // and inclusion as a <script type=module> tag in modern browsers
            name,
            file: `lib/${lib}.esm.js`,
            format: 'esm', // the preferred format
            sourcemap: true,
        },
        {
            // Universal Module Definition, works as amd, cjs and iife all in one
            name,
            file: `lib/${lib}.umd.js`,
            format: 'umd',
            sourcemap: true,
            globals,
            exports: 'named',
        },
        {
            // A self-executing function, suitable for inclusion as a <script> tag.
            // (If you want to create a bundle for your application, you probably want to use this.)
            name,
            file: `lib/${lib}.min.js`,
            format: 'iife',
            sourcemap: true,

            globals,
            exports: 'named',
        },
        {
            // CommonJS, suitable for Node and other bundlers
            name,
            file: `lib/${lib}.cjs.js`,
            format: 'cjs',
            sourcemap: true,
            globals,
            exports: 'named',
        },
    ],

    external: [
        ...Object.keys(pkg.dependencies || {}),

        "vue",
        "vuex",
        "vee-validate",
        "yup",
        "@teresol/ui-components",
        "@teresol-v2/ui-components"
    ],

    plugins: [
        alias({
            '@': __dirname + '/src/main'
        }),
        babel({
            exclude: 'node_modules/**',
            sourceMaps: 'both'
        }),

        // [Rollup Plugin Vue](https://rollup-plugin-vue.vuejs.org/)
        vue({

            compileTemplate: true, // Explicitly convert template to render function
            defaultLang: { script: 'ts' },
        }),
        // Process only `<style module>` blocks.
        PostCSS({
            modules: {
                generateScopedName: '[local]___[hash:base64:5]',
            },
            include: /&module=.*\.css$/,
        }),
        // Process all `<style>` blocks except `<style module>`.
        PostCSS({ include: /(?<!&module=.*)\.css$/ }),
        nodeResolve(),


        commonjs(),
        terser()
    ]
};
