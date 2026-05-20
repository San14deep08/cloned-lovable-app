package com.sandeep.lovable_clone.controller;

import com.sandeep.lovable_clone.dto.project.ProjectRequest;
import com.sandeep.lovable_clone.dto.project.ProjectResponse;
import com.sandeep.lovable_clone.dto.project.ProjectSummaryResponse;
import com.sandeep.lovable_clone.service.ProjectService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.Delegate;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping(path = "/api/projects")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProjectController {
    ProjectService projectService;

    @GetMapping
    public ResponseEntity<List<ProjectSummaryResponse>>getMyProjects(){

        System.out.println("comming here");
        return ResponseEntity.ok(projectService.getUserProjects());
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id){

        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @PostMapping
    public  ResponseEntity<ProjectResponse>createProject(@RequestBody @Valid ProjectRequest projectRequest){

        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(projectRequest));
    }

    @PatchMapping(path = "/{id}")
    public  ResponseEntity<ProjectResponse>updateProject(@PathVariable Long id, @RequestBody @Valid ProjectRequest projectRequest){

        return ResponseEntity.ok(projectService.updateProject(id,projectRequest));
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id){

        projectService.softDelete(id);
        return ResponseEntity.noContent().build();
    }


}
