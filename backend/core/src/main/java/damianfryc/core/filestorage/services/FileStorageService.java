package damianfryc.core.filestorage.services;

import damianfryc.core.filestorage.FileInfo;

import java.io.IOException;
import java.io.InputStream;

public interface FileStorageService {
    /**
     * Ensures that the specified bucket exists, creating it if necessary.
     *
     * @param bucketName The name of the bucket to check or create.
     */
    void ensureBucketExists(String bucketName) throws IOException;

    /**
     * Uploads a file to the specified bucket and returns the URL of the uploaded file.
     *
     * @param file     The FileInfo object containing the bucket name, file name, and content type.
     * @param fileData The byte array containing the file data to be uploaded.
     */
    void saveFile(FileInfo file, InputStream fileData) throws IOException;

    /**
     * Uploads a file to the specified bucket and returns the URL of the uploaded file.
     *
     * @param file     The FileInfo object containing the bucket name, file name, and content type.
     * @param fileData The byte array containing the file data to be uploaded.
     */
    void saveFile(FileInfo file, byte[] fileData) throws IOException;

    /**
     * Downloads a file from the specified bucket and returns its data as a byte array.
     *
     * @param file The FileInfo object containing the bucket name and file name of the file to be downloaded.
     * @return A byte array containing the file data.
     */
    InputStream getFile(FileInfo file) throws IOException;

    /**
     * Deletes a file from the specified bucket.
     *
     * @param file The FileInfo object containing the bucket name and file name of the file to be deleted.
     */
    void deleteFile(FileInfo file) throws IOException;

    /**
     * Copies a file from the source location to the destination location.
     *
     * @param source      The FileInfo object representing the source file (including bucket and file name).
     * @param destination The FileInfo object representing the destination file (including bucket and file name).
     * @throws IOException If an I/O error occurs during the copy operation.
     */
    void copyFile(FileInfo source, FileInfo destination) throws IOException;
}
