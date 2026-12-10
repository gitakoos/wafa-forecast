// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

import "./style.css";
import { renderChrome } from "./chrome";
import { startPixels } from "./pixels";

renderChrome("privacy");

const stopPixels = startPixels();
import.meta.hot?.dispose(stopPixels);
