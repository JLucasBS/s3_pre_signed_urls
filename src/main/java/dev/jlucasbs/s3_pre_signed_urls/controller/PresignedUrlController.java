package dev.jlucasbs.s3_pre_signed_urls.controller;

import dev.jlucasbs.s3_pre_signed_urls.services.S3Service;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/s3")
@Tag(name = "S3 Upload", description = "Endpoints para obter URLs de upload para o S3")
public class PresignedUrlController {

    private final S3Service s3Service;

    public PresignedUrlController(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    /**
     * Endpoint para obter uma URL assinada de UPLOAD (PUT).
     * @param fileName O nome do arquivo (chave do objeto) que será enviado.
     * @return Um JSON com a URL assinada.
     */
    @GetMapping("/upload-url")
    @Operation(
            summary = "Obtém URL assinada para Upload",
            description = "Gera uma URL assinada (pre-signed URL) do S3 que permite ao cliente fazer um PUT (upload) de um arquivo diretamente no bucket. A URL tem uma validade curta (ex: 15 minutos)."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "URL gerada com sucesso.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"url\": \"https://seu-bucket.s3.us-east-1.amazonaws.com/uploads/meu-arquivo.jpg?X-Amz-Algorithm=...\"}")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parâmetro 'fileName' ausente ou inválido.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = "{\"error\": \"O parâmetro 'fileName' é obrigatório.\"}")
                    )
            )
    })
    public ResponseEntity<Map<String, String>> getPresignedUploadUrl(
            @Parameter(
                    description = "O nome completo (chave) do arquivo que será salvo no S3. Ex: 'documentos/fatura-nov.pdf'",
                    required = true,
                    example = "uploads/meu-arquivo.jpg"
            )
            @RequestParam String fileName) {

        if (fileName == null || fileName.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "O parâmetro 'fileName' é obrigatório."));
        }

        String url = s3Service.generateUploadUrl(fileName);
        return ResponseEntity.ok(Map.of("url", url));
    }
}