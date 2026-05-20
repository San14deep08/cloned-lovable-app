package com.sandeep.lovable_clone.service.imp;

import com.sandeep.lovable_clone.dto.member.AcceptMemberRequest;
import com.sandeep.lovable_clone.dto.member.InvitedMemberRequest;
import com.sandeep.lovable_clone.dto.member.MemberResponse;
import com.sandeep.lovable_clone.dto.member.UpdateMemberRoleRequest;
import com.sandeep.lovable_clone.entity.Project;
import com.sandeep.lovable_clone.entity.ProjectMember;
import com.sandeep.lovable_clone.entity.ProjectMemberId;
import com.sandeep.lovable_clone.entity.User;
import com.sandeep.lovable_clone.enums.InviteStatus;
import com.sandeep.lovable_clone.error.ResourceNotFoundException;
import com.sandeep.lovable_clone.mapper.ProjectMemberMapper;
import com.sandeep.lovable_clone.repository.ProjectMemberRepository;
import com.sandeep.lovable_clone.repository.ProjectRepository;
import com.sandeep.lovable_clone.repository.UserRepository;
import com.sandeep.lovable_clone.security.AuthUtil;
import com.sandeep.lovable_clone.service.ProjectMemberService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class ProjectMemberServiceImpl implements ProjectMemberService {

    ProjectMemberRepository projectMemberRepository;
    ProjectRepository projectRepository;
    ProjectMemberMapper projectMemberMapper;
    UserRepository userRepository;
    AuthUtil authUtil;

    @Override
    @PreAuthorize("@security.canViewMembers(#projectId)")
    public List<MemberResponse> getProjectMembers(Long projectId) {
        Long userId=authUtil.getCurrentUserId();
        System.out.println(projectId+" "+userId);
        Project project = findAccessibleProjectById(projectId, userId);
        return findAllProjectMemberByProjectId(projectId).stream()
                .map(projectMemberMapper::toMemberResponseFromProjectMember).toList();
    }

    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")
    public MemberResponse inviteMember(Long projectId, InvitedMemberRequest request) {
        Long userId=authUtil.getCurrentUserId();
        Project project = findAccessibleProjectById(projectId, userId);
        User invitee= userRepository.findByUsername(request.username()).orElseThrow();
        if (invitee.getId().equals(userId)) {
            throw new RuntimeException("Not Allowed to yourself");
        }

        ProjectMemberId projectMemberId = new ProjectMemberId(projectId, invitee.getId());
        if (projectMemberRepository.existsById(projectMemberId))
            throw new RuntimeException("Invitee already exists");
        ProjectMember projectMember= ProjectMember.builder()
                .id(projectMemberId)
                .projectRole(request.role())
                .project(project)
                .user(invitee)
                .invitedAt(Instant.now())
                .build();
        projectMember=projectMemberRepository.save(projectMember);
        return  projectMemberMapper.toMemberResponseFromProjectMember(projectMember);
    }

    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")
    public MemberResponse updateMemberRole(Long projectId, Long memberId, UpdateMemberRoleRequest request) {
        Long userId=authUtil.getCurrentUserId();
        Project project=findAccessibleProjectById(projectId, userId);
        List<ProjectMember> projectMembers = findAllProjectMemberByProjectId(projectId);

        ProjectMember projectMember= projectMembers.stream()
                .filter(Member->Member.getId().getUserId()==memberId).findFirst().orElseThrow();
        projectMember.setProjectRole(request.role());
        projectMember=projectMemberRepository.save(projectMember);
        return projectMemberMapper.toMemberResponseFromProjectMember(projectMember);

    }

    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")
    public void removeProjectMember(Long projectId, Long memberId) {
        Long userId=authUtil.getCurrentUserId();
        Project project=findAccessibleProjectById(projectId, userId);
        if(project==null)
            throw  new RuntimeException("You are not owner of this project so you can not delete the member of this proejct");

       ProjectMemberId projectMemberId = new ProjectMemberId(projectId, memberId);
        if (!projectMemberRepository.existsById(projectMemberId))
            throw new RuntimeException("Member does not exist...");
        projectMemberRepository.deleteById(projectMemberId);
    }

    @Override
    public MemberResponse inviteResponseMember(Long projectId, AcceptMemberRequest request, Long memberId) {
//        ProjectMemberId projectMemberId = new ProjectMemberId(projectId, memberId);
//        if(!projectMemberRepository.existsById(projectMemberId))
//            throw new RuntimeException("You  not invited...");
//        ProjectMember projectMember= projectMemberRepository.findById(projectMemberId).orElseThrow();
//        if(request.status().equals(InviteStatus.ACCEPTED))
//            projectMember.setAcceptedAt(Instant.now());
//        if (request.status().equals(InviteStatus.REJECTED))
//            return
//        projectMember=projectMemberRepository.save(projectMember);
//        return projectMemberMapper.toMemberResponseFromProjectMember(projectMember);
        return null;
    }

    //INTERNAL METHOD
    private Project findAccessibleProjectById(Long id,Long userId) {

        return projectRepository.findAccessibleProjectById(id, userId)
                .orElseThrow(()-> new ResourceNotFoundException("Project",id.toString()));
    }

    private List<ProjectMember>findAllProjectMemberByProjectId(Long projectId) {
        return projectMemberRepository.findByIdProjectId(projectId);
    }
}

