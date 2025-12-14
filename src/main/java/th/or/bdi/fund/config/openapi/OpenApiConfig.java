package th.or.bdi.fund.config.openapi;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

        @Bean
        public OpenAPI customOpenAPI() {
                return new OpenAPI()
                                .servers(List.of(new Server().url("http://localhost:8081"),
                                                new Server().url("https://bdg-uat-dev.bdi.or.th/fund-api"),
                                                new Server().url(
                                                                "https://bdi-backend-bdi.apps.openshift.exvention.co.th")))
                                .info(new Info()
                                                .title("Fund Platform API")
                                                .version("0.0.1")
                                                .description("API Documentation สำหรับ Spring Boot Application")
                                                .contact(new Contact()
                                                                .name("Aumpu Simanon")
                                                                .email("aumpu.s@exvention.co.th")))
                                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                                .components(new Components()
                                                .addSecuritySchemes("bearerAuth",
                                                                new SecurityScheme()
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")));
        }

        @Bean
        public GroupedOpenApi publicApi() {
                return GroupedOpenApi.builder()
                                .group("public")
                                .displayName("🌐 Public APIs")
                                .addOpenApiCustomizer(filterByTag("Public Projects", "Public Options"))
                                .build();
        }

        @Bean
        public GroupedOpenApi userApi() {
                return GroupedOpenApi.builder()
                                .group("user")
                                .displayName("👤 User APIs")
                                .addOpenApiCustomizer(
                                                filterByTag("Files",
                                                                "User - Grant Applications",
                                                                "User - Project Extras",
                                                                "User Profile", "DBD API",
                                                                "Signatures",
                                                                "Generate Document",
                                                                "User - Submit disbursement documents",
                                                                "User - Contracts"))
                                .build();
        }

        @Bean
        public GroupedOpenApi adminApi() {
                return GroupedOpenApi.builder()
                                .group("admin")
                                .displayName("🔧 Admin APIs")
                                .addOpenApiCustomizer(
                                                filterByTag("Admin",
                                                                "Files",
                                                                "Admin - Projects",
                                                                "Admin - Project Extras",
                                                                "Admin - Selection List",
                                                                "Admin - Contract List",
                                                                "Admin - Disbursement List",
                                                                "User Profile", "Participants",
                                                                "Admin - Grant Applications",
                                                                "Admin - Voting Agenda",
                                                                "Admin - Approval Letters",
                                                                "Signatures",
                                                                "Generate Document"))
                                .build();
        }

        private OpenApiCustomizer filterByTag(String... requiredTags) {
                return openApi -> {
                        if (openApi.getPaths() == null) {
                                return;
                        }

                        Set<String> required = Arrays.stream(requiredTags)
                                        .filter(s -> s != null && !s.isBlank())
                                        .collect(Collectors.toSet());

                        Paths filtered = new Paths();
                        openApi.getPaths().forEach((path, item) -> {
                                PathItem keep = new PathItem();
                                final boolean[] hasAny = { false };

                                item.readOperationsMap().forEach((method, op) -> {
                                        if (op != null && op.getTags() != null
                                                        && op.getTags().stream().anyMatch(required::contains)) {
                                                keep.operation(method, op);
                                                hasAny[0] = true;
                                        }
                                });

                                if (hasAny[0]) {
                                        filtered.addPathItem(path, keep);
                                }
                        });

                        openApi.setPaths(filtered);

                        if (openApi.getTags() != null) {
                                openApi.setTags(openApi.getTags().stream()
                                                .filter(t -> required.contains(t.getName()))
                                                .toList());
                        }
                };
        }
}