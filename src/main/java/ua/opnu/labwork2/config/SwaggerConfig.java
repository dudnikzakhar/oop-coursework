package ua.opnu.labwork2.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ua.opnu.labwork2.dto.ApiErrorResponse;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        Schema<?> errorSchema = new Schema<>().$ref(ApiErrorResponse.class.getSimpleName());

        return new OpenAPI()
                .info(new Info()
                        .title("API для управління подіями")
                        .version("1.0.0")
                        .description("Ця документація описує роботу бекенду для управління **подіями.**")
                        .contact(new Contact()
                                .name("Дуднік Захар Романович")
                                .email("sw749271@gmail.com")
                                .url("https://github.com/dudnikzakhar"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT"))
                )
                .components(new Components()
                        // Створюємо шаблон для 404
                        .addResponses("NotFoundResponse", new ApiResponse()
                                .description("Ресурс не знайдено в базі даних (універсальне повідомлення).")
                                .content(new Content().addMediaType("application/json", new MediaType().schema(errorSchema))))
                        // Створюємо шаблон для 500
                        .addResponses("InternalErrorResponse", new ApiResponse()
                                .description("Критична внутрішня помилка сервера.")
                                .content(new Content().addMediaType("application/json", new MediaType().schema(errorSchema))))
                );
    }
}
