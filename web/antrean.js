"use strict";

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) {
    node.className = className;
  }
  if (text !== undefined && text !== null) {
    node.textContent = text;
  }
  return node;
}

function kodeRestoDariUrl() {
  const parts = window.location.pathname.split("/").filter(Boolean);
  if (parts[0] === "antrean" && parts.length > 1) {
    return decodeURIComponent(parts[parts.length - 1]);
  }
  return "";
}

async function fetchAntrean() {
  const kode = kodeRestoDariUrl();
  const url = kode ? "/api/antrean/" + encodeURIComponent(kode) : "/api/antrean";
  const response = await fetch(url, { headers: { Accept: "application/json" } });
  if (!response.ok) {
    throw new Error("Gagal memuat antrean.");
  }
  return response.json();
}

function renderList(container, items, kind) {
  container.replaceChildren();
  if (!items || !items.length) {
    container.append(el("div", "tv-empty", "—"));
    return;
  }
  items.forEach((item) => {
    const row = el("div", "tv-item " + kind);
    const nomor = el("div", "tv-nomor", item.nomor_antrean);
    const resto = el("div", "tv-resto", item.nama + "\nCounter " + item.counter);
    row.append(nomor, resto);
    container.append(row);
  });
}

async function load() {
  try {
    const data = await fetchAntrean();
    renderList(document.getElementById("disiapkan"), data.disiapkan, "disiapkan");
    renderList(document.getElementById("siap"), data.siap, "siap");
  } catch (error) {
    const disiapkan = document.getElementById("disiapkan");
    const siap = document.getElementById("siap");
    disiapkan.replaceChildren(el("div", "tv-empty", error.message));
    siap.replaceChildren(el("div", "tv-empty", "—"));
  }
}

function tick() {
  const clock = document.getElementById("clock");
  if (clock) {
    clock.textContent = new Date().toLocaleTimeString("id-ID", { hour12: false }) + " WIB";
  }
}

document.addEventListener("DOMContentLoaded", () => {
  const kode = kodeRestoDariUrl();
  if (kode) {
    const brand = document.querySelector(".tv-brand");
    if (brand) {
      brand.textContent = "MallFood · " + kode;
    }
    const footer = document.querySelector(".tv-footer");
    if (footer) {
      footer.textContent = "Antrean resto " + kode + " • ambil pesanan di counter resto";
    }
  }
  tick();
  load();
  window.setInterval(tick, 1000);
  window.setInterval(load, 3000);
});
