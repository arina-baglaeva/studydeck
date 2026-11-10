(function () {
    var storageKey = "studydeck-theme";
    var stored = null;
    try {
        stored = window.localStorage.getItem(storageKey);
    } catch (error) {
        stored = null;
    }
    var prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
    var theme = stored === "dark" || stored === "light" ? stored : (prefersDark ? "dark" : "light");

    function apply(nextTheme) {
        document.documentElement.setAttribute("data-theme", nextTheme);
        var button = document.getElementById("theme-toggle");
        if (button) {
            button.textContent = nextTheme === "dark" ? "Светлая тема" : "Тёмная тема";
            button.setAttribute("aria-pressed", nextTheme === "dark" ? "true" : "false");
        }
    }

    apply(theme);

    document.addEventListener("DOMContentLoaded", function () {
        apply(theme);
        var button = document.getElementById("theme-toggle");
        if (!button) {
            return;
        }
        button.addEventListener("click", function () {
            theme = theme === "dark" ? "light" : "dark";
            try {
                window.localStorage.setItem(storageKey, theme);
            } catch (error) {
                // Storage may be unavailable in private mode.
            }
            apply(theme);
        });
    });
})();
