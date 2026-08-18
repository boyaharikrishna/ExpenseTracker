document.addEventListener('DOMContentLoaded', function () {
    const deleteButtons = document.querySelectorAll('.delete-btn');
    deleteButtons.forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            const confirmed = confirm('Are you sure you want to delete this expense?');
            if (!confirmed) {
                e.preventDefault();
            }
        });
    });
});