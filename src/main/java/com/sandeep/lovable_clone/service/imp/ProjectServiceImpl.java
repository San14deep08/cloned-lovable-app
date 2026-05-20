package com.sandeep.lovable_clone.service.imp;

import com.sandeep.lovable_clone.dto.project.ProjectRequest;
import com.sandeep.lovable_clone.dto.project.ProjectResponse;
import com.sandeep.lovable_clone.dto.project.ProjectSummaryResponse;
import com.sandeep.lovable_clone.entity.Project;
import com.sandeep.lovable_clone.entity.ProjectMember;
import com.sandeep.lovable_clone.entity.ProjectMemberId;
import com.sandeep.lovable_clone.entity.User;
import com.sandeep.lovable_clone.enums.ProjectRole;
import com.sandeep.lovable_clone.error.BadRequestException;
import com.sandeep.lovable_clone.error.ResourceNotFoundException;
import com.sandeep.lovable_clone.mapper.ProjectMapper;
import com.sandeep.lovable_clone.repository.ProjectMemberRepository;
import com.sandeep.lovable_clone.repository.ProjectRepository;
import com.sandeep.lovable_clone.repository.UserRepository;
import com.sandeep.lovable_clone.security.AuthUtil;
import com.sandeep.lovable_clone.service.ProjectService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal=true)
public class ProjectServiceImpl implements ProjectService {
    ProjectRepository projectRepository;
    UserRepository userRepository;
    ProjectMapper projectMapper;
    ProjectMemberRepository projectMemberRepository;
    AuthUtil authUtil;
    SubscriptionServiceImpl subscriptionService;

    @Override
    public List<ProjectSummaryResponse> getUserProjects() {
        Long userId = authUtil.getCurrentUserId();
        List<Project>projects= projectRepository.findAllAccessibleByUser(userId);

        return projectMapper.toProjectSummaryResponses(projects);

//        return  projects.stream()
//                .map(projectMapper::toProjectSummaryResponse)
//                .toList();
    }

    @Override
    @PreAuthorize("@security.canViewProject(#projectId)")
    public ProjectResponse getProjectById(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        Project project= findAccessibleProjectById(projectId,userId);
        return projectMapper.toProjectResponse(project);
    }

    @Override
    public ProjectResponse createProject(ProjectRequest projectRequest) {
        if(!subscriptionService.canCreateNewProject())
            throw new BadRequestException("You can't create new project with existing plan, upgrade plan");

        Long userId = authUtil.getCurrentUserId();
      //  User owner = userRepository.findById(userId).orElseThrow();
        //this will not call db it will inject the proxy object in future
        //if we call any property of owner then it will make db call
        User owner= userRepository.getReferenceById(userId);
        Project project= Project.builder()
                .name(projectRequest.name())
                .isPublic(false)
                .build();
       project= projectRepository.save(project);

       ProjectMemberId projectMemberId = new ProjectMemberId(project.getId(), owner.getId());
        ProjectMember projectMember= ProjectMember.builder()
                .id(projectMemberId)
                .projectRole(ProjectRole.OWNER)
                .invitedAt(Instant.now())
                .acceptedAt(Instant.now())
                .project(project)
                .user(owner)
                .build();
        projectMemberRepository.save(projectMember);
        return projectMapper.toProjectResponse(project);
    }

    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public ProjectResponse updateProject(Long id, ProjectRequest projectRequest) {
        Long userId = authUtil.getCurrentUserId();
        Project project= findAccessibleProjectById(id,userId);
        project.setName(projectRequest.name());
        project= projectRepository.save(project);
        return projectMapper.toProjectResponse(project);
    }

    @Override
    @PreAuthorize("@security.canDeleteProject(#projectId)")
    public void softDelete(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        Project project= findAccessibleProjectById(projectId,userId);
        project.setDeletedAt(Instant.now());
        projectRepository.save(project);
    }

    //INTERNAL METHOD
    private Project findAccessibleProjectById(Long id, Long userId) {
        return projectRepository.findAccessibleProjectById(id,userId)
                .orElseThrow(()->new ResourceNotFoundException("Project",id.toString()));
    }
}
