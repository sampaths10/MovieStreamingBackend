package com.example.demo.service;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.url}")
    private String minioUrl;

    @Value("${minio.bucket-name}")
    private String bucketName;

    public MinioService(@Value("${minio.url}") String url,
                        @Value("${minio.access-key}") String accessKey,
                        @Value("${minio.secret-key}") String secretKey) {
        this.minioClient = MinioClient.builder()
                .endpoint(url)
                .credentials(accessKey, secretKey)
                .build();
    }

    public String uploadVideo(String fileName, InputStream inputStream, long size, String contentType) throws Exception {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .stream(inputStream, size, -1)
                        .contentType(contentType)
                        .build()
        );
        return String.format("%s/%s/%s", minioUrl, bucketName, fileName);
    }

    public void deleteFile(String fileUrl) {
        try {
            if (fileUrl == null || fileUrl.isEmpty()) {
                System.out.println("File URL is empty. Skipping deletion.");
                return;
            }

            // Extract filename from URL (Assumes URL format: http://minio-url/bucket-name/file-name)
            String objectName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);

            // Check if the file exists before attempting deletion
            try {
                minioClient.statObject(
                        StatObjectArgs.builder()
                                .bucket(bucketName)
                                .object(objectName)
                                .build()
                );
            } catch (ErrorResponseException e) {
                if (e.response().code() == 404) {
                    System.out.println("File not found in MinIO: " + objectName);
                    return; // Exit if file does not exist
                }
            }

            // If the file exists, delete it
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );

            System.out.println("Successfully deleted from MinIO: " + objectName);

        } catch (MinioException e) {
            throw new RuntimeException("MinIO error while deleting file: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error while deleting file: " + e.getMessage());
        }
    }


    public String uploadThumbnail(String fileName, InputStream inputStream, long size, String contentType) throws Exception {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .stream(inputStream, size, -1)
                        .contentType(contentType)
                        .build()
        );
        return String.format("%s/%s/%s", minioUrl, bucketName, fileName);
    }
}
