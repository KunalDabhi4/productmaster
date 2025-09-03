$(document).ready(function () {

  $("#username").on("keypress", function (e) {
    var charCode = e.which;
    var currentVal = $(this).val();

    if (
      ((charCode >= 65 && charCode <= 90) || (charCode >= 97 && charCode <= 122)) &&
      currentVal.length < 20
    ) {
      return true;
    } else {
      return false;
    }
  });

  $("#password, #confirmPassword").on("keypress", function (e) {
    if ($(this).val().length >= 6) {
      e.preventDefault();
    }
  });

  $(".btn-primary").click(function (e) {
    e.preventDefault();

    var username = $("#username").val().trim();
    var email = $("#email").val().trim();
    var password = $("#password").val();
    var confirmPassword = $("#confirmPassword").val();

    var usernamePattern = /^[A-Za-z]{2,20}$/;
    if (!usernamePattern.test(username)) {
      alert("Username must be 2 to 20 alphabetic characters only.");
      $("#username").val('');
      return;
    }

    var emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailPattern.test(email)) {
      alert("Please enter a valid email address.");
      $("#email").val('');
      return;
    }

    var passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[\W_]).{6}$/;
    if (password.length !== 6 || !passwordPattern.test(password)) {
      alert("Password must be exactly 6 characters and include uppercase, lowercase, number, and special character.");
      $("#password").val('');
      $("#confirmPassword").val('');
      return;
    }

    // Confirm password check
    if (password !== confirmPassword) {
      alert("Passwords do not match.");
      $("#confirmPassword").val('');
      return;
    }

    var signupData = {
      username: username,
      email: email,
      password: password
    };

    $.ajax({
      url: "/signup/save",
      type: "POST",
      contentType: "application/json",
      data: JSON.stringify(signupData),
      success: function () {
        alert("Signup successful!");
        window.location.href = "/index"; 
      },
	  error: function (xhr) {
	    if (xhr.status === 409 && xhr.responseText === "Email already used") {
	      alert("Email already used.");
	      $("#email").val('');
	    } else {
	      alert("Signup failed. Try again.");
	    }
	  }
    });
  });
});
