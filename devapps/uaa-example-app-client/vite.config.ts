// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import { viteStaticCopy } from "vite-plugin-static-copy";
import Path from "path";
import packageJson from "./package.json" with { type: "json" };

const rootPath = Path.join(import.meta.dirname, "..", "..");

const uaaResourcesPath = Path.join(
  rootPath,
  "node_modules",
  "@com.mgmtp.a12.uaa",
  "uaa-authentication-client",
  "resources",
).replace(/\\/g, "/");

const allDeps = Object.keys(packageJson.dependencies);

export default defineConfig({
  build: {
    outDir: "target/webpack",
    emptyOutDir: true,
    rollupOptions: {
      input: {
        main: Path.resolve(import.meta.dirname, "index.html"),
        composable: Path.resolve(import.meta.dirname, "composable.html"),
      },
    },
  },
  resolve: {
    dedupe: allDeps,
  },
  define: {
    SC_DISABLE_SPEEDY: "false",
    __VERSION__: JSON.stringify(packageJson.version),
    "process.env.npm_config_server_url": JSON.stringify(
      process.env.npm_config_server_url ?? "",
    ),
    "process.env.npm_config_idp_url": JSON.stringify(
      process.env.npm_config_idp_url ?? "",
    ),
    "process.env.npm_config_idp_realm": JSON.stringify(
      process.env.npm_config_idp_realm ?? "",
    ),
    "process.env.npm_config_idp_client_id": JSON.stringify(
      process.env.npm_config_idp_client_id ?? "",
    ),
  },
  plugins: [
    react(),
    viteStaticCopy({
      targets: [
        { src: `${uaaResourcesPath}/*`, dest: "." },
      ],
    })
  ],
  server: {
    host: "0.0.0.0",
    port: 3000,
    cors: { origin: "null", credentials: true },
  },
});
