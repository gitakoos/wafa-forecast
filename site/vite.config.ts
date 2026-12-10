// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

import { fileURLToPath } from "node:url";
import { defineConfig } from "vite";

const page = (path: string) => fileURLToPath(new URL(path, import.meta.url));

export default defineConfig({
  build: {
    rolldownOptions: {
      input: {
        main: page("index.html"),
        privacy: page("privacy/index.html"),
      },
    },
  },
});
