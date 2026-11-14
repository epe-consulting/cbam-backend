package com.cbam.backend.report.service;

import com.cbam.backend.common.exceptions.BadRequestException;
import com.cbam.backend.common.exceptions.UnauthorizedException;
import com.cbam.backend.common.service.AbstractLoggingService;
import com.cbam.backend.users.persistence.entity.User;
import com.cbam.backend.users.service.UserService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
public class ReportStorageService extends AbstractLoggingService {

    private final Path storageRoot;
    private final UserService userService;

    public ReportStorageService(
            @Value("${cbam.reports.storage-path:./data/reports}") String storagePath,
            UserService userService
    ) {
        this.storageRoot = Path.of(storagePath).toAbsolutePath().normalize();
        this.userService = userService;
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(storageRoot);
        log.info("Report storage path: {}", storageRoot);
    }

    public StoredReport upload(Long companyId, String fileName, String htmlContent) {
        assertCanAccessCompany(companyId);
        String safeName = sanitizeFileName(fileName);
        Path companyDir = companyDir(companyId);
        try {
            Files.createDirectories(companyDir);
            Path target = companyDir.resolve(safeName).normalize();
            if (!target.startsWith(companyDir)) {
                throw new BadRequestException("Invalid file name");
            }
            Files.writeString(
                    target,
                    htmlContent != null ? htmlContent : "",
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );
            return toStoredReport(companyId, target);
        } catch (IOException e) {
            log.error("Failed to store report companyId={} file={}: {}", companyId, safeName, e.getMessage());
            throw new RuntimeException("Failed to store report: " + e.getMessage(), e);
        }
    }

    public List<StoredReport> listByCompany(Long companyId) {
        assertCanAccessCompany(companyId);
        Path companyDir = companyDir(companyId);
        if (!Files.isDirectory(companyDir)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(companyDir)) {
            List<StoredReport> reports = new ArrayList<>();
            stream.filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            reports.add(toStoredReport(companyId, path));
                        } catch (IOException e) {
                            log.warn("Skipping unreadable report {}: {}", path, e.getMessage());
                        }
                    });
            reports.sort(Comparator.comparing(StoredReport::lastModified).reversed());
            return reports;
        } catch (IOException e) {
            throw new RuntimeException("Failed to list reports: " + e.getMessage(), e);
        }
    }

    public Resource loadAsResource(Long companyId, String fileName) {
        assertCanAccessCompany(companyId);
        String safeName = sanitizeFileName(fileName);
        Path companyDir = companyDir(companyId);
        Path target = companyDir.resolve(safeName).normalize();
        if (!target.startsWith(companyDir) || !Files.isRegularFile(target)) {
            throw new BadRequestException("Report not found");
        }
        return new FileSystemResource(target);
    }

    private Path companyDir(Long companyId) {
        return storageRoot.resolve(String.valueOf(companyId)).normalize();
    }

    private StoredReport toStoredReport(Long companyId, Path path) throws IOException {
        String name = companyId + "/" + path.getFileName().toString();
        long size = Files.size(path);
        Instant modified = Files.getLastModifiedTime(path).toInstant();
        return new StoredReport(name, path.getFileName().toString(), size, modified.toString());
    }

    private void assertCanAccessCompany(Long companyId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new UnauthorizedException("Not authenticated");
        }
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (isAdmin) {
            return;
        }
        User currentUser = userService.getUserByUsername(auth.getName());
        if (currentUser == null || currentUser.getCompanyId() == null
                || !companyId.equals(currentUser.getCompanyId())) {
            throw new AccessDeniedException("Access denied: you can only access reports for your company");
        }
    }

    private static String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new BadRequestException("File name is required");
        }
        String base = Path.of(fileName).getFileName().toString().trim();
        if (base.isBlank() || base.contains("..")) {
            throw new BadRequestException("Invalid file name");
        }
        // Keep alphanumerics, dash, underscore, dot
        String cleaned = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (!cleaned.toLowerCase().endsWith(".html")) {
            cleaned = cleaned + ".html";
        }
        return cleaned;
    }

    public record StoredReport(String name, String fileName, long contentLength, String lastModified) {}
}
