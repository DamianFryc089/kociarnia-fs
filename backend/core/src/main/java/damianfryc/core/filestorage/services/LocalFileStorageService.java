package damianfryc.core.filestorage.services;

import damianfryc.core.filestorage.FileInfo;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * A simple implementation of FileStorageService that uses the local file system for storage.
 */
@Slf4j
public class LocalFileStorageService implements FileStorageService {

    private final Path baseDir;

    public LocalFileStorageService(Path baseDir) {
        this.baseDir = baseDir;
        try {
            Files.createDirectories(baseDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create base directory for local file storage", e);
        }
    }

    @Override
    public void ensureBucketExists(String bucketName) throws IOException {
        Path bucketDir = baseDir.resolve(bucketName);
        if (Files.exists(bucketDir)) return;
        Files.createDirectories(bucketDir);
        log.info("Created bucket directory: {}", bucketDir.toAbsolutePath());
    }

    @Override
    public void saveFile(FileInfo file, InputStream fileData) throws IOException {
        Path bucketDir = baseDir.resolve(file.bucketName());
        Path dest = bucketDir.resolve(file.fileName());
        try (OutputStream os = Files.newOutputStream(dest, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            fileData.transferTo(os);
        }
    }

    @Override
    public void saveFile(FileInfo file, byte[] fileData) throws IOException {
        Path bucketDict = baseDir.resolve(file.bucketName());
        Path dest = bucketDict.resolve(file.fileName());
        Files.write(dest, fileData, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @Override
    public InputStream getFile(FileInfo file) throws IOException {
        Path bucketDict = baseDir.resolve(file.bucketName());
        Path src = bucketDict.resolve(file.fileName());
        return Files.newInputStream(src, StandardOpenOption.READ);
    }

    @Override
    public void deleteFile(FileInfo file) throws IOException {
        Path bucketDict = baseDir.resolve(file.bucketName());
        Path p = bucketDict.resolve(file.fileName());
        Files.deleteIfExists(p);
    }

    @Override
    public void copyFile(FileInfo source, FileInfo destination) throws IOException {
        Path sourcePath = baseDir.resolve(source.bucketName()).resolve(source.fileName());
        Path destPath = baseDir.resolve(destination.bucketName()).resolve(destination.fileName());
        Files.copy(sourcePath, destPath);
    }
}