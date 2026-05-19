package damianfryc.core.filestorage;

/**
 * Simple record to hold file information for storage and retrieval.
 *
 * @param bucketName  The name of the bucket where the file is stored.
 * @param fileName    The name of the file (key) in the bucket.
 * @param contentType The MIME type of the file (e.g., "image/jpeg").
 * @param size        The size of the file in bytes.
 */
public record FileInfo(String bucketName, String fileName, String contentType, long size) {
}
