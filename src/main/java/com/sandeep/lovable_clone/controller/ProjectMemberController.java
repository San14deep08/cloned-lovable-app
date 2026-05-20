package com.sandeep.lovable_clone.controller;

import com.sandeep.lovable_clone.dto.member.AcceptMemberRequest;
import com.sandeep.lovable_clone.dto.member.InvitedMemberRequest;
import com.sandeep.lovable_clone.dto.member.MemberResponse;
import com.sandeep.lovable_clone.dto.member.UpdateMemberRoleRequest;
import com.sandeep.lovable_clone.service.ProjectMemberService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping(path = "/api/projects/{projectId}/members")
public class ProjectMemberController {

    ProjectMemberService projectMemberService;

    @GetMapping
    public ResponseEntity<List<MemberResponse>> getProjectMembers(@PathVariable Long projectId) {

        return ResponseEntity.ok(projectMemberService.getProjectMembers(projectId));
    }

    @PostMapping
    public ResponseEntity<MemberResponse>inviteMember(
            @PathVariable Long projectId,
            @RequestBody @Valid InvitedMemberRequest request
            ){

        System.out.println(request.username()+" "+request.role());
        return ResponseEntity.status(HttpStatus.CREATED).body(projectMemberService.inviteMember(projectId,request));
    }

    @PostMapping(path = "/response")
    public ResponseEntity<MemberResponse>inviteResponseMember(@PathVariable Long projectId,
                                                      @RequestBody AcceptMemberRequest request,
                                                      @PathVariable Long memberId){
        projectMemberService.inviteResponseMember(projectId,request,memberId);
        return null;
    }

    @PatchMapping("/{memberId}")
    public ResponseEntity<MemberResponse>updateMemberRole(
            @PathVariable Long projectId,
            @PathVariable Long memberId,
            @RequestBody @Valid UpdateMemberRoleRequest request
    ){

        return ResponseEntity.ok(projectMemberService.updateMemberRole(projectId,memberId,request));
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void>deleteProjectMember(
            @PathVariable Long projectId,
            @PathVariable Long memberId
    ){

        projectMemberService.removeProjectMember(projectId,memberId);
        return ResponseEntity.noContent().build();
    }
}
