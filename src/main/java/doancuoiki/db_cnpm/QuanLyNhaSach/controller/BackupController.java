package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.BackupSchedulerService;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.DatabaseBackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/backup")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Database Backup", description = "APIs for database backup and restore operations")
@Slf4j
public class BackupController {

    DatabaseBackupService databaseBackupService;
    BackupSchedulerService backupSchedulerService;

    @PostMapping("/create")
    @Operation(summary = "Tạo backup database", description = "Tạo file backup database MySQL và trả về thông tin file")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createBackup() {
        ApiResponse<Map<String, Object>> response = new ApiResponse<>();
        try {
            File backupFile = databaseBackupService.backupDatabase();
            
            Map<String, Object> result = new HashMap<>();
            result.put("fileName", backupFile.getName());
            result.put("filePath", backupFile.getAbsolutePath());
            result.put("fileSize", backupFile.length());
            result.put("createdAt", Instant.now());
            
            response.setStatus(200);
            response.setMessage("Backup created successfully");
            response.setData(result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to create backup", e);
            response.setStatus(500);
            response.setError("Failed to create backup: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/create-and-send")
    @Operation(summary = "Tạo backup và gửi email", description = "Tạo file backup database và gửi qua email")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createBackupAndSendEmail(
            @RequestParam(required = false) String email) {
        ApiResponse<Map<String, Object>> response = new ApiResponse<>();
        try {
            File backupFile = backupSchedulerService.performManualBackup(email);
            
            Map<String, Object> result = new HashMap<>();
            result.put("fileName", backupFile.getName());
            result.put("fileSize", backupFile.length());
            result.put("emailSentTo", email != null && !email.isEmpty() ? email : "jeweltai1210@gmail.com");
            result.put("createdAt", Instant.now());
            
            response.setStatus(200);
            response.setMessage("Backup created and email sent successfully");
            response.setData(result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to create backup and send email", e);
            response.setStatus(500);
            response.setError("Failed to create backup: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/download/{fileName}")
    @Operation(summary = "Download file backup", description = "Download file backup theo tên file")
    public ResponseEntity<Resource> downloadBackup(@PathVariable String fileName) {
        try {
            File[] backupFiles = databaseBackupService.getBackupFiles();
            File targetFile = Arrays.stream(backupFiles)
                    .filter(f -> f.getName().equals(fileName))
                    .findFirst()
                    .orElse(null);
            
            if (targetFile == null || !targetFile.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(targetFile);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + targetFile.getName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            log.error("Failed to download backup", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/list")
    @Operation(summary = "Liệt kê các file backup", description = "Lấy danh sách tất cả file backup hiện có")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listBackups() {
        ApiResponse<List<Map<String, Object>>> response = new ApiResponse<>();
        try {
            File[] backupFiles = databaseBackupService.getBackupFiles();
            
            List<Map<String, Object>> fileList = Arrays.stream(backupFiles != null ? backupFiles : new File[0])
                    .map(file -> {
                        Map<String, Object> fileInfo = new HashMap<>();
                        fileInfo.put("fileName", file.getName());
                        fileInfo.put("fileSize", file.length());
                        fileInfo.put("lastModified", Instant.ofEpochMilli(file.lastModified()));
                        return fileInfo;
                    })
                    .sorted((a, b) -> ((Instant) b.get("lastModified")).compareTo((Instant) a.get("lastModified")))
                    .toList();
            
            response.setStatus(200);
            response.setMessage("Backup list retrieved successfully");
            response.setData(fileList);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to list backups", e);
            response.setStatus(500);
            response.setError("Failed to list backups: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/restore/{fileName}")
    @Operation(summary = "Restore database từ file backup", description = "Khôi phục database từ file backup có sẵn")
    public ResponseEntity<ApiResponse<String>> restoreFromBackup(@PathVariable String fileName) {
        ApiResponse<String> response = new ApiResponse<>();
        try {
            File[] backupFiles = databaseBackupService.getBackupFiles();
            File targetFile = Arrays.stream(backupFiles)
                    .filter(f -> f.getName().equals(fileName))
                    .findFirst()
                    .orElse(null);
            
            if (targetFile == null || !targetFile.exists()) {
                response.setStatus(400);
                response.setError("Backup file not found: " + fileName);
                return ResponseEntity.badRequest().body(response);
            }
            
            databaseBackupService.restoreDatabase(targetFile);
            
            response.setStatus(200);
            response.setMessage("Database restored successfully from: " + fileName);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to restore database", e);
            response.setStatus(500);
            response.setError("Failed to restore database: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/restore/upload")
    @Operation(summary = "Restore database từ file upload", description = "Upload file backup và khôi phục database")
    public ResponseEntity<ApiResponse<String>> restoreFromUpload(@RequestParam("file") MultipartFile file) {
        ApiResponse<String> response = new ApiResponse<>();
        
        if (file.isEmpty()) {
            response.setStatus(400);
            response.setError("Please select a backup file to upload");
            return ResponseEntity.badRequest().body(response);
        }
        
        try {
            // Lưu file tạm
            Path tempFile = Files.createTempFile("restore_", "_" + file.getOriginalFilename());
            file.transferTo(tempFile);
            
            // Restore database
            databaseBackupService.restoreDatabase(tempFile.toFile());
            
            // Xóa file tạm
            Files.deleteIfExists(tempFile);
            
            response.setStatus(200);
            response.setMessage("Database restored successfully from uploaded file: " + file.getOriginalFilename());
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            log.error("Failed to process uploaded file", e);
            response.setStatus(500);
            response.setError("Failed to process uploaded file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        } catch (Exception e) {
            log.error("Failed to restore database", e);
            response.setStatus(500);
            response.setError("Failed to restore database: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/clean")
    @Operation(summary = "Xóa backup cũ", description = "Xóa các file backup cũ hơn số ngày chỉ định")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cleanOldBackups(
            @RequestParam(defaultValue = "7") int daysToKeep) {
        ApiResponse<Map<String, Object>> response = new ApiResponse<>();
        try {
            int deletedCount = databaseBackupService.cleanOldBackups(daysToKeep);
            
            Map<String, Object> result = new HashMap<>();
            result.put("deletedCount", deletedCount);
            result.put("daysKept", daysToKeep);
            
            response.setStatus(200);
            response.setMessage(deletedCount + " old backup files deleted");
            response.setData(result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to clean old backups", e);
            response.setStatus(500);
            response.setError("Failed to clean old backups: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/trigger-scheduled")
    @Operation(summary = "Trigger backup scheduled", description = "Kích hoạt backup scheduled thủ công (test)")
    public ResponseEntity<ApiResponse<String>> triggerScheduledBackup() {
        ApiResponse<String> response = new ApiResponse<>();
        try {
            backupSchedulerService.scheduledBackup();
            response.setStatus(200);
            response.setMessage("Scheduled backup triggered successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to trigger scheduled backup", e);
            response.setStatus(500);
            response.setError("Failed to trigger scheduled backup: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
