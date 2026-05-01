package com.nexacity.server.controller;

import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.dto.response.UploadResultDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/upload")
@RequiredArgsConstructor
public class FileUploadController {

    @Value("${nexacity.upload.dir:/uploads}")
    private String uploadDir;

    @Value("${nexacity.upload.base-url:http://localhost:8080}")
    private String baseUrl;

    private static final long MAX_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final java.util.Set<String> ALLOWED_TYPES = java.util.Set.of(
        "image/jpeg", "image/png", "image/webp"
    );

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<UploadResultDto>> upload(
            @RequestParam("file")   MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "general") String folder,
            Authentication auth) {

        // Валидация
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Файл пустой"));
        }
        if (file.getSize() > MAX_SIZE) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Файл слишком большой (макс. 10 МБ)"));
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Разрешены только JPEG, PNG, WebP"));
        }

        // Безопасное имя файла
        String ext      = getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + "." + ext;
        String userId   = auth.getName();

        try {
            // Создать папку: /uploads/{folder}/{userId}/
            Path dir = Paths.get(uploadDir, folder, userId);
            Files.createDirectories(dir);

            Path dest = dir.resolve(filename);
            file.transferTo(dest);

            // Публичный URL
            String url = baseUrl + "/uploads/" + folder + "/" + userId + "/" + filename;

            log.info("File uploaded: {} by userId={}", url, userId);

            UploadResultDto result = new UploadResultDto();
            result.url      = url;
            result.filename = filename;
            result.size     = file.getSize();
            result.type     = contentType;

            return ResponseEntity.ok(ApiResponse.ok(result));

        } catch (IOException e) {
            log.error("Upload failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("Ошибка сохранения файла"));
        }
    }

    // Удалить файл (только свои)
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> delete(
            @RequestParam String url,
            Authentication auth) {
        String userId = auth.getName();
        // Проверяем что файл принадлежит пользователю
        if (!url.contains("/" + userId + "/")) {
            return ResponseEntity.status(403)
                .body(ApiResponse.error("Нет доступа"));
        }
        String relativePath = url.replace(baseUrl + "/uploads/", "");
        Path filePath = Paths.get(uploadDir, relativePath);
        try {
            Files.deleteIfExists(filePath);
            return ResponseEntity.ok(ApiResponse.ok(null));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                .body(ApiResponse.error("Ошибка удаления"));
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "jpg";
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}

// ════════════════════════════════════════════════════════
// UploadResultDto.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.dto.response;

import lombok.Data;

@Data
public class UploadResultDto {
    public String url;
    public String filename;
    public long   size;
    public String type;
}

// ════════════════════════════════════════════════════════
// application.yml — добавить конфиг загрузки
// ════════════════════════════════════════════════════════
/*
spring:
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB
      max-request-size: 15MB

nexacity:
  upload:
    dir: /uploads
    base-url: ${APP_BASE_URL:http://localhost:8080}
*/

// ════════════════════════════════════════════════════════
// Nginx: добавить location для /uploads (static files)
// В docker/nginx/conf.d/api.conf добавить:
// ════════════════════════════════════════════════════════
/*
location /uploads/ {
    alias /uploads/;
    expires 30d;
    add_header Cache-Control "public, immutable";
    add_header X-Content-Type-Options nosniff;

    # Запрет исполнения
    location ~* \.(php|cgi|pl|py|asp|aspx)$ {
        return 403;
    }
}
*/
