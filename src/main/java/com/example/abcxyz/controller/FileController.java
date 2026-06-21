package com.example.abcxyz.controller;

import com.example.abcxyz.dto.response.ApiResponse;
import com.example.abcxyz.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${project.poster}")
    private String path;

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @GetMapping("/{fileName}")
    public void getFile(@PathVariable("fileName") String fileName, HttpServletResponse response) throws IOException {
        InputStream fileResource = this.fileService.getResourceFile(path, fileName);

        Path filePath = Paths.get(path, fileName);
        String contentType = Files.probeContentType(filePath);
        response.setContentType(contentType);

        try (fileResource) {
            StreamUtils.copy(fileResource, response.getOutputStream());
        }
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> uploadFile(@RequestPart MultipartFile file) throws IOException {
        String fileNameUploaded = this.fileService.uploadFile(this.path, file);

        return ResponseEntity.ok(ApiResponse.success(200, "File upload successfully", "File name: " + fileNameUploaded));
    }
}
