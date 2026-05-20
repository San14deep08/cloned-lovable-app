package com.sandeep.lovable_clone.service.imp;

import com.sandeep.lovable_clone.dto.project.FileContentResponse;
import com.sandeep.lovable_clone.dto.project.FileNode;
import com.sandeep.lovable_clone.service.FileService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal=true)
public class FileServiceImpl implements FileService {
    @Override
    public List<FileNode> getFileTree(Long projectId, Long userId) {
        return List.of();
    }

    @Override
    public FileContentResponse getFileContent(Long projectId, String path, Long userId) {
        return null;
    }
}
