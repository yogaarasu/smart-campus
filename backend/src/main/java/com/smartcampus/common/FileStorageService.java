package com.smartcampus.common;

import com.smartcampus.common.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Stores validated images under a random server-side name (never trusts the client filename). */
@Service
public class FileStorageService {
    private static final Map<String, String> TYPES = Map.of("image/jpeg", ".jpg", "image/png", ".png");
    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String dir) throws IOException {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public String saveImage(MultipartFile f) {
        String ext = TYPES.get(f.getContentType());
        if (f.isEmpty() || ext == null) throw ApiException.badRequest("Upload a JPG or PNG image");
        try {
            byte[] head = f.getBytes();
            boolean png = head.length > 4 && (head[0] & 0xFF) == 0x89 && head[1] == 'P';
            boolean jpg = head.length > 3 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8;
            if (!png && !jpg) throw ApiException.badRequest("File content is not a valid image");
            String name = UUID.randomUUID() + (png ? ".png" : ".jpg");
            Files.write(root.resolve(name), head);
            return name;
        } catch (IOException e) {
            throw new ApiException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "Could not save file");
        }
    }

    public Path resolve(String name) {
        if (name == null || name.contains("/") || name.contains("\\") || name.contains("..")) throw ApiException.badRequest("Invalid file");
        return root.resolve(name).normalize();
    }

    public Resource load(String name) {
        Path p = resolve(name);
        if (!Files.exists(p)) throw ApiException.notFound("File not found");
        return new FileSystemResource(p);
    }

    public byte[] bytesOrNull(String name) {
        try { return name == null ? null : Files.readAllBytes(resolve(name)); } catch (IOException e) { return null; }
    }
}
