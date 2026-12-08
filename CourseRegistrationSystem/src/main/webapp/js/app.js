$(function () {
    $(".needs-validation").on("submit", function (event) {
        let valid = true;
        $(this).find("[required]").each(function () {
            if (!$(this).val().trim()) {
                $(this).css("border-color", "#dc2626");
                valid = false;
            } else {
                $(this).css("border-color", "#cbd5e1");
            }
        });
        const email = $(this).find('input[name="email"]');
        if (email.length && !/^[^@]+@[^@]+\.[^@]+$/.test(email.val())) {
            email.css("border-color", "#dc2626");
            valid = false;
        }
        const password = $(this).find('input[name="password"]');
        if (password.length && password.val().length > 0 && password.val().length < 6) {
            password.css("border-color", "#dc2626");
            valid = false;
        }
        const mobile = $(this).find('input[name="mobile"]');
        if (mobile.length && !/^\d{10,15}$/.test(mobile.val())) {
            mobile.css("border-color", "#dc2626");
            valid = false;
        }
        if (!valid) {
            event.preventDefault();
            $("#formError").text("Please correct the highlighted fields.");
        }
    });

    $(".register-course").on("click", function () {
        const courseId = $(this).data("course-id");
        $.get($("body").data("context") + "/api/seats", {courseId: courseId})
            .done(function (data) {
                if (data.found && data.available > 0) {
                    $("#course-form-" + courseId).submit();
                } else {
                    alert("No seats are currently available.");
                }
            });
    });

    $(".course-card").hide().fadeIn(350);
});
