document.addEventListener("DOMContentLoaded", function () {
    var items = document.querySelectorAll(".reveal");

    if ("IntersectionObserver" in window) {
        var observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.classList.add("is-visible");
                    observer.unobserve(entry.target);
                }
            });
        }, { threshold: 0.12 });

        items.forEach(function (item) {
            observer.observe(item);
        });
    } else {
        items.forEach(function (item) {
            item.classList.add("is-visible");
        });
    }

    document.querySelectorAll(".password-toggle").forEach(function (button) {
        button.addEventListener("click", function () {
            var input = document.getElementById(button.dataset.target);
            var hidden = input.type === "password";
            input.type = hidden ? "text" : "password";
            button.textContent = hidden ? "Gizle" : "Göster";
        });
    });

    var drawerClose = document.getElementById("drawer-close");
    if (drawerClose) {
        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape") {
                window.location.href = drawerClose.href;
            }
        });
    }

    var menu = document.querySelector(".user-menu");
    if (menu) {
        document.addEventListener("click", function (event) {
            if (!menu.contains(event.target)) {
                menu.removeAttribute("open");
            }
        });
    }
});
