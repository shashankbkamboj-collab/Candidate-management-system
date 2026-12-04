
package com.talentiq.candidate.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI candidateManagementOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Candidate Management System API")
                        .description(
                                "REST APIs for managing candidate information, " +
                                        "including creation, retrieval, updating, deletion, " +
                                        "searching, filtering and pagination."
                        )
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Candidate Management Team")
                                .email("support@example.com")
                        )
                );
    }
}
