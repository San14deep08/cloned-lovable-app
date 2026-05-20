package com.sandeep.lovable_clone.error;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(makeFinal = true,level = AccessLevel.PRIVATE)
@Getter
@RequiredArgsConstructor
public class ResourceNotFoundException extends RuntimeException{
    String resourceName;
    String resourceId;
}
