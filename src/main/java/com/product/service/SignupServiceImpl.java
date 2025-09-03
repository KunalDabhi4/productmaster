package com.product.service;

import com.product.entity.Signup;
import com.product.repository.SignupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SignupServiceImpl implements SignupService {

    @Autowired
    private SignupRepository signupRepository;

    @Override
    public void saveUser(Signup signup) {
        signupRepository.save(signup);
    }

    @Override
    public Signup findByEmailAndPassword(String email, String password) {
        return signupRepository.findByEmailAndPassword(email, password);
    }

    // Modified to check only for email duplication
    @Override
    public boolean existsByEmail(String email) {
        return signupRepository.existsByEmail(email);
    }
    
    @Override
    public Signup findByEmail(String email) {
        return signupRepository.findByEmail(email);
    }

}
