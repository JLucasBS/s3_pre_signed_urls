package dev.jlucasbs.s3_pre_signed_urls;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "API de Geração de URLs Assinadas S3",
                version = "1.0",
                description = "API para gerar URLs assinadas (pre-signed URLs) para upload (PUT) de arquivos no S3."
        )
)
public class Startup {

	public static void main(String[] args) {
		SpringApplication.run(Startup.class, args);
	}

}
