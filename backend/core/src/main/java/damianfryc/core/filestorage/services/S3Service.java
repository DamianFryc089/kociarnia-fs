package damianfryc.core.filestorage.services;

import damianfryc.core.filestorage.FileInfo;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * An implementation of FileStorageService that uses Amazon S3 for storage.
 */
@Slf4j
public class S3Service implements FileStorageService {
    private final S3Client s3Client;
    private List<String> existingBucketNames;

    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
        this.existingBucketNames = s3Client.listBuckets().buckets().stream()
                .map(Bucket::name)
                .toList();
    }

    @Override
    public void saveFile(FileInfo file, InputStream fileData) throws IOException {
        try {
            s3Client.putObject(buildPutRequest(file), RequestBody.fromInputStream(fileData, file.size()));
        } catch (Exception e) {
            throw new IOException("Failed to upload file to S3", e);
        }
    }

    @Override
    public void saveFile(FileInfo file, byte[] fileData) throws IOException {
        try {
            s3Client.putObject(buildPutRequest(file), RequestBody.fromBytes(fileData));
        } catch (Exception e) {
            throw new IOException("Failed to upload file to S3", e);
        }
    }

    @Override
    public InputStream getFile(FileInfo file) throws IOException {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(file.bucketName())
                .key(file.fileName())
                .build();

        try {
            return s3Client.getObject(request);
        } catch (Exception e) {
            throw new IOException("Failed to retrieve file from S3", e);
        }
    }

    @Override
    public void deleteFile(FileInfo file) throws IOException {
        DeleteObjectRequest request = DeleteObjectRequest.builder()
                .bucket(file.bucketName())
                .key(file.fileName())
                .build();
        try {
            s3Client.deleteObject(request);
        } catch (Exception e) {
            throw new IOException("Failed to delete file from S3", e);
        }
    }

    @Override
    public void copyFile(FileInfo source, FileInfo destination) throws IOException {
        CopyObjectRequest request = CopyObjectRequest.builder()
                .sourceBucket(source.bucketName())
                .sourceKey(source.fileName())
                .destinationBucket(destination.bucketName())
                .destinationKey(destination.fileName())
                .build();
        try {
            s3Client.copyObject(request);
        } catch (Exception e) {
            throw new IOException("Failed to copy file in S3", e);
        }
    }

    public synchronized void ensureBucketExists(String bucketName) {
        // First check in-memory list to avoid unnecessary S3 calls
        boolean existsInMemory = existingBucketNames.contains(bucketName);
        if (existsInMemory) return;

        // Refresh bucket list from S3 to handle potential external changes
        List<String> currentBuckets = s3Client.listBuckets().buckets().stream()
                .map(Bucket::name)
                .toList();
        existingBucketNames = currentBuckets;

        // If bucket still doesn't exist, create it
        if (currentBuckets.contains(bucketName)) return;
        s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
        log.info("Created S3 bucket: {}", bucketName);
    }

    private PutObjectRequest buildPutRequest(FileInfo file) {
        return PutObjectRequest.builder()
                .bucket(file.bucketName())
                .key(file.fileName())
                .contentType(file.contentType())
                .contentLength(file.size())
                .build();
    }
}
