package team.syndicate.chef.service;

import io.maestro3.chef.service.IChefInfoService;
import io.maestro3.chef.service.IFileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.syndicate.file.manager.IFileManager;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Service
public class ChefFileService implements IFileService {

    private static final Logger LOG = LoggerFactory.getLogger(ChefFileService.class);
    private final IFileManager fileManager;
    private final String defaultRoot;
    private final IChefInfoService chefInfoService;

    @Autowired
    public ChefFileService(IFileManager fileManager,
                           @Value("${chef.files.root:}") String defaultRoot,
                           IChefInfoService chefInfoService) {
        this.fileManager = fileManager;
        this.defaultRoot = defaultRoot;
        this.chefInfoService = chefInfoService;
    }

    @Override
    public String getFileById(String userScriptId) {
        validateText(userScriptId, "userScriptId");
        byte[] content = fileManager.getFileContent(chefInfoService.getAutoconfigurationBucketName(), buildKey(defaultRoot, userScriptId));
        return new String(content, StandardCharsets.UTF_8);
    }

    @Override
    public byte[] getFileByPath(String root, String path, String filename) {
        validateText(filename, "filename");
        String key = buildKey("", path, filename);
        return fileManager.getFileContent(root, key);
    }

    @Override
    public InputStream getStream(Object fileInfo) {
        S3FileInfo info = toS3FileInfo(fileInfo);
        return fileManager.getFileStream(info.bucket(), info.key());
    }

    @Override
    public Object getFile(String token) {
        validateText(token, "token");
        String key = buildKey(defaultRoot, token);
        return new S3FileInfo(chefInfoService.getAutoconfigurationBucketName(), key);
    }

    private S3FileInfo toS3FileInfo(Object fileInfo) {
        if (fileInfo == null) {
            throw new IllegalArgumentException("fileInfo cannot be null");
        }

        if (fileInfo instanceof S3FileInfo s3FileInfo) {
            return s3FileInfo;
        }

        if (fileInfo instanceof String key) {
            return new S3FileInfo(chefInfoService.getAutoconfigurationBucketName(), buildKey(defaultRoot, key));
        }

        throw new IllegalArgumentException(
                "Unsupported fileInfo type: " + fileInfo.getClass().getName()
        );
    }

    private void validateText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
    }

    private String buildKey(String... parts) {
        StringBuilder sb = new StringBuilder();

        for (String part : parts) {
            if (part == null || part.isBlank()) {
                continue;
            }

            String normalized = normalizePart(part);
            if (normalized.isEmpty()) {
                continue;
            }

            if (sb.length() > 0) {
                sb.append('/');
            }
            sb.append(normalized);
        }

        return sb.toString();
    }

    private String normalizePart(String part) {
        String normalized = part.trim().replace('\\', '/');

        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }

        return normalized;
    }

    public record S3FileInfo(String bucket, String key) {
        public S3FileInfo {
            Objects.requireNonNull(bucket, "bucket cannot be null");
            Objects.requireNonNull(key, "key cannot be null");
        }
    }
}