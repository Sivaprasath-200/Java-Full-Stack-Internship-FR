function markAllPicked() {
    document.querySelectorAll('.picked-qty-input').forEach(input => {
        const max = input.getAttribute('max');
        if (max) input.value = max;
    });
}
