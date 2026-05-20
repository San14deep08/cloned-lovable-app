package com.sandeep.lovable_clone.mapper;

import com.sandeep.lovable_clone.dto.member.MemberResponse;
import com.sandeep.lovable_clone.entity.ProjectMember;
import com.sandeep.lovable_clone.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ProjectMemberMapper {
    // but spring boot will automatically create the bean for us
    // we do not require to create
   // ProjectMemberMapper INSTANCE = Mappers.getMapper(ProjectMemberMapper.class);

    @Mapping(target = "role", constant = "OWNER")
    MemberResponse toMemberResponseFromOwner(User user);
    @Mapping(source = "id.userId",target = "id")
    @Mapping(source = "projectRole",target = "role")
    @Mapping(source = "user.username",target = "username")
    @Mapping(source = "user.name",target = "name")
    MemberResponse toMemberResponseFromProjectMember(ProjectMember projectMember);
}
