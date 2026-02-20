(function () {
  const STORAGE_KEY = "pc_theme";
  const themeToggle = document.getElementById("theme-toggle");
  const storage = createSafeStorage();

  initTheme();
  initImageSkeletons();
  initFormSubmitState();
  initCardReveal();

  function initTheme() {
    const saved = storage.get(STORAGE_KEY);
    const systemDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
    const initial = saved || (systemDark ? "dark" : "light");
    applyTheme(initial);

    if (themeToggle) {
      themeToggle.addEventListener("click", () => {
        const current = document.documentElement.getAttribute("data-theme") || "light";
        const next = current === "dark" ? "light" : "dark";
        applyTheme(next);
        storage.set(STORAGE_KEY, next);
      });
    }
  }

  function applyTheme(theme) {
    document.documentElement.setAttribute("data-theme", theme);
    if (!themeToggle) {
      return;
    }
    const dark = theme === "dark";
    themeToggle.textContent = dark ? "Тема: тёмная" : "Тема: светлая";
    themeToggle.setAttribute("aria-label", dark ? "Переключить на светлую тему" : "Переключить на тёмную тему");
  }

  function initImageSkeletons() {
    const images = document.querySelectorAll(".component-thumb, .component-detail-image");
    images.forEach((img) => {
      if (!(img instanceof HTMLImageElement)) {
        return;
      }

      if (img.complete && img.naturalWidth > 0) {
        img.classList.add("media-loaded");
        return;
      }

      img.classList.add("media-skeleton");
      const onDone = () => {
        img.classList.remove("media-skeleton");
        img.classList.add("media-loaded");
      };
      img.addEventListener("load", onDone, { once: true });
      img.addEventListener("error", onDone, { once: true });
    });
  }

  function initFormSubmitState() {
    const forms = document.querySelectorAll("form");
    forms.forEach((form) => {
      form.addEventListener("submit", () => {
        if (form.classList.contains("is-submitting")) {
          return;
        }
        form.classList.add("is-submitting");

        const submitButtons = form.querySelectorAll("button[type='submit']");
        submitButtons.forEach((button) => {
          if (!(button instanceof HTMLButtonElement)) {
            return;
          }
          if (!button.dataset.originalText) {
            button.dataset.originalText = button.textContent || "";
          }
          button.disabled = true;
          button.textContent = "Загрузка...";
        });
      });
    });
  }

  function initCardReveal() {
    const cards = document.querySelectorAll(".grid > .card");
    if (!cards.length) {
      return;
    }

    const canObserve = "IntersectionObserver" in window;
    cards.forEach((card) => card.classList.add("reveal-item"));

    if (!canObserve) {
      cards.forEach((card) => card.classList.add("visible"));
      return;
    }

    const observer = new IntersectionObserver(
      (entries, obs) => {
        entries.forEach((entry) => {
          if (!entry.isIntersecting) {
            return;
          }
          entry.target.classList.add("visible");
          obs.unobserve(entry.target);
        });
      },
      { threshold: 0.1, rootMargin: "0px 0px -30px 0px" }
    );

    cards.forEach((card) => observer.observe(card));
  }

  function createSafeStorage() {
    return {
      get(key) {
        try {
          return window.localStorage.getItem(key);
        } catch (e) {
          return null;
        }
      },
      set(key, value) {
        try {
          window.localStorage.setItem(key, value);
        } catch (e) {
          // ignore
        }
      }
    };
  }
})();
