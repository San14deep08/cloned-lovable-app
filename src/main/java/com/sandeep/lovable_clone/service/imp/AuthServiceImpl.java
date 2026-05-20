package com.sandeep.lovable_clone.service.imp;

import com.sandeep.lovable_clone.dto.auth.AuthResponse;
import com.sandeep.lovable_clone.dto.auth.LoginRequest;
import com.sandeep.lovable_clone.dto.auth.SignupRequest;

import com.sandeep.lovable_clone.entity.User;
import com.sandeep.lovable_clone.entity.UserPrincipal;
import com.sandeep.lovable_clone.error.BadRequestException;
import com.sandeep.lovable_clone.mapper.UserMapper;
import com.sandeep.lovable_clone.repository.UserRepository;
import com.sandeep.lovable_clone.security.AuthUtil;
import com.sandeep.lovable_clone.service.AuthService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal=true)
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    AuthUtil authUtil;
    AuthenticationManager manager;


    @Override
    public AuthResponse signup(SignupRequest signupRequest) {
        userRepository.findByUsername(signupRequest.username())
                .ifPresent(user->{
                    throw new BadRequestException("Username is already exists with username " + signupRequest.username());
                });

        User user=userMapper.toEntity(signupRequest);
        System.out.println(user.getPassword()+" "+user.getUsername());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
         user=userRepository.save(user);
         return new AuthResponse( authUtil.generateJwtToken(user),userMapper.toUserprofileResponse(user));

    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        System.out.println("request came here...");
        Authentication authentication=manager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.username(),loginRequest.password()));

        if(authentication.isAuthenticated()){
            System.out.println("Authentication Success");
            UserPrincipal principal=(UserPrincipal) authentication.getPrincipal();
            User user=principal.getUser();
            return new AuthResponse( authUtil.generateJwtToken(user),userMapper.toUserprofileResponse(user));
        }
        throw new UsernameNotFoundException("Invalid username or password");

    }

}
