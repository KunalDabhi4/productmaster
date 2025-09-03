package com.product.repository;

import com.product.entity.Signup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SignupRepository extends JpaRepository<Signup, Integer> {

    // Find user by email and password
    Signup findByEmailAndPassword(String email, String password);

    // Check if email already exists (for duplication check)
    boolean existsByEmail(String email);

    // Optionally, you can keep existsByEmailOrUsername if needed in the future
    boolean existsByEmailOrUsername(String email, String username);
    
    Signup findByEmail(String email);

}
