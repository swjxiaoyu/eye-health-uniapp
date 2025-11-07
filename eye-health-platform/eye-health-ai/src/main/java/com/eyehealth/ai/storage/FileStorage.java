package com.eyehealth.ai.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

@Component
@Slf4j
public class FileStorage {

    private static final String BASE_DIR = "uploads";

    /**
     * 保存文件到本地 uploads/{yyyy-MM-dd}/，返回可访问的完整 URL
     */
    public String saveAndGetUrl(MultipartFile file, String originalFilename) throws IOException {
        String ext = getExtension(originalFilename);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String day = LocalDate.now().toString();
        String storedName = uuid + (StringUtils.hasText(ext) ? ("." + ext) : "");

        Path dir = Paths.get(BASE_DIR, day);
        Files.createDirectories(dir);
        Path target = dir.resolve(storedName);
        // 使用流拷贝，避免容器对 Part.write 的相对路径处理问题
        try (var in = file.getInputStream()) {
            Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }

        String relativePath = "/uploads/" + day + "/" + storedName;
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(relativePath)
                .toUriString();
    }

    private String getExtension(String filename) {
        if (!StringUtils.hasText(filename)) return "";
        int idx = filename.lastIndexOf('.');
        if (idx == -1 || idx == filename.length() - 1) return "";
        return filename.substring(idx + 1).toLowerCase();
    }
}


