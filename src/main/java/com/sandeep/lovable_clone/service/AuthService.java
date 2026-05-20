package com.sandeep.lovable_clone.service;

import com.sandeep.lovable_clone.dto.auth.AuthResponse;
import com.sandeep.lovable_clone.dto.auth.LoginRequest;
import com.sandeep.lovable_clone.dto.auth.SignupRequest;
import org.jspecify.annotations.Nullable;

public interface AuthService {
     AuthResponse signup(SignupRequest signupRequest);

     AuthResponse login(LoginRequest loginRequest);
}
