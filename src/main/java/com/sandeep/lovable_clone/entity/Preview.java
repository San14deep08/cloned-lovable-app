package com.sandeep.lovable_clone.entity;

import com.sandeep.lovable_clone.enums.PreviewStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Preview {
    Long id;
    Project project;
    String namespace;
    String podName;
    String previewUrl;

    PreviewStatus status;
    Instant createdAt;
    Instant terminatedAt;
    Instant startedAt;
}
