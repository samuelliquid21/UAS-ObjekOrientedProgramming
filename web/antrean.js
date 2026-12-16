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
    container.append(el("div", "tv-empty", "Belum ada pesanan."));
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

let namaResto = "";

async function muatNamaResto() {
  const kode = kodeRestoDariUrl();
  if (!kode) {
    return;
  }
  try {
    const response = await fetch("/api/resto/" + encodeURIComponent(kode),
        { headers: { Accept: "application/json" } });
    if (!response.ok) {
      return;
    }
    const resto = await response.json();
    namaResto = resto.nama;
    document.title = resto.nama + " — Antrean MallFood";
    const brand = document.querySelector(".tv-brand");
    if (brand) {
      brand.textContent = resto.nama;
    }
    const footer = document.querySelector(".tv-footer");
    if (footer) {
      footer.textContent = "Antrean " + resto.nama + " • Counter " + resto.counter;
    }
  } catch (ignored) {
    // Nama resto opsional; antrean tetap tampil.
  }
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
    siap.replaceChildren(el("div", "tv-empty", "Belum ada pesanan."));
  }
}

function tick() {
  const clock = document.getElementById("clock");
  if (clock) {
    clock.textContent = new Date().toLocaleTimeString("id-ID", { hour: "2-digit", minute: "2-digit", hour12: false });
  }
}

document.addEventListener("DOMContentLoaded", () => {
  muatNamaResto();
  tick();
  load();
  window.setInterval(tick, 1000);
  window.setInterval(load, 3000);
});
