package com.sandeep.lovable_clone.service;

import com.sandeep.lovable_clone.dto.auth.UserProfileResponse;
import org.jspecify.annotations.Nullable;

public interface UserService {
    public  UserProfileResponse getProfile(Long id);
}
