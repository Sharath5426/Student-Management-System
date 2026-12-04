package com.sharath.studentmanagementsystem;

import com.sharath.studentmanagementsystem.entity.User;
import com.sharath.studentmanagementsystem.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentManagementSystemApplicationTests {

    private static final String TEST_PASSWORD = UUID.randomUUID() + "A1!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

	@Autowired
	private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUpAdminForAuthenticationTests() {
        User admin = userRepository.findByUsername("admin").orElseGet(User::new);
        admin.setUsername("admin");
        if (admin.getRole() == null) {
            admin.setRole("ROLE_ADMIN");
        }
        admin.setPassword(passwordEncoder.encode(TEST_PASSWORD));
        userRepository.save(admin);
    }

    @Test
    void contextLoads() {
    }

    @Test
    void healthProbeIsPublicForDeploymentChecks() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void adminPasswordIsBcryptEncoded() {
        User admin = userRepository.findByUsername("admin").orElseThrow();

        assertTrue(admin.getPassword().matches("^\\$2[aby]\\$.+"),
                "Admin password must use BCrypt");
        assertTrue(passwordEncoder.matches(TEST_PASSWORD, admin.getPassword()),
                "Test admin password should match its runtime-generated value");
    }

	    @Test
	    void usernameLookupMatchesConfiguredMysqlCollation() {
		String collation = jdbcTemplate.queryForObject(
			"SELECT COLLATION_NAME FROM INFORMATION_SCHEMA.COLUMNS "
				+ "WHERE TABLE_SCHEMA = DATABASE() "
				+ "AND TABLE_NAME = 'users' AND COLUMN_NAME = 'username'",
			String.class);

		assertTrue(collation != null, "The users.username column should have a MySQL collation");
		boolean caseInsensitive = collation.toLowerCase(Locale.ROOT).endsWith("_ci");
		assertEquals(caseInsensitive, userRepository.findByUsername("ADMIN").isPresent(),
			"Username lookup should follow the actual MySQL username-column collation");
	    }

    @Test
    void loginReturnsJwtAndRejectsIncorrectPassword() throws Exception {
	mockMvc.perform(post("/auth/login")
			.contentType(MediaType.APPLICATION_JSON)
			.header("Authorization", "Bearer stale-or-malformed-token")
			.content(loginJson()))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.type").value("Bearer"))
		.andExpect(jsonPath("$.token").isNotEmpty());

	mockMvc.perform(post("/auth/login")
			.contentType(MediaType.APPLICATION_JSON)
			.header("Authorization", "Bearer stale-or-malformed-token")
			.content(objectMapper.writeValueAsString(Map.of(
					"username", "admin",
					"password", "incorrect-" + UUID.randomUUID()))))
		.andExpect(status().isUnauthorized())
		.andExpect(jsonPath("$.message").value("Invalid username or password"));

	mockMvc.perform(post("/auth/login")
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"username\":\"nonexistent-user\",\"password\":\"any-password\"}"))
		.andExpect(status().isUnauthorized())
		.andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void protectedStudentEndpointRequiresValidJwt() throws Exception {
	mockMvc.perform(get("/students"))
		.andExpect(status().isUnauthorized())
		.andExpect(jsonPath("$.message").value(
			"Authentication is required to access this resource"));

	mockMvc.perform(get("/students").header("Authorization", "Bearer invalid-token"))
		.andExpect(status().isUnauthorized());

	MvcResult login = mockMvc.perform(post("/auth/login")
			.contentType(MediaType.APPLICATION_JSON)
			.content(loginJson()))
		.andExpect(status().isOk())
		.andReturn();

	String responseBody = login.getResponse().getContentAsString();
	Matcher tokenMatcher = Pattern.compile("\"token\":\"([^\"]+)\"")
		.matcher(responseBody);
	assertTrue(tokenMatcher.find(), "Login response should contain a JWT");

	mockMvc.perform(get("/students")
			.header("Authorization", "Bearer " + tokenMatcher.group(1)))
		.andExpect(status().isOk());
    }

    @Test
    void loginValidatesRequiredFieldsAndAllowsFrontendPreflight() throws Exception {
	mockMvc.perform(post("/auth/login")
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"username\":\" \",\"password\":\"\"}"))
		.andExpect(status().isBadRequest())
		.andExpect(jsonPath("$.message").isNotEmpty());

	mockMvc.perform(options("/auth/login")
			.header("Origin", "http://localhost:5173")
			.header("Access-Control-Request-Method", "POST")
			.header("Access-Control-Request-Headers", "content-type,authorization"))
		.andExpect(status().isOk())
		.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void studentCrudSearchFiltersPaginationAndValidationWorkWithJwt() throws Exception {
        String token = loginAndGetToken();
        String uniqueName = "PhaseTwo" + UUID.randomUUID().toString().replace("-", "");
        String email = uniqueName.toLowerCase(Locale.ROOT) + "@example.com";
        Map<String, Object> student = Map.of(
                "firstName", uniqueName,
                "lastName", "Integration",
                "email", email,
                "phoneNumber", "+1 (555) 123-4567",
                "department", "CSE",
                "semester", 4);

        mockMvc.perform(post("/students")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.email").value(email));

        MvcResult createdStudent = mockMvc.perform(get("/students/search")
                        .header("Authorization", "Bearer " + token)
                        .param("keyword", uniqueName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].firstName").value(uniqueName))
                .andReturn();

        JsonNode createdResponse = objectMapper.readTree(
                createdStudent.getResponse().getContentAsString());
        long studentId = createdResponse.path("data").get(0).path("id").asLong();

        mockMvc.perform(get("/students/department")
                        .header("Authorization", "Bearer " + token)
                        .param("department", "CSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.id == " + studentId + ")]").exists());

        mockMvc.perform(get("/students/semester")
                        .header("Authorization", "Bearer " + token)
                        .param("semester", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.id == " + studentId + ")]").exists());

        mockMvc.perform(get("/students/page")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "email")
                        .param("sortDir", "asc")
                        .param("keyword", uniqueName)
                        .param("department", " CSE ")
                        .param("semester", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(studentId));

        mockMvc.perform(get("/students/page")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "0")
                        .param("size", "1")
                        .param("sortBy", "email")
                        .param("sortDir", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));

        Map<String, Object> updatedStudent = Map.of(
                "firstName", uniqueName,
                "lastName", "Updated",
                "email", email,
                "phoneNumber", "+1 (555) 123-4567",
                "department", "CSE",
                "semester", 5);
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/students/{id}", studentId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.lastName").value("Updated"))
                .andExpect(jsonPath("$.data.semester").value(5));

        mockMvc.perform(get("/students/{id}", studentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.lastName").value("Updated"));

        mockMvc.perform(delete("/students/{id}", studentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/students/{id}", studentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/students/{id}", studentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        "Student not found with ID: " + studentId));

        Map<String, Object> invalidStudent = Map.of(
                "firstName", uniqueName,
                "lastName", "Invalid",
                "email", "invalid-email",
                "phoneNumber", "call-me",
                "department", "CSE",
                "semester", 9);
        mockMvc.perform(post("/students")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidStudent)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void studentPaginationRejectsInvalidPageSizeAndSortField() throws Exception {
        String token = loginAndGetToken();

        mockMvc.perform(get("/students/page")
                        .header("Authorization", "Bearer " + token)
                        .param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Page size must be between 1 and 100."));

        mockMvc.perform(get("/students/page")
                        .header("Authorization", "Bearer " + token)
                        .param("sortBy", "password"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Unsupported student sort field."));
    }

    private String loginAndGetToken() throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson()))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("token")
                .asText();
    }

    private String loginJson() throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "username", "admin",
                "password", TEST_PASSWORD));
    }
}
