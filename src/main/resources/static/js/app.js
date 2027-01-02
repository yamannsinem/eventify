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

    document.querySelectorAll("[data-range-for]").forEach(function (box) {
        var select = document.getElementById(box.dataset.rangeFor);
        var sync = function () {
            box.hidden = select.value !== "range";
            box.querySelectorAll("input").forEach(function (input) {
                input.disabled = box.hidden;
            });
        };
        select.addEventListener("change", sync);
        sync();
    });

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

    var seatForm = document.getElementById("seat-form");
    var holdButton = document.getElementById("hold-button");
    if (seatForm && holdButton) {
        var updateSelection = function () {
            var checked = Array.from(seatForm.querySelectorAll(".seat-input:checked"));
            var picked = checked.map(function (input) {
                return input.value;
            });
            var total = checked.reduce(function (sum, input) {
                return sum + Number(input.dataset.price);
            }, 0);
            document.getElementById("selected-seats").textContent = picked.length ? picked.join(", ") : "-";
            document.getElementById("selected-total").textContent = "₺" + total;
            holdButton.disabled = picked.length === 0;
        };
        seatForm.addEventListener("change", function (event) {
            if (seatForm.querySelectorAll(".seat-input:checked").length > 4) {
                event.target.checked = false;
                document.getElementById("seat-hint").textContent = "Tek seferde en fazla 4 koltuk seçebilirsin.";
            }
            updateSelection();
        });
        updateSelection();
    }

    var timer = document.getElementById("hold-timer");
    if (timer) {
        var secondsLeft = Number(timer.dataset.seconds);
        var intervalId = null;
        var showTime = function () {
            var minutes = String(Math.floor(secondsLeft / 60)).padStart(2, "0");
            var seconds = String(secondsLeft % 60).padStart(2, "0");
            timer.textContent = minutes + ":" + seconds;
            if (secondsLeft <= 0) {
                clearInterval(intervalId);
                document.getElementById("pay-button").disabled = true;
                document.getElementById("timer-expired").hidden = false;
                return;
            }
            secondsLeft--;
        };
        showTime();
        intervalId = setInterval(showTime, 1000);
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
