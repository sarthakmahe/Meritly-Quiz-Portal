
package com.Exam.Backend;

import com.Exam.Backend.Model.questionPaper.QuestionPaper;
import com.Exam.Backend.Model.questionPaper.parentQuestion;
import com.Exam.Backend.Model.questionPaper.subQuestion;
import com.Exam.Backend.Controller.authController;
import com.Exam.Backend.Controller.userController;
import com.Exam.Backend.Model.User;
import com.Exam.Backend.Model.jwtRequest;
import com.Exam.Backend.Model.jwtResponse;
import com.Exam.Backend.Repository.questionPaper.questionPaperRepository;
import com.Exam.Backend.Repository.questionPaper.subQuestionRepository;
import com.Exam.Backend.Service.questionPaper.parentQuestionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.ResponseEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BackendApplicationTests {

    @Autowired
    private questionPaperRepository questionPaperRepository;

    @Autowired
    private parentQuestionService parentQuestionService;

    @Autowired
    private subQuestionRepository subQuestionRepository;

    @Autowired
    private userController userController;

    @Autowired
    private authController authController;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void administratorsCanSignUpAfterAnotherAdministratorExists(@Autowired MockMvc mvc, @Autowired ObjectMapper json) throws Exception {
        User administrator = new User();
        administrator.setUsername("existing-administrator");
        administrator.setPassword("test-password");
        userController.createAdmin(administrator);

        mvc.perform(post("/user/").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"second-admin\",\"password\":\"test-password\",\"accountType\":\"ADMINISTRATOR\"}"))
                .andExpect(status().isOk());

        String login = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"second-admin\",\"password\":\"test-password\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = json.readTree(login).get("token").asText();
        mvc.perform(get("/auth/currentUser").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorities[0].authority").value("ADMIN"));

        mvc.perform(post("/user/").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"existing-administrator\",\"password\":\"test-password\",\"accountType\":\"STUDENT\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("username is already in use")));
    }

    @Test
    void studentCanSignUpLogInAndLoadProfile(@Autowired MockMvc mvc, @Autowired ObjectMapper json) throws Exception {
        String origin = "http://localhost:4200";
        mvc.perform(options("/auth/login").header("Origin", origin))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origin));

        mvc.perform(post("/user/").header("Origin", origin).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student01","password":"test-password","accountType":"STUDENT"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("student01"));

        String response = mvc.perform(post("/auth/login").header("Origin", origin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student01","password":"test-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String token = json.readTree(response).get("token").asText();

        mvc.perform(get("/auth/currentUser").header("Origin", origin).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("student01"))
                .andExpect(jsonPath("$.authorities[0].authority").value("NORMAL"));
    }

    @Test
    @Transactional
    void addQuestionPersistsSubQuestionsWithTheirParent() {
        QuestionPaper paper = questionPaperRepository.save(new QuestionPaper());
        parentQuestion question = new parentQuestion();
        question.setQuestionPaper(paper);
        question.setQuestionContent("Explain inheritance.");

        subQuestion subQuestion = new subQuestion();
        subQuestion.setQuestionContent("Give one example.");
        question.setSubQuestions(List.of(subQuestion));

        parentQuestion savedQuestion = parentQuestionService.addQuestion(question);

        assertEquals(1, subQuestionRepository.findByParentQuestion(savedQuestion).size());
    }

    @Test
    @Transactional
    void administratorCreatedWithPaddedUsernameCanLogIn() throws Exception {
        User administrator = new User();
        administrator.setUsername("  dashboard-admin  ");
        administrator.setPassword("test-password");

        userController.createAdmin(administrator);

        ResponseEntity<jwtResponse> response = authController.login(
                new jwtRequest("  dashboard-admin  ", "test-password"));

        assertEquals("dashboard-admin", response.getBody().getUsername());
        assertNotNull(response.getBody().getToken());
    }
}
