package com.example.abcxyz.service.impl;

import com.example.abcxyz.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Override
    public String uploadFile(String path, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName != null && originalFileName.contains(".") ? originalFileName.substring(originalFileName.lastIndexOf(".")) : "";

        String fileName = UUID.randomUUID().toString() + fileExtension;
        String filePath = path + File.separator + fileName;

        File dir = new File(path);
        if (!dir.exists()) {
            boolean successMkdir = dir.mkdir();
            if (!successMkdir) {
                throw new RuntimeException("Fail to create poster folder");
            }
        }

        Files.copy(file.getInputStream(), Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }

    @Override
    public InputStream getResourceFile(String path, String name) throws FileNotFoundException {
        String filePath = path + File.separator + name;

        return new FileInputStream(filePath);
    }

    @Override
    public void deleteFile(String path, String fileName) throws IOException {
        if (fileName == null || fileName.isBlank()) {
            return;
        }

        Path filePath = Paths.get(path, fileName);

        Files.deleteIfExists(filePath);
    }
}
