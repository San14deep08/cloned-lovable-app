package com.sandeep.lovable_clone.mapper;

import com.sandeep.lovable_clone.dto.auth.SignupRequest;
import com.sandeep.lovable_clone.dto.auth.UserProfileResponse;
import com.sandeep.lovable_clone.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {


    User toEntity(SignupRequest signupRequest);

    UserProfileResponse toUserprofileResponse(User user);
}
