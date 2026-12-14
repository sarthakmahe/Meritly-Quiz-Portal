package com.Exam.Backend.Controller;

import com.Exam.Backend.Model.Exam.Category;
import com.Exam.Backend.Service.categoryService;
import com.Exam.Backend.Repository.categoryRepository;
import com.Exam.Backend.Repository.userRepository;
import com.Exam.Backend.Model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;



@RestController
@RequestMapping("/category")
@CrossOrigin(origins = "http://localhost:4200")
public class categoryController {

    @Autowired
    private categoryService categoryService;

    @Autowired
    private categoryRepository categoryRepository;

    @Autowired
    private userRepository userRepository;

    @PostMapping("/")
    public ResponseEntity<?> addCategory(@RequestBody Category category, Principal principal){
        User owner=this.userRepository.findByUsername(principal.getName());
        category.setOwner(owner);
        Category c=this.categoryService.addCategory(category);
        return ResponseEntity.ok(c);
    }

    @GetMapping("/")
    public ResponseEntity<?> getAllCategories(Principal principal){
        User user=this.userRepository.findByUsername(principal.getName());
        boolean admin=user.getAuthorities().stream()
                .anyMatch(authority -> "ADMIN".equals(authority.getAuthority()));
        if(admin){
            return ResponseEntity.ok(this.categoryRepository.findByOwner(user));
        }
        return ResponseEntity.ok(this.categoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    public Category getCategoryById(@PathVariable Long id){
        return this.categoryService.getCategoryById(id);
    }

    @PutMapping("/{id}")
    public Category updateCategory(@PathVariable Long id,@RequestBody Category category) throws Exception {
        return this.categoryService.updateCategory(id,category);
    }

    @DeleteMapping("/{id}")
    public void deleteCategory(@PathVariable Long id){
        this.categoryService.deleteCategory(id);
    }
}
