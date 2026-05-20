package com.sandeep.lovable_clone.mapper;

import com.sandeep.lovable_clone.dto.project.ProjectResponse;
import com.sandeep.lovable_clone.dto.project.ProjectSummaryResponse;
import com.sandeep.lovable_clone.entity.Project;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    ProjectResponse toProjectResponse(Project project);

    ProjectSummaryResponse toProjectSummaryResponse(Project project);

    List<ProjectSummaryResponse> toProjectSummaryResponses(List<Project> projects);
}
