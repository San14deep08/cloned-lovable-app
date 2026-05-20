package com.sandeep.lovable_clone.service.imp;

import com.sandeep.lovable_clone.dto.auth.UserProfileResponse;
import com.sandeep.lovable_clone.service.UserService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal=true)
public class UserServiceImpl implements UserService {
    @Override
    public UserProfileResponse getProfile(Long id) {
        return null;
    }
}
