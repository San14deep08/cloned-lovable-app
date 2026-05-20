package com.sandeep.lovable_clone.service;

import com.sandeep.lovable_clone.dto.project.ProjectRequest;
import com.sandeep.lovable_clone.dto.project.ProjectResponse;
import com.sandeep.lovable_clone.dto.project.ProjectSummaryResponse;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface ProjectService {
     List<ProjectSummaryResponse> getUserProjects();

     ProjectResponse getProjectById(Long id);

     ProjectResponse createProject(ProjectRequest projectRequest);

     ProjectResponse updateProject(Long id, ProjectRequest projectRequest);

    void softDelete(Long id);
}
