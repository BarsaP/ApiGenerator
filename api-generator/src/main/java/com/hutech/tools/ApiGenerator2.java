package com.hutech.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ApiGenerator2 {
    private static final String BASE_PACKAGE = "com.hutech";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {
    	
    	if (args.length != 2) {
            System.err.println("Usage: java ApiGenerator <output-folder> <json-file>");
            System.exit(1);
        }

        try {
            String outputFolder = args[0];
            String jsonPath = args[1];
           // String jsonPath = args[0];
            String jsonContent = new String(Files.readAllBytes(Paths.get(jsonPath)));
            JsonNode root = objectMapper.readTree(jsonContent);

            if (!root.has("resource") || !root.has("fields")) {
                throw new IllegalArgumentException("JSON must contain 'resource' and 'fields' fields");
            }

            String resource = root.get("resource").asText();
            JsonNode fields = root.get("fields");

            String projectDir = outputFolder+"/"+resource + "-api";
            createProjectStructure(projectDir, resource, fields);
            System.out.println("Generated API project: " + projectDir);
        } catch (IOException e) {
            System.err.println("Error processing JSON: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid JSON: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void createProjectStructure(String projectDir, String resource, JsonNode fields) throws IOException {
        String resourcePackage = BASE_PACKAGE + "." + resource;
        String commonsPackage = BASE_PACKAGE + ".commons";

        new File(projectDir + "/src/main/java/" + resourcePackage.replace(".", "/") + "/dto").mkdirs();
        new File(projectDir + "/src/main/java/" + resourcePackage.replace(".", "/") + "/entity").mkdirs();
        new File(projectDir + "/src/main/java/" + commonsPackage.replace(".", "/")).mkdirs();
        new File(projectDir + "/src/main/resources").mkdirs();
        new File(projectDir + "/src/test/java/" + resourcePackage.replace(".", "/")).mkdirs();

        generatePom(projectDir, resource);
        generateApplication(projectDir, resource);
        generateNestedDtos(projectDir, resource, fields);
        generateMainDto(projectDir, resource, fields);
        generateNestedEntities(projectDir, resource, fields);
        generateMainEntity(projectDir, resource, fields);
        generateRepository(projectDir, resource);
        generateService(projectDir, resource);
        generateServiceImpl(projectDir, resource);
        generateController(projectDir, resource);
        generateSecurityConfig(projectDir, resource);
        generateCommons(projectDir);
        generateApplicationProperties(projectDir, resource);
        generateAppConfig(projectDir, resource);
        generateMessagesProperties(projectDir, resource);
        generateUnitTests(projectDir, resource);
        generateIntegrationTests(projectDir, resource);
    }

    private static void generateNestedDtos(String projectDir, String resource, JsonNode fields) throws IOException {
        fields.fields().forEachRemaining(entry -> {
            if (entry.getValue().isObject()) {
                String nestedName = capitalize(entry.getKey());
                StringBuilder content = new StringBuilder();
                content.append("package com.hutech.").append(resource).append(".dto;\n\n");
                content.append("import lombok.Data;\n");
                if (entry.getValue().toString().contains("LocalDateTime")) content.append("import java.time.LocalDateTime;\n");
                if (entry.getValue().toString().contains("LocalDate")) content.append("import java.time.LocalDate;\n");
                content.append("\n@Data\n");
                content.append("public class ").append(nestedName).append("DTO {\n");
                entry.getValue().fields().forEachRemaining(field -> {
                    String type = field.getValue().asText().equals("Number") ? "int" : field.getValue().asText();
                    content.append("    private ").append(type).append(" ").append(field.getKey()).append(";\n");
                });
                content.append("}\n");
                try {
					writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/dto/" + nestedName + "DTO.java", content.toString());
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
            }
        });
    }

    private static void generateMainDto(String projectDir, String resource, JsonNode fields) throws IOException {
        StringBuilder content = new StringBuilder();
        content.append("package com.hutech.").append(resource).append(".dto;\n\n");
        content.append("import lombok.Data;\n");
        content.append("\n@Data\n");
        content.append("public class ").append(capitalize(resource)).append("DTO {\n");
        fields.fields().forEachRemaining(entry -> {
            String key = entry.getKey();
            JsonNode value = entry.getValue();
            if (value.isObject()) {
                content.append("    private ").append(capitalize(key)).append("DTO ").append(key).append(";\n");
            } else {
                String type = value.asText().equals("Number") ? "int" : value.asText();
                content.append("    private ").append(type).append(" ").append(key).append(";\n");
            }
        });
        content.append("}\n");
        writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/dto/" + capitalize(resource) + "DTO.java", content.toString());
    }

    private static void generateNestedEntities(String projectDir, String resource, JsonNode fields) throws IOException {
        fields.fields().forEachRemaining(entry -> {
            if (entry.getValue().isObject()) {
                String nestedName = capitalize(entry.getKey());
                StringBuilder content = new StringBuilder();
                content.append("package com.hutech.").append(resource).append(".entity;\n\n");
                content.append("import lombok.Data;\n");
                if (entry.getValue().toString().contains("LocalDateTime")) content.append("import java.time.LocalDateTime;\n");
                if (entry.getValue().toString().contains("LocalDate")) content.append("import java.time.LocalDate;\n");
                content.append("\n@Data\n");
                content.append("public class ").append(nestedName).append(" {\n");
                entry.getValue().fields().forEachRemaining(field -> {
                    String type = field.getValue().asText().equals("Number") ? "int" : field.getValue().asText();
                    content.append("    private ").append(type).append(" ").append(field.getKey()).append(";\n");
                });
                content.append("}\n");
                try {
					writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/entity/" + nestedName + ".java", content.toString());
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
            }
        });
    }

    private static void generateMainEntity(String projectDir, String resource, JsonNode fields) throws IOException {
        StringBuilder content = new StringBuilder();
        content.append("package com.hutech.").append(resource).append(".entity;\n\n");
        content.append("import lombok.Data;\n");
        content.append("import org.springframework.data.annotation.Id;\n");
        content.append("import org.springframework.data.mongodb.core.mapping.Document;\n");
        content.append("\n@Document(collection = \"").append(resource).append("s\")\n");
        content.append("@Data\n");
        content.append("public class ").append(capitalize(resource)).append(" {\n");
        fields.fields().forEachRemaining(entry -> {
            String key = entry.getKey();
            JsonNode value = entry.getValue();
            if (key.equals("id")) content.append("    @Id\n");
            if (value.isObject()) {
                content.append("    private ").append(capitalize(key)).append(" ").append(key).append(";\n");
            } else {
                String type = value.asText().equals("Number") ? "int" : value.asText();
                content.append("    private ").append(type).append(" ").append(key).append(";\n");
            }
        });
        content.append("}\n");
        writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/entity/" + capitalize(resource) + ".java", content.toString());
    }

    private static void generatePom(String projectDir, String resource) throws IOException {
        String content = """
            <?xml version="1.0" encoding="UTF-8"?>
            <project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
                <modelVersion>4.0.0</modelVersion>
                <groupId>com.hutech</groupId>
                <artifactId>%s-api</artifactId>
                <version>1.0.0-SNAPSHOT</version>
                <packaging>jar</packaging>
                <parent>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-starter-parent</artifactId>
                    <version>3.2.4</version>
                    <relativePath/>
                </parent>
                <dependencies>
                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-web</artifactId>
                    </dependency>
                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-data-mongodb</artifactId>
                    </dependency>
                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-security</artifactId>
                    </dependency>
                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-actuator</artifactId>
                    </dependency>
                    <dependency>
                        <groupId>org.modelmapper</groupId>
                        <artifactId>modelmapper</artifactId>
                        <version>3.1.1</version>
                    </dependency>
                    <dependency>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                        <scope>provided</scope>
                    </dependency>
                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-test</artifactId>
                        <scope>test</scope>
                    </dependency>
                    <dependency>
                        <groupId>org.springframework.security</groupId>
                        <artifactId>spring-security-test</artifactId>
                        <scope>test</scope>
                    </dependency>
                </dependencies>
                <build>
                    <plugins>
                        <plugin>
                            <groupId>org.springframework.boot</groupId>
                            <artifactId>spring-boot-maven-plugin</artifactId>
                        </plugin>
                        <plugin>
                            <groupId>org.apache.maven.plugins</groupId>
                            <artifactId>maven-compiler-plugin</artifactId>
                            <version>3.11.0</version>
                            <configuration>
                                <source>21</source>
                                <target>21</target>
                                <parameters>true</parameters>
                            </configuration>
                        </plugin>
                    </plugins>
                </build>
            </project>
            """.formatted(resource);
        writeFile(projectDir + "/pom.xml", content);
    }

    private static void generateApplication(String projectDir, String resource) throws IOException {
        String content = """
            package com.hutech.%s;

            import org.springframework.boot.SpringApplication;
            import org.springframework.boot.autoconfigure.SpringBootApplication;

            @SpringBootApplication
            public class %sApplication {
                public static void main(String[] args) {
                    SpringApplication.run(%sApplication.class, args);
                }
            }
            """.formatted(resource, capitalize(resource), capitalize(resource));
        writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/" + capitalize(resource) + "Application.java", content);
    }

    private static void generateRepository(String projectDir, String resource) throws IOException {
        String content = """
            package com.hutech.%s.repository;

            import com.hutech.%s.entity.%s;
            import org.springframework.data.mongodb.repository.MongoRepository;

            public interface %sRepository extends MongoRepository<%s, String> {
            }
            """.formatted(resource, resource, capitalize(resource), capitalize(resource), capitalize(resource));
        writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/repository/" + capitalize(resource) + "Repository.java", content);
    }

    
    private static void generateAppConfig(String outputFolder, String resource) throws IOException {
        String content = """
            package com.hutech.%s;

            import org.modelmapper.ModelMapper;
            import org.springframework.context.annotation.Bean;
            import org.springframework.context.annotation.Configuration;

            @Configuration
            public class AppConfig {
                @Bean
                public ModelMapper modelMapper() {
                    return new ModelMapper();
                }
            }
            """.formatted(resource);
        writeFile(outputFolder + "/src/main/java/com/hutech/" + resource + "/AppConfig.java", content);
    }
    
    
    private static void generateService(String projectDir, String resource) throws IOException {
        String content = """
            package com.hutech.%s.service;

            import com.hutech.commons.dto.ApiResponse;
            import com.hutech.commons.dto.PaginationResponse;
            import com.hutech.%s.dto.%sDTO;

            public interface %sService {
                ApiResponse<%sDTO> create%s(%sDTO %sDTO);
                ApiResponse<%sDTO> update%s(String id, %sDTO %sDTO);
                ApiResponse<%sDTO> patch%s(String id, %sDTO %sDTO);
                ApiResponse<Void> delete%s(String id);
                ApiResponse<%sDTO> get%sById(String id);
                ApiResponse<PaginationResponse<%sDTO>> search%ss(String filter, int page, int size);
            }
            """.formatted(resource, resource, capitalize(resource), capitalize(resource), capitalize(resource), capitalize(resource), capitalize(resource), resource, capitalize(resource), capitalize(resource), capitalize(resource), resource, capitalize(resource), capitalize(resource), capitalize(resource), resource, capitalize(resource), capitalize(resource), capitalize(resource), capitalize(resource), capitalize(resource));
        writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/service/" + capitalize(resource) + "Service.java", content);
    }
    

    private static void generateServiceImpl(String projectDir, String resource) throws IOException {
        String resourceCap = capitalize(resource);
        String content = """
            package com.hutech.%s.service.impl;

            import com.hutech.commons.dto.ApiResponse;
            import com.hutech.commons.dto.PaginationResponse;
            import com.hutech.commons.exception.ResourceNotFoundException;
            import com.hutech.%s.dto.%sDTO;
            import com.hutech.%s.entity.%s;
            import com.hutech.%s.repository.%sRepository;
            import com.hutech.%s.service.%sService;
            import lombok.RequiredArgsConstructor;
            import org.modelmapper.ModelMapper;
            import org.slf4j.Logger;
            import org.slf4j.LoggerFactory;
            import org.springframework.context.MessageSource;
            import org.springframework.data.domain.Page;
            import org.springframework.data.domain.PageRequest;
            import org.springframework.stereotype.Service;

            import java.util.List;
            import java.util.Locale;
            import java.util.stream.Collectors;

            @Service
            @RequiredArgsConstructor
            public class %sServiceImpl implements %sService {
                private static final Logger logger = LoggerFactory.getLogger(%sServiceImpl.class);
                private final %sRepository %sRepository;
                private final ModelMapper modelMapper;
                private final MessageSource messageSource;

                @Override
                public ApiResponse<%sDTO> create%s(%sDTO %sDTO) {
                    logger.info("Creating new %s");
                    %s %s = modelMapper.map(%sDTO, %s.class);
                    %s saved%s = %sRepository.save(%s);
                    %sDTO result = modelMapper.map(saved%s, %sDTO.class);
                    return new ApiResponse<>("success", messageSource.getMessage("%s.created", null, Locale.getDefault()), result);
                }

                @Override
                public ApiResponse<%sDTO> update%s(String id, %sDTO %sDTO) {
                    logger.info("Updating %s with id: {}", id);
                    %s %s = %sRepository.findById(id)
                            .filter(d -> !d.isDeleted())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    messageSource.getMessage("%s.notfound", new Object[]{id}, Locale.getDefault())));
                    modelMapper.map(%sDTO, %s);
                    %s updated%s = %sRepository.save(%s);
                    %sDTO result = modelMapper.map(updated%s, %sDTO.class);
                    return new ApiResponse<>("success", messageSource.getMessage("%s.updated", new Object[]{id}, Locale.getDefault()), result);
                }

                @Override
                public ApiResponse<%sDTO> patch%s(String id, %sDTO %sDTO) {
                    logger.info("Patching %s with id: {}", id);
                    %s %s = %sRepository.findById(id)
                            .filter(d -> !d.isDeleted())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    messageSource.getMessage("%s.notfound", new Object[]{id}, Locale.getDefault())));
                    modelMapper.getConfiguration().setPropertyCondition(ctx -> ctx.getSource() != null);
                    modelMapper.map(%sDTO, %s);
                    %s updated%s = %sRepository.save(%s);
                    %sDTO result = modelMapper.map(updated%s, %sDTO.class);
                    return new ApiResponse<>("success", messageSource.getMessage("%s.updated", new Object[]{id}, Locale.getDefault()), result);
                }

                @Override
                public ApiResponse<Void> delete%s(String id) {
                    logger.info("Deleting %s with id: {}", id);
                    %s %s = %sRepository.findById(id)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    messageSource.getMessage("%s.notfound", new Object[]{id}, Locale.getDefault())));
                    %s.setDeleted(true);
                    %sRepository.save(%s);
                    return new ApiResponse<>("success", messageSource.getMessage("%s.deleted", new Object[]{id}, Locale.getDefault()), null);
                }

                @Override
                public ApiResponse<%sDTO> get%sById(String id) {
                    logger.info("Retrieving %s with id: {}", id);
                    %s %s = %sRepository.findById(id)
                            .filter(d -> !d.isDeleted())
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    messageSource.getMessage("%s.notfound", new Object[]{id}, Locale.getDefault())));
                    %sDTO result = modelMapper.map(%s, %sDTO.class);
                    return new ApiResponse<>("success", messageSource.getMessage("%s.retrieved", new Object[]{id}, Locale.getDefault()), result);
                }

                @Override
                public ApiResponse<PaginationResponse<%sDTO>> search%ss(String filter, int page, int size) {
                    logger.info("Searching %ss with filter: {}, page: {}, size: {}", filter, page, size);
                    Page<%s> %sPage = %sRepository.findAll(PageRequest.of(page, size));
                    List<%sDTO> %sDTOs = %sPage.getContent().stream()
                            .filter(d -> !d.isDeleted())
                            .map(%s -> modelMapper.map(%s, %sDTO.class))
                            .collect(Collectors.toList());
                    PaginationResponse<%sDTO> response = new PaginationResponse<>();
                    response.setContent(%sDTOs);
                    response.setPage(%sPage.getNumber());
                    response.setSize(%sPage.getSize());
                    response.setTotalElements(%sPage.getTotalElements());
                    response.setTotalPages(%sPage.getTotalPages());
                    return new ApiResponse<>("success", messageSource.getMessage("%s.retrieved", null, Locale.getDefault()), response);
                }
            }

            """.formatted(
                resource,           // 1: package
                resource, resourceCap,  // 2-3: dto import
                resource, resourceCap,  // 4-5: entity import
                resource, resourceCap,  // 6-7: repository import
                resource, resourceCap,  // 8-9: service import
                resourceCap, resourceCap, resourceCap, resourceCap, resource,  // 10-14: class + fields
                resourceCap, resourceCap, resourceCap, resource, resource,
                resourceCap, resource, resource, resourceCap, resourceCap, resourceCap, resource,
                resource, resourceCap, resourceCap, resourceCap, resource,
                resourceCap, resourceCap, resourceCap, resource, resource,
                resourceCap, resource, resource, resource, resource, 
                resource, resourceCap, resourceCap, resource, resource, resourceCap, resourceCap, // 37-48: update body
                resourceCap, resource, resourceCap, resourceCap, resourceCap,      // 49-53: patch signature + log
                resource, resourceCap, resourceCap, resource, resource, resource, 
                resource, resource, resourceCap, resourceCap, resource, resource,  // 54-65: patch body
                resourceCap, resourceCap, resourceCap, resource, resourceCap, 
                resourceCap, resourceCap, resource, resource,  // 66-74: delete
                resource, resource, resource, resource, resource,      // 75-79: get signature + log
                resourceCap, resourceCap, resourceCap, resourceCap, resource, resource,  // 80-85: get body
                resource, resourceCap, resource, resourceCap, resource,  // 86-90: search signature + log
                resourceCap, resourceCap, resource, resourceCap, resource, 
                resource, resourceCap, resource, resource, resource, 
                resource, resourceCap, resourceCap, resource,resource,resource,resource,resource,
                resource  // 91-109: search body
            );
        writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/service/impl/" + capitalize(resource) + "ServiceImpl.java", content);
    }

    private static void generateController(String projectDir, String resource) throws IOException {
        String resourceCap = capitalize(resource);
        String content = """
            package com.hutech.%s.controller;

            import com.hutech.commons.dto.ApiResponse;
            import com.hutech.commons.dto.PaginationResponse;
            import com.hutech.%s.dto.%sDTO;
            import com.hutech.%s.service.%sService;
            import lombok.RequiredArgsConstructor;
            import org.slf4j.Logger;
            import org.slf4j.LoggerFactory;
            import org.springframework.http.ResponseEntity;
            import org.springframework.web.bind.annotation.*;

            @RestController
            @RequestMapping("/api/%s")
            @RequiredArgsConstructor
            public class %sController {
                private static final Logger logger = LoggerFactory.getLogger(%sController.class);
                private final %sService %sService;

                @PostMapping
                public ResponseEntity<ApiResponse<%sDTO>> create%s(@RequestBody %sDTO %sDTO) {
                    logger.info("Received request to create %s");
                    return ResponseEntity.status(201).body(%sService.create%s(%sDTO));
                }

                @PutMapping("/{id}")
                public ResponseEntity<ApiResponse<%sDTO>> update%s(@PathVariable String id, @RequestBody %sDTO %sDTO) {
                    logger.info("Received request to update %s with id: {}", id);
                    return ResponseEntity.ok(%sService.update%s(id, %sDTO));
                }

                @PatchMapping("/{id}")
                public ResponseEntity<ApiResponse<%sDTO>> patch%s(@PathVariable String id, @RequestBody %sDTO %sDTO) {
                    logger.info("Received request to patch %s with id: {}", id);
                    return ResponseEntity.ok(%sService.patch%s(id, %sDTO));
                }

                @DeleteMapping("/{id}")
                public ResponseEntity<ApiResponse<Void>> delete%s(@PathVariable String id) {
                    logger.info("Received request to delete %s with id: {}", id);
                    return ResponseEntity.ok(%sService.delete%s(id));
                }

                @GetMapping("/{id}")
                public ResponseEntity<ApiResponse<%sDTO>> get%sById(@PathVariable String id) {
                    logger.info("Received request to get %s with id: {}", id);
                    return ResponseEntity.ok(%sService.get%sById(id));
                }

                @GetMapping
                public ResponseEntity<ApiResponse<PaginationResponse<%sDTO>>> search%ss(
                        @RequestParam(required = false) String filter,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size) {
                    logger.info("Received request to search %ss with filter: {}, page: {}, size: {}", filter, page, size);
                    return ResponseEntity.ok(%sService.search%ss(filter, page, size));
                }
            }
            """.formatted(
                resource,           // 1: package
                resource, resourceCap,  // 2-3: dto import
                resource, resourceCap,  // 4-5: service import
                resource,           // 6: @RequestMapping("/api/%ss")
                resourceCap,        // 7: class name
                resourceCap,        // 8: Logger
                resourceCap, resource,  // 9-10: service field
                resourceCap, resourceCap, resourceCap, resource,  // 11-14: create signature
                resource,           // 15: create log
                resource, resourceCap, resource,  // 16-18: create body
                resourceCap, resourceCap, resourceCap, resource,  // 19-22: update signature
                resource,           // 23: update log
                resource, resourceCap, resource,  // 24-26: update body
                resourceCap, resourceCap, resourceCap, resource,  // 27-30: patch signature
                resource,           // 31: patch log
                resource, resourceCap, resource,  // 32-34: patch body
                resourceCap,        // 35: delete signature
                resource,           // 36: delete log
                resource, resourceCap,  // 37-38: delete body
                resourceCap, resourceCap,  // 39-40: get signature
                resource,           // 41: get log
                resource, resourceCap,  // 42-43: get body
                resourceCap, resourceCap,  // 44-45: search signature
                resourceCap,        // 46: search log
                resource, resourceCap   // 47-48: search body
            );
        writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/controller/" + capitalize(resource) + "Controller.java", content);
    }

    private static void generateSecurityConfig(String projectDir, String resource) throws IOException {
        String content = """
            package com.hutech.%s.config;

            import org.springframework.context.annotation.Bean;
            import org.springframework.context.annotation.Configuration;
            import org.springframework.security.config.annotation.web.builders.HttpSecurity;
            import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
            import org.springframework.security.config.http.SessionCreationPolicy;
            import org.springframework.security.core.userdetails.User;
            import org.springframework.security.core.userdetails.UserDetailsService;
            import org.springframework.security.provisioning.InMemoryUserDetailsManager;
            import org.springframework.security.web.SecurityFilterChain;

            @Configuration
            @EnableWebSecurity
            public class SecurityConfig {

                @Bean
                public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                    http
                        .csrf().disable()
                        .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                        .and()
                        .authorizeHttpRequests(authorize -> authorize
                            .requestMatchers("/actuator/**").permitAll()
                            .anyRequest().authenticated()
                        )
                        .httpBasic();
                    return http.build();
                }

                @Bean
                public UserDetailsService userDetailsService() {
                    var user = User.withUsername("admin")
                                   .password("{noop}secret")
                                   .roles("ADMIN")
                                   .build();
                    return new InMemoryUserDetailsManager(user);
                }
            }
            """.formatted(resource);
        writeFile(projectDir + "/src/main/java/com/hutech/" + resource + "/config/SecurityConfig.java", content);
    }

    private static void generateCommons(String projectDir) throws IOException {
        String apiResponse = """
            package com.hutech.commons.dto;

            import lombok.Data;

            @Data
            public class ApiResponse<T> {
                private String status;
                private String message;
                private T data;

                public ApiResponse(String status, String message, T data) {
                    this.status = status;
                    this.message = message;
                    this.data = data;
                }
            }
            """;
        writeFile(projectDir + "/src/main/java/com/hutech/commons/dto/ApiResponse.java", apiResponse);

        String paginationResponse = """
            package com.hutech.commons.dto;

            import lombok.Data;

            import java.util.List;

            @Data
            public class PaginationResponse<T> {
                private List<T> content;
                private int page;
                private int size;
                private long totalElements;
                private int totalPages;
            }
            """;
        writeFile(projectDir + "/src/main/java/com/hutech/commons/dto/PaginationResponse.java", paginationResponse);

        String exception = """
            package com.hutech.commons.exception;

            public class ResourceNotFoundException extends RuntimeException {
                public ResourceNotFoundException(String message) {
                    super(message);
                }
            }
            """;
        writeFile(projectDir + "/src/main/java/com/hutech/commons/exception/ResourceNotFoundException.java", exception);

        String mapperConfig = """
            package com.hutech.commons.config;

            import org.modelmapper.Conditions;
            import org.modelmapper.ModelMapper;
            import org.springframework.context.annotation.Bean;
            import org.springframework.context.annotation.Configuration;

            @Configuration
            public class MapperConfig {
                @Bean
                public ModelMapper modelMapper() {
                    ModelMapper mapper = new ModelMapper();
                    mapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
                    return mapper;
                }
            }
            """;
        writeFile(projectDir + "/src/main/java/com/hutech/commons/config/MapperConfig.java", mapperConfig);
    }

    private static void generateApplicationProperties(String projectDir, String resource) throws IOException {
        String content = """
            server.port=8080
            spring.data.mongodb.uri=mongodb+srv://geetha:geetha@cluster0.tgwekef.mongodb.net/hutech_tms.drivers?retryWrites=true&w=majority&appName=Cluster0
        	spring.security.user.name=admin
        	spring.security.user.password=admin
        	spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
            
            logging.file.name=logs/%s-api.log
            logging.level.org.springframework=DEBUG
            logging.level.com.hutech.%s=DEBUG
            management.endpoints.web.exposure.include=health,info
            """.formatted(resource,resource);
        writeFile(projectDir + "/src/main/resources/application.properties", content);
    }

    private static void generateMessagesProperties(String projectDir, String resource) throws IOException {
        String resourceCap = capitalize(resource);  // Not used here, but included for consistency
        String content = """
            %s.created=Successfully created a new %s
            %s.updated=Successfully updated %s with id: {0}
            %s.deleted=Successfully deleted %s with id: {0}
            %s.retrieved=Successfully retrieved %s with id: {0}
            %ss.retrieved=Successfully retrieved %ss
            %s.notfound=%s with id: {0} not found
            """.formatted(
                resource, resource,  // 1-2: %s.created
                resource, resource,  // 3-4: %s.updated
                resource, resource,  // 5-6: %s.deleted
                resource, resource,  // 7-8: %s.retrieved
                resource, resource,  // 9-10: %ss.retrieved
                resource, resource   // 11-12: %s.notfound
            );
        writeFile(projectDir + "/src/main/resources/messages.properties", content);
    }

    private static void generateUnitTests(String projectDir, String resource) throws IOException {
        String resourceCap = capitalize(resource);
        String content = """
            package com.hutech.%s.service.impl;

            import com.hutech.commons.dto.ApiResponse;
            import com.hutech.%s.dto.%sDTO;
            import com.hutech.%s.entity.%s;
            import com.hutech.%s.repository.%sRepository;
            import org.junit.jupiter.api.BeforeEach;
            import org.junit.jupiter.api.Test;
            import org.mockito.InjectMocks;
            import org.mockito.Mock;
            import org.mockito.MockitoAnnotations;
            import org.modelmapper.ModelMapper;
            import org.springframework.context.MessageSource;

            import java.util.Locale;

            import static org.junit.jupiter.api.Assertions.assertEquals;
            import static org.mockito.Mockito.*;

            class %sServiceImplTest {
                @Mock
                private %sRepository %sRepository;

                @Mock
                private ModelMapper modelMapper;

                @Mock
                private MessageSource messageSource;

                @InjectMocks
                private %sServiceImpl %sService;

                @BeforeEach
                void setUp() {
                    MockitoAnnotations.openMocks(this);
                }

                @Test
                void testCreate%s() {
                    %sDTO %sDTO = new %sDTO();
                    %s %s = new %s();
                    %s saved%s = new %s();
                    when(modelMapper.map(%sDTO, %s.class)).thenReturn(%s);
                    when(%sRepository.save(%s)).thenReturn(saved%s);
                    when(modelMapper.map(saved%s, %sDTO.class)).thenReturn(%sDTO);
                    when(messageSource.getMessage("%s.created", null, Locale.getDefault())).thenReturn("Created");

                    ApiResponse<%sDTO> response = %sService.create%s(%sDTO);

                    assertEquals("success", response.getStatus());
                    verify(%sRepository, times(1)).save(%s);
                }
            }
            """.formatted(
                resource,           // 1: package
                resource, resourceCap,  // 2-3: dto import
                resource, resourceCap,  // 4-5: entity import
                resource, resourceCap,  // 6-7: repository import
                resourceCap,        // 8: class name
                resourceCap, resource,  // 9-10: repository field
                resourceCap, resource,  // 11-12: service field
                resourceCap,        // 13: test method name
                resourceCap, resource, resourceCap,  // 14-16: DTO declaration
                resourceCap, resource, resourceCap,  // 17-19: entity declaration
                resourceCap, resourceCap, resourceCap,  // 20-22: saved entity declaration
                resource, resourceCap, resource,  // 23-25: mock map 1
                resource, resource, resourceCap,  // 26-28: mock save
                resourceCap, resourceCap, resource,  // 29-31: mock map 2
                resource,           // 32: message source
                resourceCap, resource, resourceCap, resource,  // 33-36: response
                resource, resource  // 37-38: verify (adjusted to 34 total)
            );
        writeFile(projectDir + "/src/test/java/com/hutech/" + resource + "/service/impl/" + resourceCap + "ServiceImplTest.java", content);
    }

    private static void generateIntegrationTests(String projectDir, String resource) throws IOException {
        String content = """
            package com.hutech.%s;

            import com.hutech.%s.dto.%sDTO;
            import org.junit.jupiter.api.Test;
            import org.springframework.beans.factory.annotation.Autowired;
            import org.springframework.boot.test.context.SpringBootTest;
            import org.springframework.boot.test.web.client.TestRestTemplate;
            import org.springframework.http.HttpEntity;
            import org.springframework.http.HttpHeaders;
            import org.springframework.http.HttpMethod;
            import org.springframework.http.ResponseEntity;

            import static org.junit.jupiter.api.Assertions.assertEquals;

            @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
            class %sIntegrationTest {

                @Autowired
                private TestRestTemplate restTemplate;

                @Test
                void testCreate%s() {
                    %sDTO %sDTO = new %sDTO();
                    %sDTO.setOrganization("Test Org");

                    HttpHeaders headers = new HttpHeaders();
                    headers.setBasicAuth("admin", "secret");
                    HttpEntity<%sDTO> request = new HttpEntity<>(%sDTO, headers);

                    ResponseEntity<String> response = restTemplate.exchange(
                            "/api/%ss", HttpMethod.POST, request, String.class);

                    assertEquals(201, response.getStatusCode().value());
                }
            }
            """.formatted(
            		resource, resource, 
            		capitalize(resource), capitalize(resource), capitalize(resource), 
            		capitalize(resource), resource, capitalize(resource), 
            		resource, capitalize(resource), resource, resource);
        writeFile(projectDir + "/src/test/java/com/hutech/" + resource + "/" + capitalize(resource) + "IntegrationTest.java", content);
    }

    private static void writeFile(String path, String content) throws IOException {
        File file = new File(path);
        File parentDir = file.getParentFile();  // Get the parent directory
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();  // Create all necessary parent directories
        }
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        }
    }

    private static String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}