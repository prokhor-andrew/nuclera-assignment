import js from '@eslint/js';
import globals from 'globals';
import reactHooks from 'eslint-plugin-react-hooks';
import reactRefresh from 'eslint-plugin-react-refresh';
import tseslint from 'typescript-eslint';
import { defineConfig, globalIgnores } from 'eslint/config';
import eslintConfigPrettier from 'eslint-config-prettier/flat';

export default defineConfig([
  // Build output and generated code: never lint.
  globalIgnores(['dist', 'src/api/schema.ts']),
  {
    files: ['**/*.{ts,tsx}'],
    extends: [
      js.configs.recommended,
      // "TypeChecked" rules use the TypeScript compiler to catch bugs that
      // need type info, e.g. a Promise you forgot to await. "strict" adds
      // rules that stop you overriding the type checker (e.g. `user!.name`).
      tseslint.configs.strictTypeChecked,
      // One way to write each thing: `??` over `||`, `a?.b` over `a && a.b`,
      // `string[]` over `Array<string>`, `interface` over `type` for objects.
      tseslint.configs.stylisticTypeChecked,
      reactHooks.configs.flat.recommended,
      reactRefresh.configs.vite,
    ],
    languageOptions: {
      globals: globals.browser,
      parserOptions: {
        // Lets ESLint find the right tsconfig for each file automatically.
        projectService: true,
        tsconfigRootDir: import.meta.dirname,
      },
    },
    rules: {
      // Conditions must be real booleans: `if (name !== '')`, not `if (name)`;
      // `items.length > 0 && <List />`, not `items.length && <List />`
      // (which renders "0").
      '@typescript-eslint/strict-boolean-expressions': [
        'error',
        { allowString: false, allowNumber: false, allowNullableObject: false },
      ],
      // Every function states what it returns. Inline callbacks
      // (`onClick={() => ...}`, `.map((u) => ...)`) are exempt.
      '@typescript-eslint/explicit-function-return-type': [
        'error',
        { allowExpressions: true, allowTypedFunctionExpressions: true },
      ],
      // A `switch` over a union must handle every member.
      '@typescript-eslint/switch-exhaustiveness-check': [
        'error',
        { considerDefaultExhaustiveForUnions: false },
      ],
      // `===` and `!==` only: `==` converts types first ('0' == 0 is true).
      eqeqeq: ['error', 'always'],
      // Allow `onClick={() => setCount(c => c + 1)}`: a one-line arrow that
      // calls a function returning nothing is everyday React.
      '@typescript-eslint/no-confusing-void-expression': ['error', { ignoreArrowShorthand: true }],
      // Allow `onClick={async () => ...}` and `onSubmit={handleSubmit(...)}`
      // in JSX, which react-hook-form and event handlers rely on.
      '@typescript-eslint/no-misused-promises': [
        'error',
        { checksVoidReturn: { attributes: false } },
      ],
    },
  },
  {
    // The ESLint config itself is plain JS, outside any tsconfig.
    files: ['eslint.config.js'],
    extends: [tseslint.configs.disableTypeChecked],
  },
  // Must stay last: turns off any rule that would fight with Prettier.
  eslintConfigPrettier,
  {
    // Braces on every if / else / for / while. After eslintConfigPrettier on
    // purpose: it turns `curly` off, though `all` never conflicts with Prettier.
    rules: {
      curly: ['error', 'all'],
    },
  },
]);
