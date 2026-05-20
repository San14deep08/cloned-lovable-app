package com.sandeep.lovable_clone.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Set;

import static com.sandeep.lovable_clone.enums.ProjectPermission.*;

@RequiredArgsConstructor
@Getter
public enum ProjectRole {
//    EDITOR(Set.of(VIEW,EDIT,DELETE)),
//    VIEWER(Set.of(VIEW)),
//    OWNER(Set.of(VIEW,EDIT,DELETE,MANAGE_MEMBERS));
    //OR


    EDITOR(VIEW,EDIT,DELETE,VIEW_MEMBERS),
    VIEWER(VIEW,VIEW_MEMBERS),
    OWNER(VIEW,EDIT,DELETE,MANAGE_MEMBERS,CREATE,VIEW_MEMBERS);

    private ProjectRole(ProjectPermission... permissions){
        this.permissions=Set.of(permissions);
    }

    private final Set<ProjectPermission>permissions;
}
