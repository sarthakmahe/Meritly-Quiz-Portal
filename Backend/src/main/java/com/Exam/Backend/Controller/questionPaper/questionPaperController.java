package com.Exam.Backend.Controller.questionPaper;

import com.Exam.Backend.Model.questionPaper.QuestionPaper;
import com.Exam.Backend.Service.questionPaper.questionPaperService;
import com.Exam.Backend.Model.User;
import com.Exam.Backend.Repository.questionPaper.questionPaperRepository;
import com.Exam.Backend.Repository.userRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.security.Principal;

@RestController
@RequestMapping("/questionPaper")
@CrossOrigin(origins = "http://localhost:4200")
public class questionPaperController {

    @Autowired
    private questionPaperService questionPaperService;

    @Autowired
    private questionPaperRepository questionPaperRepository;

    @Autowired
    private userRepository userRepository;

    @PostMapping("/add")
    public QuestionPaper addQuestionPaper(@RequestBody QuestionPaper questionPaper, Principal principal) {
        questionPaper.setOwner(this.userRepository.findByUsername(principal.getName()));
        return questionPaperService.addQuestionPaper(questionPaper);
    }

    @PutMapping("/update/{id}")
    public QuestionPaper updateQuestionPaper(@PathVariable("id") Long id, @RequestBody QuestionPaper questionPaper) throws Exception {
        return questionPaperService.updateQuestionPaper(id, questionPaper);
    }

    @GetMapping("/getAll")
    public List<QuestionPaper> getAllQuestionPapers(Principal principal) {
        User user=this.userRepository.findByUsername(principal.getName());
        boolean admin=user.getAuthorities().stream()
                .anyMatch(authority -> "ADMIN".equals(authority.getAuthority()));
        if(admin){
            return questionPaperRepository.findByOwner(user);
        }
        return questionPaperService.getAllQuestionPapers();
    }

    @DeleteMapping("/delete/{qid}")
    public void deleteQuestionPaper(@PathVariable("qid") Long qid) throws Exception {
        questionPaperService.deleteQuestionPaper(qid);
    }

    @GetMapping("/{quizId}")
    public QuestionPaper getQuestionPaperById(@PathVariable("quizId") Long quizId) {
        return questionPaperService.getQuestionPaperById(quizId);
    }
}
