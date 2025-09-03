package com.product.service;

import com.product.entity.Signup;

public interface SignupService {
    void saveUser(Signup signup);
    Signup findByEmailAndPassword(String email, String password);
    boolean existsByEmail(String email); // Modify this to check only email
    Signup findByEmail(String email);

}
