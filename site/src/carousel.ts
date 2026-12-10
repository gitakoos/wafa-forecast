// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Akoos

import { element, svgElement } from "./dom";

export interface Shot {
  file: string;
  width: number;
  height: number;
  title: string;
  text: string;
}

const DRAG_SLOP_PX = 6;
const FLICK_SHARE = 0.12;
const SETTLE_FALLBACK_MS = 1000;

const base = import.meta.env.BASE_URL;
const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

function labelledButton(label: string, className: string, children: Node[] = []): HTMLButtonElement {
  const node = element("button", { type: "button", className }, children);
  node.setAttribute("aria-label", label);
  return node;
}

function arrowButton(label: string, className: string, chevron: string): HTMLButtonElement {
  const icon = svgElement("svg", { viewBox: "0 0 44 44", "aria-hidden": "true", focusable: "false" }, [
    svgElement("circle", { class: "ring", cx: "22", cy: "22", r: "21.25" }),
    svgElement("path", { class: "chevron", d: chevron }),
  ]);
  return labelledButton(label, className, [icon]);
}

function shotSlide(shot: Shot, index: number, total: number): HTMLElement {
  const image = element("img", {
    src: `${base}shots/${shot.file}`,
    alt: `${shot.title} screen`,
    width: shot.width,
    height: shot.height,
    decoding: "async",
    draggable: false,
  });
  image.style.setProperty("--ratio", String(shot.width / shot.height));
  const slide = element("article", { className: "slide" }, [
    image,
    element("div", { className: "copy" }, [
      element("h2", { textContent: shot.title }),
      element("p", { textContent: shot.text }),
    ]),
  ]);
  slide.setAttribute("role", "group");
  slide.setAttribute("aria-roledescription", "slide");
  slide.setAttribute("aria-label", `${index + 1} of ${total}`);
  return slide;
}

export function startShowcase(showcase: HTMLElement, shots: Shot[]): () => void {
  const controller = new AbortController();
  const { signal } = controller;
  const last = shots.length - 1;

  const slides = shots.map((shot, i) => shotSlide(shot, i, shots.length));
  const scroller = element("div", { className: "scroller", tabIndex: 0 }, slides);
  scroller.setAttribute("aria-label", "App screens, use the arrow keys to switch");

  const prev = arrowButton("Previous screen", "nav prev", "M25 15l-7 7 7 7");
  const next = arrowButton("Next screen", "nav next", "M19 15l7 7-7 7");
  const thumb = element("div", { className: "thumb" });
  const track = element("div", { className: "track" }, [thumb]);
  track.setAttribute("aria-hidden", "true");
  const dots = shots.map((shot, i) => {
    const dot = labelledButton(`Show ${shot.title}`, "dot");
    dot.addEventListener("click", () => goTo(i), { signal });
    return dot;
  });

  const carousel = element("div", { className: "carousel" }, [prev, scroller, next]);
  carousel.setAttribute("role", "region");
  carousel.setAttribute("aria-roledescription", "carousel");
  carousel.setAttribute("aria-label", "App screens");
  showcase.replaceChildren(carousel, element("div", { className: "scrollbar" }, [track, element("div", { className: "dots" }, dots)]));

  let viewport = 1;
  let trackWidth = 1;
  let thumbWidth = 1;
  let active = -1;
  let queued = false;
  let settleTimer = 0;

  const clampIndex = (index: number) => Math.min(last, Math.max(0, index));
  const maxScroll = () => Math.max(0, scroller.scrollWidth - viewport);

  const measure = () => {
    viewport = scroller.clientWidth;
    trackWidth = track.clientWidth;
    thumbWidth = trackWidth / shots.length;
    thumb.style.width = `${thumbWidth}px`;
  };

  const render = () => {
    queued = false;
    const left = scroller.scrollLeft;
    const max = maxScroll();
    const ratio = max > 0 ? left / max : 0;
    thumb.style.transform = `translateX(${Math.round(ratio * (trackWidth - thumbWidth))}px)`;
    const nearest = clampIndex(Math.round(left / viewport));
    if (nearest !== active) {
      active = nearest;
      slides.forEach((slide, i) => slide.classList.toggle("active", i === active));
      dots.forEach((dot, i) => (i === active ? dot.setAttribute("aria-current", "true") : dot.removeAttribute("aria-current")));
    }
    prev.disabled = left <= 1;
    next.disabled = left >= max - 1;
  };

  const queue = () => {
    if (queued) return;
    queued = true;
    requestAnimationFrame(render);
  };

  const goTo = (index: number) => {
    scroller.scrollTo({ left: clampIndex(index) * viewport, behavior: reducedMotion.matches ? "auto" : "smooth" });
  };

  const step = (delta: number) => goTo(Math.max(0, active) + delta);

  const release = () => {
    clearTimeout(settleTimer);
    scroller.classList.remove("free");
    const offset = scroller.scrollLeft % viewport;
    if (Math.min(offset, viewport - offset) > 1) goTo(Math.round(scroller.scrollLeft / viewport));
  };

  // Snapping stays off while a dragged carousel glides to its slide, otherwise mandatory snap fights the smooth scroll.
  const settle = (index: number) => {
    goTo(index);
    clearTimeout(settleTimer);
    settleTimer = window.setTimeout(release, SETTLE_FALLBACK_MS);
  };

  const scrollFromTrack = (clientX: number, grab: number) => {
    const rect = track.getBoundingClientRect();
    const room = Math.max(1, trackWidth - thumbWidth);
    const ratio = Math.min(1, Math.max(0, (clientX - rect.left - grab) / room));
    scroller.scrollLeft = ratio * maxScroll();
  };

  let trackDrag = false;
  let grab = 0;
  track.addEventListener(
    "pointerdown",
    (event) => {
      const thumbRect = thumb.getBoundingClientRect();
      const onThumb = event.clientX >= thumbRect.left && event.clientX <= thumbRect.right;
      grab = onThumb ? event.clientX - thumbRect.left : thumbWidth / 2;
      trackDrag = true;
      clearTimeout(settleTimer);
      scroller.classList.add("free");
      track.setPointerCapture(event.pointerId);
      scrollFromTrack(event.clientX, grab);
      event.preventDefault();
    },
    { signal },
  );
  track.addEventListener("pointermove", (event) => trackDrag && scrollFromTrack(event.clientX, grab), { signal });
  const endTrackDrag = () => {
    if (!trackDrag) return;
    trackDrag = false;
    settle(Math.round(scroller.scrollLeft / viewport));
  };
  track.addEventListener("pointerup", endTrackDrag, { signal });
  track.addEventListener("pointercancel", endTrackDrag, { signal });

  let press: { id: number; x: number; left: number; from: number; moved: boolean } | null = null;
  let swallowClick = false;

  scroller.addEventListener(
    "pointerdown",
    (event) => {
      if (event.pointerType !== "mouse" || event.button !== 0) return;
      press = { id: event.pointerId, x: event.clientX, left: scroller.scrollLeft, from: Math.max(0, active), moved: false };
      swallowClick = false;
      scroller.dataset.pointer = "";
      scroller.focus({ preventScroll: true });
      event.preventDefault();
    },
    { signal },
  );
  scroller.addEventListener(
    "pointermove",
    (event) => {
      if (!press || event.pointerId !== press.id) return;
      const dx = event.clientX - press.x;
      if (!press.moved) {
        if (Math.abs(dx) < DRAG_SLOP_PX) return;
        press.moved = true;
        clearTimeout(settleTimer);
        scroller.setPointerCapture(event.pointerId);
        scroller.classList.add("free", "grabbing");
      }
      scroller.scrollLeft = press.left - dx;
    },
    { signal },
  );
  const endPress = (event: PointerEvent) => {
    if (!press || event.pointerId !== press.id) return;
    const { moved, from, x } = press;
    press = null;
    if (!moved) return;
    swallowClick = true;
    scroller.classList.remove("grabbing");
    const dx = event.clientX - x;
    let target = Math.round(scroller.scrollLeft / viewport);
    if (target === from && Math.abs(dx) > viewport * FLICK_SHARE) target = from + (dx < 0 ? 1 : -1);
    settle(target);
  };
  scroller.addEventListener("pointerup", endPress, { signal });
  scroller.addEventListener("pointercancel", endPress, { signal });
  scroller.addEventListener("lostpointercapture", endPress, { signal });
  scroller.addEventListener(
    "click",
    (event) => {
      if (!swallowClick) return;
      swallowClick = false;
      event.preventDefault();
      event.stopPropagation();
    },
    { capture: true, signal },
  );
  scroller.addEventListener("dragstart", (event) => event.preventDefault(), { signal });
  scroller.addEventListener("blur", () => delete scroller.dataset.pointer, { signal });
  scroller.addEventListener("scrollend", () => press === null && !trackDrag && release(), { signal });

  prev.addEventListener("click", () => step(-1), { signal });
  next.addEventListener("click", () => step(1), { signal });
  scroller.addEventListener(
    "keydown",
    (event) => {
      if (event.key !== "ArrowLeft" && event.key !== "ArrowRight") return;
      event.preventDefault();
      step(event.key === "ArrowRight" ? 1 : -1);
    },
    { signal },
  );
  scroller.addEventListener("scroll", queue, { passive: true, signal });

  const onResize = () => {
    const keep = active;
    measure();
    if (keep > 0) scroller.scrollLeft = keep * viewport;
    render();
  };
  window.addEventListener("resize", onResize, { signal });

  onResize();
  return () => {
    controller.abort();
    clearTimeout(settleTimer);
  };
}
