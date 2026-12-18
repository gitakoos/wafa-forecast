// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

const RED = 90;
const GREEN = 176;
const BLUE = 255;
const INTENSITY = 0.4;
const MAX_W = 1920;
const MAX_H = 1080;
const SRC_CELL = 7;
const ZOOM = 4;
const STEP = SRC_CELL / ZOOM;
const FILL = (SRC_CELL - 1) / ZOOM;
const MOBILE_WIDTH = 720;
const FRAME_MS = 1000 / 30;
const RESIZE_DELAY_MS = 80;

interface Cell {
  x: number;
  y: number;
  alpha: number;
  twinkle: number;
  speed: number;
  depth: number;
  size: number;
}

function hash(x: number, y: number): number {
  let n = x * 374761393 + y * 668265263;
  n = (n ^ (n >> 13)) * 1274126177;
  return ((n ^ (n >> 16)) >>> 0) / 4294967296;
}

function density(nx: number, ny: number, mobile: boolean): number {
  if (mobile) return ny < 0.48 ? 0 : Math.pow((ny - 0.48) / 0.52, 2.4) * (0.18 + 0.72 * nx);
  if (nx < 0.34) return 0;
  const t = ((nx - 0.34) / 0.66) ** 2;
  const hang = 0.42 + 0.58 * (1 - ny * 0.85);
  return Math.min(1, t * 0.98 * hang);
}

function buildCells(width: number, height: number, mobile: boolean): Cell[] {
  const cols = Math.ceil(width / STEP);
  const rows = Math.ceil(height / STEP);
  const cells: Cell[] = [];
  for (let x = 0; x < cols; x++) {
    for (let y = 0; y < rows; y++) {
      const r = hash(x, y);
      if (r > density(x / cols, y / rows, mobile)) continue;
      const depth = hash(x + 4, y + 11);
      cells.push({
        x,
        y,
        alpha: 0.1 + r * 0.38 + depth * 0.28,
        twinkle: hash(x + 17, y + 91),
        speed: (0.004 + hash(x, y + 3) * 0.012) / ZOOM,
        depth,
        size: depth > 0.62 ? 1 : 0,
      });
    }
  }
  return cells;
}

export function startPixels(): () => void {
  const existing = document.getElementById("pixels");
  const canvas = existing instanceof HTMLCanvasElement ? existing : document.createElement("canvas");
  canvas.id = "pixels";
  canvas.className = "pixels";
  canvas.setAttribute("aria-hidden", "true");
  if (!canvas.isConnected) document.body.prepend(canvas);

  const ctx = canvas.getContext("2d");
  if (!ctx) return () => canvas.remove();

  const controller = new AbortController();
  const { signal } = controller;
  const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

  let width = 1;
  let height = 1;
  let mobile = false;
  let cells: Cell[] = [];
  let image = ctx.createImageData(1, 1);
  let raf = 0;
  let lastFrame = -Infinity;
  let resizeTimer = 0;

  const plot = (px: number, py: number, size: number, alpha: number) => {
    const data = image.data;
    const x0 = px | 0;
    const y0 = py | 0;
    const side = Math.max(2, size | 0);
    const a = (alpha * 255) | 0;
    if (a <= 0) return;
    const x1 = Math.min(width, x0 + side);
    const y1 = Math.min(height, y0 + side);
    if (x1 <= 0 || y1 <= 0 || x0 >= width || y0 >= height) return;
    for (let y = Math.max(0, y0); y < y1; y++) {
      const row = y * width;
      for (let x = Math.max(0, x0); x < x1; x++) {
        const p = (row + x) * 4;
        if (a > data[p + 3]) {
          data[p] = RED;
          data[p + 1] = GREEN;
          data[p + 2] = BLUE;
          data[p + 3] = a;
        }
      }
    }
  };

  const paint = (t: number) => {
    image.data.fill(0);
    const still = reducedMotion.matches;
    const wrap = height + STEP;
    for (const cell of cells) {
      let alpha = cell.alpha;
      let px = cell.x * STEP;
      let py = cell.y * STEP;
      if (!still) {
        px += Math.sin(t * 0.00045 + cell.x * 0.18 + cell.depth * 4) * ((1.2 + cell.depth * 2.2) / ZOOM);
        if (mobile) py += Math.sin(t * 0.0007 + cell.x * 0.3) * (1.4 / ZOOM);
        else py = (((cell.y * STEP + t * cell.speed * (0.55 + cell.depth)) % wrap) + wrap) % wrap - STEP;
        alpha *= 0.7 + 0.3 * (0.5 + 0.5 * Math.sin(t * 0.001 + cell.x * 0.07 + cell.twinkle * 8));
      }
      if (mobile) alpha *= Math.max(0, Math.min(1, (py / height - 0.46) / 0.18));
      plot(px, py, FILL + cell.size / ZOOM, alpha * INTENSITY);
    }
    ctx.putImageData(image, 0, 0);
  };

  const frame = (now: number) => {
    raf = requestAnimationFrame(frame);
    if (now - lastFrame < FRAME_MS - 4) return;
    lastFrame = now;
    paint(now);
  };

  const stop = () => {
    cancelAnimationFrame(raf);
    raf = 0;
  };

  const start = () => {
    stop();
    if (reducedMotion.matches || document.hidden) {
      paint(performance.now());
      return;
    }
    raf = requestAnimationFrame(frame);
  };

  // The canvas works in CSS pixels like the original; `image-rendering: pixelated` keeps the squares sharp at any devicePixelRatio.
  const layout = () => {
    const cssWidth = window.innerWidth;
    width = Math.min(cssWidth, MAX_W);
    height = Math.min(window.innerHeight, MAX_H);
    mobile = cssWidth < MOBILE_WIDTH;
    canvas.width = width;
    canvas.height = height;
    image = ctx.createImageData(width, height);
    cells = buildCells(width, height, mobile);
    paint(performance.now());
  };

  window.addEventListener(
    "resize",
    () => {
      clearTimeout(resizeTimer);
      resizeTimer = window.setTimeout(layout, RESIZE_DELAY_MS);
    },
    { signal },
  );
  document.addEventListener("visibilitychange", () => (document.hidden ? stop() : start()), { signal });
  reducedMotion.addEventListener("change", start, { signal });

  layout();
  start();

  return () => {
    controller.abort();
    clearTimeout(resizeTimer);
    stop();
    canvas.remove();
  };
}
