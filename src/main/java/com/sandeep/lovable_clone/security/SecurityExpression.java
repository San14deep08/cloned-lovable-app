package com.sandeep.lovable_clone.security;

import com.sandeep.lovable_clone.enums.ProjectPermission;
import com.sandeep.lovable_clone.enums.ProjectRole;
import com.sandeep.lovable_clone.repository.ProjectMemberRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component("security")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SecurityExpression {

    ProjectMemberRepository projectMemberRepository;
    AuthUtil authUtil;

    private boolean hasPermission(Long projectId, ProjectPermission projectPermission) {
        Long userId = authUtil.getCurrentUserId();

        return projectMemberRepository.findProjectRoleByProjectIdAndUserId(projectId,userId)
                .map(role->role.getPermissions().contains(projectPermission)).orElse(false);
    }


    public boolean canViewProject(Long projectId){
        return hasPermission(projectId,ProjectPermission.VIEW);
    }

    public boolean canEditProject(Long projectId){
        return hasPermission(projectId,ProjectPermission.EDIT);
    }
    public boolean canDeleteProject(Long projectId){
        return hasPermission(projectId,ProjectPermission.DELETE);
    }

    public boolean canViewMembers(Long projectId){
        return hasPermission(projectId,ProjectPermission.VIEW_MEMBERS);
    }

    public boolean canManageMembers(Long projectId){
        return hasPermission(projectId,ProjectPermission.MANAGE_MEMBERS);
    }






















































//    public boolean canViewProject(Long projectId){
//        Long userId = authUtil.getCurrentUserId();
//
//        return projectMemberRepository.findProjectRoleByProjectIdAndUserId(projectId,userId)
////                .map(role->role.equals(ProjectRole.OWNER) || role.equals(ProjectRole.VIEWER) ||
////                        role.equals(ProjectRole.EDITOR)).orElse(false);
//        //OR
//                .map(role->role.getPermissions().contains(ProjectPermission.VIEW)).orElse(false);
//    }
//
//    public boolean canEditProject(Long projectId){
//        Long userId = authUtil.getCurrentUserId();
//        return projectMemberRepository.findProjectRoleByProjectIdAndUserId(projectId,userId)
//                .map(role->
//                        //role.equals(ProjectRole.OWNER) || role.equals(ProjectRole.EDITOR)).orElse(false);
//                        role.getPermissions().contains(ProjectPermission.EDIT)).orElse(false);
//
//    }

}
