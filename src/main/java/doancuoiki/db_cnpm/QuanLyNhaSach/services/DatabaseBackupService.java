package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import com.smattme.MysqlExportService;
import com.smattme.MysqlImportService;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
@Slf4j
public class DatabaseBackupService {

    @Value("${spring.datasource.url}")
    String datasourceUrl;

    @Value("${spring.datasource.username}")
    String dbUsername;

    @Value("${spring.datasource.password}")
    String dbPassword;

    @Value("${backup.directory:backup}")
    String backupDirectory;

    /**
     * Tạo backup database sử dụng mysql-backup4j (không cần mysqldump)
     * Giải pháp Java thuần, phù hợp cho Docker deployment
     */
    public File backupDatabase() throws Exception {
        // Lấy working directory
        String workingDir = System.getProperty("user.dir");
        log.info("Working directory: {}", workingDir);
        
        // Tạo đường dẫn backup directory
        Path backupPath = Paths.get(workingDir, backupDirectory);
        
        // Tạo thư mục backup sử dụng Files.createDirectories (đáng tin cậy hơn mkdirs)
        if (!Files.exists(backupPath)) {
            Files.createDirectories(backupPath);
            log.info("Created backup directory: {}", backupPath.toAbsolutePath());
        }
        
        // Verify thư mục đã được tạo
        if (!Files.exists(backupPath) || !Files.isDirectory(backupPath)) {
            throw new RuntimeException("Failed to create backup directory: " + backupPath.toAbsolutePath());
        }

        // Tạo tên file backup với timestamp
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String backupFileName = String.format("backup_%s.sql.gz", timestamp);
        Path backupFilePath = backupPath.resolve(backupFileName);

        // Lấy thông tin database từ URL
        DatabaseInfo dbInfo = parseDatabaseUrl(datasourceUrl);

        log.info("Starting database backup: {} -> {}", 
                dbInfo.databaseName, backupFilePath.toAbsolutePath());

        // Cấu hình mysql-backup4j - sử dụng temp directory riêng
        Path tempDir = Files.createTempDirectory("mysql_backup_");
        
        Properties properties = new Properties();
        properties.setProperty(MysqlExportService.JDBC_CONNECTION_STRING, 
                String.format("jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true", 
                        dbInfo.host, dbInfo.port, dbInfo.databaseName));
        properties.setProperty(MysqlExportService.DB_USERNAME, dbUsername);
        properties.setProperty(MysqlExportService.DB_PASSWORD, dbPassword);
        
        // Cấu hình bổ sung - sử dụng temp directory riêng
        properties.setProperty(MysqlExportService.PRESERVE_GENERATED_ZIP, "false");
        properties.setProperty(MysqlExportService.ADD_IF_NOT_EXISTS, "true");
        properties.setProperty(MysqlExportService.TEMP_DIR, tempDir.toString());

        // Thực hiện export
        MysqlExportService mysqlExportService = new MysqlExportService(properties);
        mysqlExportService.export();
        
        // Lấy SQL content từ phương thức getGeneratedSql()
        String sqlContent = mysqlExportService.getGeneratedSql();
        
        if (sqlContent == null || sqlContent.isEmpty()) {
            throw new RuntimeException("Backup failed - no SQL content generated");
        }

        log.info("SQL content generated, size: {} characters", sqlContent.length());

        // Verify lại thư mục backup vẫn tồn tại
        if (!Files.exists(backupPath)) {
            Files.createDirectories(backupPath);
            log.info("Re-created backup directory: {}", backupPath.toAbsolutePath());
        }

        // Nén và ghi vào file .gz
        File backupFile = backupFilePath.toFile();
        try (FileOutputStream fos = new FileOutputStream(backupFile);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             OutputStreamWriter writer = new OutputStreamWriter(gzos, StandardCharsets.UTF_8)) {
            writer.write(sqlContent);
        }

        // Clear generated temp files
        mysqlExportService.clearTempFiles();
        
        // Xóa temp directory
        try {
            Files.deleteIfExists(tempDir);
        } catch (Exception e) {
            log.warn("Could not delete temp directory: {}", tempDir);
        }

        log.info("Database backup completed successfully: {} (size: {} KB)", 
                backupFile.getAbsolutePath(), backupFile.length() / 1024);
        return backupFile;
    }

    /**
     * Restore database từ file backup sử dụng mysql-backup4j
     */
    public void restoreDatabase(File backupFile) throws Exception {
        DatabaseInfo dbInfo = parseDatabaseUrl(datasourceUrl);
        
        log.info("Starting database restore from: {}", backupFile.getName());

        // Đọc nội dung SQL từ file (hỗ trợ cả .gz và .sql)
        String sqlContent = readSqlContent(backupFile);

        // Tạo connection string
        String connectionString = String.format(
                "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&sessionVariables=FOREIGN_KEY_CHECKS=0",
                dbInfo.host, dbInfo.port, dbInfo.databaseName);

        // Sử dụng MysqlImportService để restore
        boolean success = MysqlImportService.builder()
                .setJdbcConnString(connectionString)
                .setUsername(dbUsername)
                .setPassword(dbPassword)
                .setSqlString(sqlContent)
                .setDeleteExisting(true)
                .setDropExisting(true)
                .importDatabase();

        if (!success) {
            throw new RuntimeException("Database restore failed - MysqlImportService returned false");
        }

        log.info("Database restore completed successfully");
    }

    /**
     * Lấy danh sách các file backup
     */
    public File[] getBackupFiles() {
        String workingDir = System.getProperty("user.dir");
        Path backupPath = Paths.get(workingDir, backupDirectory);
        File backupDir = backupPath.toFile();
        
        if (!backupDir.exists()) {
            return new File[0];
        }
        return backupDir.listFiles((dir, name) -> name.startsWith("backup_") && 
                (name.endsWith(".sql.gz") || name.endsWith(".sql")));
    }

    /**
     * Xóa các file backup cũ hơn số ngày chỉ định
     */
    public int cleanOldBackups(int daysToKeep) {
        File[] backupFiles = getBackupFiles();
        if (backupFiles == null || backupFiles.length == 0) {
            return 0;
        }

        long cutoffTime = System.currentTimeMillis() - (daysToKeep * 24L * 60 * 60 * 1000);
        int deletedCount = 0;

        for (File file : backupFiles) {
            if (file.lastModified() < cutoffTime) {
                if (file.delete()) {
                    deletedCount++;
                    log.info("Deleted old backup: {}", file.getName());
                }
            }
        }

        return deletedCount;
    }

    /**
     * Đọc nội dung SQL từ file (hỗ trợ .gz và .sql)
     */
    private String readSqlContent(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        
        try (InputStream inputStream = file.getName().endsWith(".gz") 
                ? new GZIPInputStream(new FileInputStream(file))
                : new FileInputStream(file);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        
        return content.toString();
    }

    private DatabaseInfo parseDatabaseUrl(String url) {
        // jdbc:mysql://localhost:3306/csdl_quanlynhasach?...
        String cleanUrl = url.replace("jdbc:mysql://", "");
        String[] parts = cleanUrl.split("/");
        String[] hostPort = parts[0].split(":");
        String databaseName = parts[1].split("\\?")[0];

        return new DatabaseInfo(
                hostPort[0],
                hostPort.length > 1 ? Integer.parseInt(hostPort[1]) : 3306,
                databaseName
        );
    }

    private record DatabaseInfo(String host, int port, String databaseName) {}
}
