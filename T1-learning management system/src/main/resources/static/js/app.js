document.addEventListener("DOMContentLoaded", function () {
    const timerEl = document.getElementById("quiz-timer");
    if (timerEl) {
        let minutes = parseInt(timerEl.dataset.minutes || "15", 10);
        let seconds = minutes * 60;
        const form = document.getElementById("quiz-form");

        const interval = setInterval(function () {
            const mins = Math.floor(seconds / 60);
            const secs = seconds % 60;
            timerEl.textContent = mins + ":" + (secs < 10 ? "0" : "") + secs;
            if (seconds <= 0) {
                clearInterval(interval);
                if (form) form.submit();
            }
            seconds--;
        }, 1000);
    }
});
