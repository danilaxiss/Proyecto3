(() => {
  const navToggle = document.getElementById("navToggle");
  const primaryNav = document.getElementById("primaryNav");

  if (navToggle && primaryNav) {
    navToggle.addEventListener("click", () => {
      const isOpen = primaryNav.classList.toggle("app-nav--open");
      navToggle.setAttribute("aria-expanded", isOpen);
    });
  }
})();
