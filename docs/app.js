(() => {
  const REPO = "hiddenpni-maker/pni-vpn";
  const FALLBACK_TAG = "v2.9.0";

  // 1. Toast helper
  function showToast(msg) {
    let el = document.getElementById("pnifox-toast");
    if (!el) {
      el = document.createElement("div");
      el.id = "pnifox-toast";
      el.className = "toast";
      document.body.appendChild(el);
    }
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(el._t);
    el._t = setTimeout(() => el.classList.remove("show"), 2200);
  }

  // 2. Copy buttons (wallet addresses & bash commands)
  document.addEventListener("click", (e) => {
    const btn = e.target.closest("[data-copy]");
    if (!btn) return;
    const text = btn.getAttribute("data-copy");
    if (!text) return;
    navigator.clipboard.writeText(text).then(() => {
      const isEn = document.documentElement.lang === "en";
      showToast(isEn ? "Copied to clipboard ✓" : "با موفقیت کپی شد ✓");
      const orig = btn.textContent;
      btn.textContent = isEn ? "Copied ✓" : "کپی شد ✓";
      setTimeout(() => { btn.textContent = orig; }, 1600);
    }).catch(() => {
      showToast("Copy failed");
    });
  });

  // 3. Tabs (Download OS & Setup Guides)
  document.querySelectorAll("[data-tab-group]").forEach((group) => {
    const groupName = group.getAttribute("data-tab-group");
    const buttons = group.querySelectorAll("[data-tab]");
    buttons.forEach((btn) => {
      btn.addEventListener("click", () => {
        const target = btn.getAttribute("data-tab");
        buttons.forEach((b) => b.classList.toggle("active", b === btn));
        document.querySelectorAll(`[data-panel-group="${groupName}"]`).forEach((p) => {
          p.classList.toggle("active", p.getAttribute("data-panel") === target);
        });
      });
    });
  });

  // 4. FAQ Accordion
  document.querySelectorAll(".faq-q").forEach((btn) => {
    btn.addEventListener("click", () => {
      const item = btn.closest(".faq-item");
      item.classList.toggle("open");
    });
  });

  // 5. Language Toggle (FA <-> EN)
  function applyLang(lang) {
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === "en" ? "ltr" : "rtl";
    document.querySelectorAll("[data-fa][data-en]").forEach((el) => {
      el.textContent = lang === "en" ? el.getAttribute("data-en") : el.getAttribute("data-fa");
    });
    const toggle = document.getElementById("lang-toggle");
    if (toggle) toggle.textContent = lang === "en" ? "فارسی" : "EN";
    try { localStorage.setItem("pnifox_lang", lang); } catch (_) {}
  }

  const savedLang = (() => {
    try { return localStorage.getItem("pnifox_lang"); } catch (_) { return null; }
  })();
  if (savedLang === "en" || savedLang === "fa") {
    applyLang(savedLang);
  }
  const langToggle = document.getElementById("lang-toggle");
  if (langToggle) {
    langToggle.addEventListener("click", () => {
      const next = document.documentElement.lang === "en" ? "fa" : "en";
      applyLang(next);
    });
  }

  // 6. Auto-fetch latest GitHub Release & wire all download links dynamically
  function formatMB(bytes) {
    if (!bytes || bytes <= 0) return "";
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  }

  async function hydrateLatestRelease() {
    const baseDl = (tag, file) => `https://github.com/${REPO}/releases/download/${tag}/${file}`;
    try {
      const res = await fetch(`https://api.github.com/repos/${REPO}/releases/latest`, {
        headers: { Accept: "application/vnd.github+json" },
      });
      if (!res.ok) throw new Error("GitHub API status " + res.status);
      const data = await res.json();
      const tag = data.tag_name || FALLBACK_TAG;
      document.querySelectorAll("[data-latest-version]").forEach((el) => {
        el.textContent = tag;
      });
      const assets = Array.isArray(data.assets) ? data.assets : [];
      const byName = Object.fromEntries(assets.map((a) => [a.name, a]));

      document.querySelectorAll("[data-asset]").forEach((el) => {
        const assetName = el.getAttribute("data-asset");
        const matched = byName[assetName];
        if (matched && matched.browser_download_url) {
          el.href = matched.browser_download_url;
          const sizeEl = document.querySelector(`[data-asset-size="${assetName}"]`);
          if (sizeEl) sizeEl.textContent = formatMB(matched.size);
        } else {
          el.href = baseDl(tag, assetName);
        }
      });

      const linuxCmd = document.getElementById("linux-install-cmd");
      if (linuxCmd) {
        const cmdText = `curl -fL "https://github.com/${REPO}/releases/download/${tag}/pnifox-linux-x64.deb" -o pnifox-linux-x64.deb\nsudo apt update && sudo apt install -y ./pnifox-linux-x64.deb`;
        linuxCmd.textContent = cmdText;
        const copyBtn = document.getElementById("linux-install-copy");
        if (copyBtn) copyBtn.setAttribute("data-copy", cmdText);
      }
    } catch (_) {
      // Graceful fallback to FALLBACK_TAG
      document.querySelectorAll("[data-latest-version]").forEach((el) => {
        el.textContent = FALLBACK_TAG;
      });
      document.querySelectorAll("[data-asset]").forEach((el) => {
        const assetName = el.getAttribute("data-asset");
        el.href = baseDl(FALLBACK_TAG, assetName);
      });
    }
  }

  hydrateLatestRelease();

  // 7. Render crisp QR codes on donate.html (local JS qrcode-generator with safe fallback)
  function renderDonationQrs() {
    const containers = document.querySelectorAll("[data-qr]");
    if (!containers.length) return;
    containers.forEach((box) => {
      const value = box.getAttribute("data-qr");
      if (!value) return;
      if (typeof window.qrcode === "function") {
        try {
          const qr = window.qrcode(0, "M");
          qr.addData(value);
          qr.make();
          box.innerHTML = qr.createSvgTag({ scalable: true, margin: 2 });
          return;
        } catch (_) {}
      }
      const img = document.createElement("img");
      img.alt = "QR Code";
      img.loading = "lazy";
      img.src = `https://api.qrserver.com/v1/create-qr-code/?size=200x200&margin=6&data=${encodeURIComponent(value)}`;
      box.innerHTML = "";
      box.appendChild(img);
    });
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", renderDonationQrs);
  } else {
    renderDonationQrs();
  }
})();
