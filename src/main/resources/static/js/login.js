$(document).ready(function () {
  $("#password").on("input", function () {
    var maxLength = 6;
    var currentVal = $(this).val();

    if (currentVal.length > maxLength) {
      $(this).val(currentVal.substring(0, maxLength));
    }
  });

  $("#btn-login").click(function (e) {
    e.preventDefault();

    var email = $("#username").val().trim();
    var password = $("#password").val().trim();

    if (email === "" || password === "") {
      alert("Email and Password cannot be empty.");
      return;
    }

    var loginData = {
      email: email,
      password: password
    };

    $.ajax({
      url: "/signup/login",
      type: "POST",
      contentType: "application/json",
      data: JSON.stringify(loginData),
      success: function () {
        alert("Login successful!");
        window.location.href = "/product_master"; // ✅ username session me set ho gaya
      },
      error: function (xhr) {
        var message = xhr.responseText;

        if (message === "Invalid password") {
          alert("Invalid password.");
        } else if (message === "Invalid email or password") {
          alert("Invalid email or password.");
        } else {
          alert("Login failed.");
        }

        $("#username").val("");
        $("#password").val("");
      }
    });
  });
});
