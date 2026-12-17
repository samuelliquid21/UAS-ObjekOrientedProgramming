"use strict";

const STATUS_INFO = {
  MENUNGGU_BAYAR: { label: "Menunggu Bayar", cls: "status-menunggu" },
  BARU: { label: "Pesanan Diterima", cls: "status-baru" },
  DIPROSES: { label: "Sedang Disiapkan", cls: "status-diproses" },
  SIAP: { label: "Siap Diambil", cls: "status-siap" },
  DIAMBIL: { label: "Sudah Diambil", cls: "status-diambil" },
  DIBATALKAN: { label: "Dibatalkan", cls: "status-batal" }
};

const STEPS = ["MENUNGGU_BAYAR", "BARU", "DIPROSES", "SIAP", "DIAMBIL"];
const STEP_LABEL = {
  MENUNGGU_BAYAR: "Bayar",
  BARU: "Diterima",
  DIPROSES: "Disiapkan",
  SIAP: "Siap",
  DIAMBIL: "Diambil"
};

function $(selector) {
  return document.querySelector(selector);
}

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

async function fetchJson(url) {
  const response = await fetch(url, { headers: { Accept: "application/json" } });
  let body = null;
  try {
    body = await response.json();
  } catch (ignored) {
    body = null;
  }
  if (!response.ok) {
    throw new Error((body && body.error) || "Gagal memuat data.");
  }
  return body;
}

function rupiah(value) {
  return "Rp " + Number(value || 0).toLocaleString("id-ID");
}

function statusInfo(status) {
  return STATUS_INFO[status] || { label: status, cls: "status-diambil" };
}

function tipeLabel(tipe) {
  return tipe === "MAKAN_DI_SINI" ? "Makan di Sini" : "Bawa Pulang";
}

function statusBayarLabel(status) {
  return status === "LUNAS" ? "Lunas" : "Belum Dibayar";
}

function initIndex() {
  const grid = $("#resto-grid");
  const form = $("#track-form");
  form.addEventListener("submit", (event) => {
    event.preventDefault();
    const nomor = $("#nomor").value.trim();
    if (nomor) {
      window.location.href = "/status?nomor=" + encodeURIComponent(nomor);
    }
  });

  const menuSection = $("#menu-section");
  $("#menu-close").addEventListener("click", () => menuSection.classList.add("hidden"));

  grid.replaceChildren(el("p", "empty", "Memuat restoran…"));
  fetchJson("/api/resto")
    .then((restos) => {
      $("#resto-count").textContent = restos.length + " resto aktif";
      grid.replaceChildren();
      restos.forEach((resto) => grid.append(restoCard(resto)));
      if (!restos.length) grid.append(el("p", "empty", "Belum ada restoran aktif."));
    })
    .catch((error) => {
      grid.replaceChildren(el("p", "muted", error.message));
    });
}

function restoCard(resto) {
  const card = el("a", "resto-card");
  card.href = resto.url || ("/r/" + resto.kode_resto);
  const top = el("div", "resto-card-top");
  const avatar = el("div", "avatar");
  const logo = el("img", "avatar-img");
  logo.src = resto.logo_url || ("/assets/resto/" + resto.kode_resto + ".jpg");
  logo.alt = "";
  logo.loading = "lazy";
  logo.addEventListener("error", () => {
    avatar.replaceChildren();
    avatar.classList.add("avatar-text");
    avatar.textContent = resto.inisial;
  });
  avatar.append(logo);
  top.append(avatar);
  top.append(el("span", resto.web_aktif ? "status-siap" : "status-batal",
      resto.web_aktif ? "Web aktif" : "Web ditutup"));
  card.append(top);
  const body = el("div", "min-w-0");
  body.append(el("h3", "resto-name", resto.nama));
  body.append(el("p", "resto-meta", "Counter " + resto.counter + " • "
      + (resto.deskripsi || "Restoran")));
  body.append(el("span", "mt-3 inline-flex text-xs font-bold text-brand", "Lihat menu →"));
  card.append(body);
  if (!resto.web_aktif) {
    card.classList.add("closed");
  }
  return card;
}

function openMenu(resto) {
  const section = $("#menu-section");
  const grid = $("#menu-grid");
  $("#menu-title").textContent = resto.nama + " — Counter " + resto.counter;
  grid.replaceChildren(el("p", "muted", "Memuat menu..."));
  section.classList.remove("hidden");
  section.scrollIntoView({ behavior: "smooth", block: "start" });

  fetchJson("/api/resto/" + encodeURIComponent(resto.kode_resto) + "/menu")
    .then((menus) => {
      grid.replaceChildren();
      if (!menus.length) {
        grid.append(el("p", "muted", "Belum ada menu."));
        return;
      }
      menus.forEach((menu) => grid.append(menuCard(menu)));
    })
    .catch((error) => {
      grid.replaceChildren(el("p", "muted", error.message));
    });
}

function menuCard(menu) {
  const card = el("article", "menu-card");
  const thumb = el("div", "menu-thumb");
  const img = el("img");
  img.src = menu.gambar_url || ("/assets/menu/" + menu.id + ".jpg");
  img.alt = menu.nama || "";
  img.loading = "lazy";
  img.addEventListener("error", () => {
    thumb.classList.add("menu-thumb-empty");
    img.remove();
  });
  thumb.append(img);
  card.append(thumb);
  card.append(el("span", "chip", menu.kategori));
  card.append(el("h3", "menu-name", menu.nama));
  card.append(el("p", "menu-desc", menu.deskripsi || "Menu pilihan resto ini."));

  const row = el("div", "menu-row");
  row.append(el("span", "price", rupiah(menu.harga)));

  const stock = el("span", "stock", "Stok " + menu.stok);
  if (menu.stok <= 0) {
    stock.classList.add("empty");
    stock.textContent = "Habis";
  } else if (menu.stok <= 5) {
    stock.classList.add("low");
  }
  row.append(stock);

  card.append(row);
  return card;
}

function initResto() {
  const path = window.location.pathname.split("/").filter(Boolean);
  const kode = decodeURIComponent(path[path.length - 1] || "");
  const closed = $("#resto-closed");
  const content = $("#resto-content");
  const menuGrid = $("#resto-menu");
  const queueWrap = $("#resto-queue");

  if (!kode) {
    closed.classList.remove("hidden");
    $("#closed-message").textContent = "Kode resto tidak ditemukan pada tautan.";
    return;
  }

  fetchJson("/api/resto/" + encodeURIComponent(kode))
    .then((resto) => {
      document.title = resto.nama + " — MallFood";
      $("#resto-name").textContent = resto.nama;
      $("#resto-meta").textContent = "Counter " + resto.counter + " • Buka " + resto.jam_buka;
      $("#resto-desc").textContent = resto.deskripsi || "Restoran MallFood";
      const avatar = $("#resto-initial");
      avatar.replaceChildren();
      const logo = el("img", "resto-avatar-img");
      logo.src = resto.logo_url || ("/assets/resto/" + resto.kode_resto + ".jpg");
      logo.alt = resto.nama;
      logo.addEventListener("error", () => {
        avatar.replaceChildren();
        avatar.textContent = resto.inisial;
      });
      avatar.append(logo);
      $("#resto-counter").textContent = "Counter " + resto.counter;
      $("#resto-web-url").textContent = window.location.host + "/r/" + resto.kode_resto;

      if (!resto.web_aktif || !resto.aktif) {
        content.classList.add("hidden");
        closed.classList.remove("hidden");
        $("#closed-message").textContent = resto.nama + " sedang menutup website dan antrean online.";
        return;
      }

      closed.classList.add("hidden");
      content.classList.remove("hidden");
      menuGrid.replaceChildren();
      (resto.menu || []).forEach((menu) => menuGrid.append(menuCard(menu)));
      if (!resto.menu || !resto.menu.length) {
        menuGrid.append(el("p", "muted", "Belum ada menu."));
      }
      muatAntreanResto(resto.kode_resto, queueWrap);
      window.setInterval(() => muatAntreanResto(resto.kode_resto, queueWrap), 3000);
    })
    .catch((error) => {
      content.classList.add("hidden");
      closed.classList.remove("hidden");
      $("#closed-message").textContent = error.message;
    });

  const form = $("#track-form");
  form.addEventListener("submit", (event) => {
    event.preventDefault();
    const nomor = $("#nomor").value.trim();
    if (nomor) {
      window.location.href = "/status?nomor=" + encodeURIComponent(nomor);
    }
  });
}

async function muatAntreanResto(kode, container) {
  try {
    const data = await fetchJson("/api/antrean/" + encodeURIComponent(kode));
    container.replaceChildren();
    container.append(queueColumn("Sedang disiapkan", data.disiapkan, "disiapkan"));
    container.append(queueColumn("Siap diambil", data.siap, "siap"));
  } catch (error) {
    container.replaceChildren(el("p", "muted", error.message));
  }
}

function queueColumn(judul, items, kind) {
  const col = el("div", "queue-col " + kind);
  col.append(el("h3", "", judul));
  const list = el("div", "queue-list");
  if (!items || !items.length) {
    list.append(el("span", "muted", "—"));
  } else {
    items.forEach((item) => list.append(el("span", "queue-chip", item.nomor_antrean)));
  }
  col.append(list);
  return col;
}

function initStatus() {
  const form = $("#track-form");
  const input = $("#nomor");
  const params = new URLSearchParams(window.location.search);
  const nomor = (params.get("nomor") || "").trim();
  if (nomor) {
    input.value = nomor;
  }

  form.addEventListener("submit", (event) => {
    event.preventDefault();
    const value = input.value.trim();
    if (value) {
      window.location.href = "/status?nomor=" + encodeURIComponent(value);
    }
  });

  if (!nomor) {
    showEmpty("Masukkan nomor antrean untuk melihat status pesanan.");
    return;
  }

  async function poll() {
    await loadTracking(nomor);
    window.setTimeout(poll, 3000);
  }
  showEmpty("Memuat pesanan…");
  poll();
}

async function loadTracking(nomor) {
  try {
    const data = await fetchJson("/api/pesanan/" + encodeURIComponent(nomor));
    renderTracking(data);
    $("#tracking").classList.remove("hidden");
    $("#empty").classList.add("hidden");
    $("#status-hint").textContent = "Diperbarui otomatis setiap 3 detik.";
  } catch (error) {
    if ($("#tracking").classList.contains("hidden")) {
      showEmpty(error.message);
    }
    $("#status-hint").textContent = "Status belum bisa diperbarui. Mencoba lagi dalam 3 detik.";
  }
}

function showEmpty(message) {
  const empty = $("#empty");
  empty.textContent = message;
  empty.classList.remove("hidden");
  $("#tracking").classList.add("hidden");
}

function renderTracking(data) {
  const wrap = $("#tracking");
  wrap.replaceChildren();

  const head = el("section", "tracking-head");
  const left = el("div");
  left.append(el("p", "eyebrow", "Nomor Antrean"));
  left.append(el("div", "nomor-antrean", data.nomor_antrean));
  left.append(el("p", "mt-1 text-sm text-muted", tipeLabel(data.tipe_pesanan) + " • " + statusBayarLabel(data.status_bayar)));

  const right = el("div", "tracking-total");
  right.append(el("span", "amount", rupiah(data.total)));
  right.append(el("span", "small", "Termasuk pajak " + rupiah(data.pajak)));

  head.append(left, right);
  wrap.append(head);

  (data.resto || []).forEach((resto) => wrap.append(restoTrack(resto)));
}

function restoTrack(resto) {
  const info = statusInfo(resto.status);
  const card = el("article", "card resto-track");

  const top = el("div", "top");
  const title = el("div");
  title.append(el("h3", "", resto.nama));
  title.append(el("div", "counter", "Ambil di Counter " + resto.counter + " • " + resto.kode_resto));

  top.append(title, el("span", "badge " + info.cls, info.label));
  card.append(top, timeline(resto.status));
  return card;
}

function timeline(status) {
  const wrap = el("div", "timeline");
  const current = STEPS.indexOf(status);

  STEPS.forEach((step, index) => {
    const node = el("div", "step");
    if (status === "DIBATALKAN") {
      if (index === 0) {
        node.classList.add("done");
      }
    } else if (index < current) {
      node.classList.add("done");
    } else if (index === current) {
      node.classList.add("current");
    }
    node.append(el("span", "dot"), el("span", "step-label", STEP_LABEL[step]));
    wrap.append(node);
  });

  return wrap;
}

document.addEventListener("DOMContentLoaded", () => {
  const year = $("#year");
  if (year) {
    year.textContent = new Date().getFullYear();
  }
  const page = document.body.dataset.page;
  if (page === "index") {
    initIndex();
  } else if (page === "status") {
    initStatus();
  } else if (page === "resto") {
    initResto();
  }
});
