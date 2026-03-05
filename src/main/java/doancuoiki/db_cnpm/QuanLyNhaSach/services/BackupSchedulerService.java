package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
@Slf4j
public class BackupSchedulerService {

    final DatabaseBackupService databaseBackupService;
    final EmailService emailService;

    @Value("${backup.email.recipient:jeweltai1210@gmail.com}")
    String backupEmailRecipient;

    @Value("${backup.retention.days:7}")
    int retentionDays;

    @Value("${backup.enabled:true}")
    boolean backupEnabled;

    /**
     * Cronjob backup database lúc 00:00 mỗi ngày
     * Cron format: second minute hour day-of-month month day-of-week
     * "0 0 0 * * *" = 00:00:00 mỗi ngày
     */
    @Scheduled(cron = "${backup.cron:0 0 0 * * *}")
    public void scheduledBackup() {
        if (!backupEnabled) {
            log.info("Database backup is disabled");
            return;
        }

        log.info("Starting scheduled database backup at {}", 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        try {
            // Thực hiện backup
            File backupFile = databaseBackupService.backupDatabase();
            
            // Gửi email với file đính kèm
            sendBackupEmail(backupFile);
            
            // Dọn dẹp các backup cũ
            int deletedCount = databaseBackupService.cleanOldBackups(retentionDays);
            if (deletedCount > 0) {
                log.info("Cleaned up {} old backup files", deletedCount);
            }

            log.info("Scheduled backup completed successfully");

        } catch (Exception e) {
            log.error("Scheduled backup failed", e);
            // Gửi email thông báo lỗi
            sendBackupFailedEmail(e.getMessage());
        }
    }

    /**
     * Thực hiện backup thủ công và gửi email
     */
    public File performManualBackup(String recipientEmail) throws Exception {
        log.info("Starting manual database backup");
        
        File backupFile = databaseBackupService.backupDatabase();
        
        String email = (recipientEmail != null && !recipientEmail.isEmpty()) 
                ? recipientEmail 
                : backupEmailRecipient;
        
        sendBackupEmailTo(backupFile, email);
        
        return backupFile;
    }

    private void sendBackupEmail(File backupFile) {
        String subject = String.format("[Quản Lý Nhà Sách] Database Backup - %s", 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        
        String content = buildBackupEmailContent(backupFile, true);
        
        emailService.sendEmailWithAttachment(
                backupEmailRecipient,
                subject,
                content,
                backupFile
        );
        
        log.info("Backup email sent to {}", backupEmailRecipient);
    }

    private void sendBackupEmailTo(File backupFile, String email) {
        String subject = String.format("[Quản Lý Nhà Sách] Database Backup - %s", 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        
        String content = buildBackupEmailContent(backupFile, false);
        
        emailService.sendEmailWithAttachment(email, subject, content, backupFile);
        
        log.info("Manual backup email sent to {}", email);
    }

    private void sendBackupFailedEmail(String errorMessage) {
        String subject = String.format("[Quản Lý Nhà Sách] ⚠️ Backup Failed - %s", 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        
        String content = String.format("""
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px;">
                    <h2 style="color: #dc3545;">⚠️ Database Backup Failed</h2>
                    <p>Xin chào,</p>
                    <p>Quá trình backup database tự động đã gặp lỗi:</p>
                    <div style="background-color: #f8d7da; border: 1px solid #f5c6cb; padding: 15px; border-radius: 5px; margin: 15px 0;">
                        <code style="color: #721c24;">%s</code>
                    </div>
                    <p>Vui lòng kiểm tra server và thực hiện backup thủ công nếu cần.</p>
                    <hr style="border: none; border-top: 1px solid #ddd; margin: 20px 0;">
                    <p style="color: #666; font-size: 12px;">
                        Thời gian: %s<br>
                        Hệ thống Quản Lý Nhà Sách
                    </p>
                </body>
                </html>
                """, 
                errorMessage,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
        
        emailService.sendEmailSync(backupEmailRecipient, subject, content, false, true);
    }

    private String buildBackupEmailContent(File backupFile, boolean isScheduled) {
        String backupType = isScheduled ? "tự động (scheduled)" : "thủ công (manual)";
        long fileSizeKB = backupFile.length() / 1024;
        String fileSize = fileSizeKB > 1024 
                ? String.format("%.2f MB", fileSizeKB / 1024.0) 
                : fileSizeKB + " KB";
        
        return String.format("""
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px;">
                    <h2 style="color: #28a745;">✅ Database Backup Successful</h2>
                    <p>Xin chào,</p>
                    <p>Backup database %s đã hoàn thành thành công.</p>
                    <div style="background-color: #d4edda; border: 1px solid #c3e6cb; padding: 15px; border-radius: 5px; margin: 15px 0;">
                        <p style="margin: 5px 0;"><strong>📁 File:</strong> %s</p>
                        <p style="margin: 5px 0;"><strong>📦 Kích thước:</strong> %s</p>
                        <p style="margin: 5px 0;"><strong>🕐 Thời gian:</strong> %s</p>
                    </div>
                    <p>File backup được đính kèm trong email này. Vui lòng lưu trữ cẩn thận.</p>
                    <h3>📋 Hướng dẫn restore:</h3>
                    <ol>
                        <li>Giải nén file .gz (nếu cần)</li>
                        <li>Sử dụng API restore hoặc command: <code>mysql -u root -p database_name < backup.sql</code></li>
                    </ol>
                    <hr style="border: none; border-top: 1px solid #ddd; margin: 20px 0;">
                    <p style="color: #666; font-size: 12px;">
                        Hệ thống Quản Lý Nhà Sách<br>
                        Email tự động - Vui lòng không reply
                    </p>
                </body>
                </html>
                """,
                backupType,
                backupFile.getName(),
                fileSize,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }
}

