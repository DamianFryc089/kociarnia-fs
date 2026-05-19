package damianfryc.core.filestorage;

import damianfryc.core.filestorage.services.FileStorageService;
import damianfryc.core.filestorage.services.LocalFileStorageService;
import damianfryc.core.filestorage.services.S3Service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;
import java.nio.file.Path;

@Configuration
@Slf4j
public class FileStorageConfig {

    @Value("${app.aws.accessKey:}")
    private String awsAccessKey;

    @Value("${app.aws.secretKey:}")
    private String awsSecretKey;

    @Value("${app.aws.region:}")
    private String awsRegion;

    @Value("${app.aws.endpoint:}")
    private String awsEndpoint;

    @Value("${app.filestorage.local.base-dir:}")
    private String localBaseDir;


    @Bean
    public FileStorageService fileStorageService() {
        if (awsCredentialsProvided()) {
            // Build S3 client and S3Service
            log.info("AWS credentials provided, using S3 for file storage");
            AwsBasicCredentials credentials = AwsBasicCredentials.create(awsAccessKey, awsSecretKey);
            S3Client s3Client = S3Client.builder()
                    .endpointOverride(URI.create(awsEndpoint))
                    .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                    .region(Region.of(awsRegion))
                    .credentialsProvider(StaticCredentialsProvider.create(credentials))
                    .build();
            return new S3Service(s3Client);
        } else {
            // Fallback to local filesystem
            log.info("AWS credentials not fully provided, using local filesystem for file storage");
            return new LocalFileStorageService(Path.of(localBaseDir));
        }
    }

    private boolean awsCredentialsProvided() {
        return StringUtils.hasText(awsAccessKey)
                && StringUtils.hasText(awsSecretKey)
                && StringUtils.hasText(awsRegion);
    }
}