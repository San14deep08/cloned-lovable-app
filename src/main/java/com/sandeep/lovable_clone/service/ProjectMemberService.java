package com.sandeep.lovable_clone.service;

import com.sandeep.lovable_clone.dto.member.AcceptMemberRequest;
import com.sandeep.lovable_clone.dto.member.InvitedMemberRequest;
import com.sandeep.lovable_clone.dto.member.MemberResponse;
import com.sandeep.lovable_clone.dto.member.UpdateMemberRoleRequest;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface ProjectMemberService {
     List<MemberResponse> getProjectMembers(Long projectId);

     MemberResponse inviteMember(Long projectId, InvitedMemberRequest request);

     MemberResponse updateMemberRole(Long projectId, Long memberId, UpdateMemberRoleRequest request);

     void removeProjectMember(Long projectId, Long memberId);

    MemberResponse inviteResponseMember(Long projectId, AcceptMemberRequest request, Long memberId);
}
