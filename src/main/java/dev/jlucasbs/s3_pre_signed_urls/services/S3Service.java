package dev.jlucasbs.s3_pre_signed_urls.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;

@Service
public class S3Service {

    private final S3Presigner s3Presigner;
    private final String bucketName;

    // Injeta o S3Presigner e o nome do bucket
    public S3Service(S3Presigner s3Presigner, @Value("${aws.s3.bucket-name}") String bucketName) {
        this.s3Presigner = s3Presigner;
        this.bucketName = bucketName;
    }

    /**
     * Gera uma URL assinada para fazer UPLOAD (PUT) de um objeto.
     * @param objectKey O nome/chave do arquivo no S3 (ex: "documentos/meu-arquivo.pdf")
     * @return A URL assinada
     */
    public String generateUploadUrl(String objectKey) {
        // Define por quanto tempo a URL será válida
        Duration expiration = Duration.ofMinutes(5);

        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                // Opcional: defina o tipo de conteúdo (ex: "image/jpeg")
                // .contentType("application/pdf")
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(expiration)
                .putObjectRequest(objectRequest)
                .build();

        // Gera a URL
        PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);
        return presignedRequest.url().toString();
    }

    /**
     * Gera uma URL assinada para fazer DOWNLOAD (GET) de um objeto.
     * @param objectKey O nome/chave do arquivo no S3 (ex: "documentos/meu-arquivo.pdf")
     * @return A URL assinada
     */
    public String generateDownloadUrl(String objectKey) {
        // Define por quanto tempo a URL será válida
        Duration expiration = Duration.ofMinutes(15);

        GetObjectRequest objectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(expiration)
                .getObjectRequest(objectRequest)
                .build();

        // Gera a URL
        PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
        return presignedRequest.url().toString();
    }
}