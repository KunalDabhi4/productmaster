<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>

<html class="loading" lang="en" data-textdirection="ltr">
<!-- BEGIN: Head-->

<head>
  <meta charset="utf-8">
  <meta http-equiv="X-UA-Compatible" content="IE=edge">
  <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, shrink-to-fit=no">
  <title>Emerging Five - Login</title>
  <link rel="icon" type="image/x-icon" href="assets/custom/images/favicon.png" />

  <!-- BEGIN: Custom CSS-->
  <link rel="stylesheet" type="text/css" href="assets/custom/css/imports.css">
  <link rel="stylesheet" type="text/css" href="assets/custom/css/login.css">

  <!-- END: Custom CSS--> 
</head>
<!-- END: Head-->

<!-- BEGIN: Body-->

<body class="horizontal-layout horizontal-menu navbar-sticky footer-fixed" data-open="hover" data-menu="horizontal-menu" data-col="">

  <!-- BEGIN: Content-->
  <div class="app-content content">
    <div class="content-overlay"></div>
    <div class="header-navbar-shadow"></div>
    <div class="content-wrapper">
      <div class="content-header row"></div>
      <div class="content-body">
        <div class="auth-wrapper auth-v2">
          <div class="auth-inner row m-0">
           
            <!-- Left Text-->
            <div class="col-xl-8 col-lg-6 col-sm-6 pl-0 pr-0 ">
              <img class="img-fluid" src="assets/custom/images/bg1.jpg" alt="Login"/>
            </div>
            <!-- /Left Text-->
            
            <!-- Login-->
            <div class="d-flex col-xl-4 col-lg-6 col-sm-6 auth-bg pt-120">
              <div class="col-xl-12 col-lg-12 col-sm-12 px-xl-2 mb-110">
                <div class="text-center border-bottom">
                    <img src="assets/custom/images/logo_01.png"  alt="logo" width="150">                                      
                </div>
                <form name="loginForm" class="m-t-5 loginforms" onsubmit="return validateForm()">
                  <div class="form">                       
                    <div class="form-group">
                      <label class="form-label">User Name</label>                  
                      <div class="input-group ">
                        <div class="input-group-prepend ">
                          <span class="input-group-text "><i class="fas fa-user"></i></span>
                        </div>
                        <input type="text" id="username" class="form-control" placeholder="Enter User Name">
                      </div>
                    </div>

                    <div class="form-group">
                      <label class="form-label">Email Id</label>                  
                      <div class="input-group ">
                        <div class="input-group-prepend ">
                          <span class="input-group-text "><i class="fas fa-user"></i></span>
                        </div>
                        <input type="email" id="email" class="form-control" placeholder="Enter Email Id">
                      </div>
                    </div>

                    <div class="form-group">
                      <div class="d-flex justify-content-between">
                        <label for="login-password">Password</label>
                      </div>                   
                      <div class="input-group ">
                        <div class="input-group-prepend ">
                          <span class="input-group-text "><i class="fas fa-key"></i></span>
                        </div>
                        <input type="password" id="password" class="form-control" placeholder="Enter Password">
                      </div>
                    </div>

                    <div class="form-group">
                      <div class="d-flex justify-content-between">
                        <label for="login-password">Confirm Password</label>
                      </div>                   
                      <div class="input-group ">
                        <div class="input-group-prepend ">
                          <span class="input-group-text "><i class="fas fa-key"></i></span>
                        </div>
                        <input type="password" id="confirmPassword" class="form-control" placeholder="Enter Confirm Password">
                      </div>
                    </div>                 
                    <button type="submit" class="btn btn-primary btn-block" href="index.html"><i class="fas fa-save m-r-5"></i>Save</button>                
                    <a class="btn btn-danger btn-block" href="index.html"><i class="fas fa-undo-alt m-r-5"></i>Cancel</a>                 
                  </div>
                </form>
              </div>
            </div>
            <!-- /Login-->
          </div>
        </div>
      </div>
    </div>
  </div>
  <!-- END: Content-->

  <!-- BEGIN: Vendor JS-->
  <script src="assets/vendors/js/vendors.min.js"></script>
  <!-- BEGIN Vendor JS-->

  <!-- BEGIN: Theme JS-->
  <script src="assets/js/core/app-menu.min.js"></script>
  <script src="assets/js/core/app.min.js"></script>
  <script src="assets/js/scripts/customizer.min.js"></script>
  <!-- END: Theme JS-->

  <!-- BEGIN: Page JS-->
  <script src="assets/custom/plugins/bootstrap-select/bootstrap-select.js"></script>
  <!-- END: Page JS-->
  <script src="assets/custom/js/custom.js"></script>

  <script>
    //  document.getElementById('username').addEventListener('input', function(event) {
    // //         // Only allow alphabetic characters
    // //         const value = event.target.value;
    // //         event.target.value = value.replace(/[^a-zA-Z]/g, '');
    // //         if (value.length > 15) {
    // //     value = value.slice(0, 15); // Trim the value to 15 characters
    // // }
    // // event.target.value = value;

    // //     });

        document.getElementById('username').addEventListener('input',function(){
    const user=this.value;
    document.getElementById('username').addEventListener('input', function () {
        let username = this.value;
        
        if (username.length > 15) {
            this.value = username.slice(0, 15);
        }
        // Allow only numeric values
        this.value = this.value.replace(/[^a-zA-Z]/g, '');
    });
    const updateuser=user.replace(/[^a-zA-Z]/g, '');
    this.value=updateuser;

});



    function validateForm() {

      let isValid = true;
      
      let errorMessages = [];

      // Get form values
      const username = document.getElementById('username').value;
      const email = document.getElementById('email').value;
      const password = document.getElementById('password').value;
      const confirmPassword = document.getElementById('confirmPassword').value;

      
      if (username.trim() === '') {
        errorMessages.push('Username is required.');
        isValid = false;
      }

      // Email validation
      const emailRegex = /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,6}$/;
      if (!emailRegex.test(email)) {
        errorMessages.push('Please enter a valid email address.');
        isValid = false;
      }

      // Password validation
      if (password.length < 6) {
        errorMessages.push('Password must be at least 6 characters long.');
        isValid = false;
      }

      // Confirm Password validation
      if (confirmPassword !== password) {
        errorMessages.push('Passwords do not match.');
        isValid = false;
      }

      // If validation fails
      if (!isValid) {
        alert(errorMessages.join('\n'));
        return false; 
      }

      
      alert('Registration successful! Redirecting to login page...');
      // window.location.href = 'login.html'; 

      return true;
    }
  </script>

</body>


</html>
