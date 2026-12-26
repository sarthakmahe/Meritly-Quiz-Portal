package com.Exam.Backend.Controller;


import com.Exam.Backend.Model.Role;
import com.Exam.Backend.Model.User;
import com.Exam.Backend.Model.userRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import com.Exam.Backend.Service.*;
import com.Exam.Backend.Repository.userRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/user")
public class userController {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleAccountError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode()).body(Map.of("message", error.getReason()));
    }

    @Autowired
    private userService userService;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private userRepository userRepository;

    @PostMapping("/")
    public User createUser(@RequestBody User user) throws Exception {
        user.setPassword(this.bCryptPasswordEncoder.encode(user.getPassword()));
        Set<userRole> roles=new HashSet<>();
        Role role=new Role();

        boolean wantsAdmin="ADMINISTRATOR".equalsIgnoreCase(user.getAccountType());
        boolean hasAdmin=this.userRepository.findAll().stream()
                .anyMatch(existingUser -> existingUser.getAuthorities().stream()
                        .anyMatch(authority -> "ADMIN".equals(authority.getAuthority())));

        if(wantsAdmin){
            if(hasAdmin){
                throw new ResponseStatusException(HttpStatus.CONFLICT, "An administrator account already exists. Sign in as a teacher and create additional administrators from the dashboard.");
            }
            role.setRoleName("ADMIN");
            role.setRoleId(11L);
        }else{
            role.setRoleName("NORMAL");
            role.setRoleId(10L);
        }

        userRole userRole=new userRole();
        userRole.setUser(user);
        userRole.setRole(role);

        roles.add(userRole);
        return this.userService.createUser(user,roles);
    }

    @PostMapping("/admin")
    public User createAdmin(@RequestBody User user) throws Exception {
        user.setPassword(this.bCryptPasswordEncoder.encode(user.getPassword()));
        Set<userRole> roles=new HashSet<>();
        Role role=new Role();
        role.setRoleName("ADMIN");
        role.setRoleId(11L);

        userRole userRole=new userRole();
        userRole.setUser(user);
        userRole.setRole(role);
        roles.add(userRole);
        return this.userService.createUser(user, roles);
    }

    @GetMapping("/{username}")
    public User getUser(@PathVariable("username") String username){
        return this.userService.getUser(username);
    }

    @GetMapping("/")
    public List<User> getAllUsers(){
        return this.userService.getAllUsers();
    }


    @DeleteMapping("/{id}")
    public List<User> deleteUser(@PathVariable("id") Long id){
       return this.userService.deleteUser(id);
    }

    @PutMapping("/{id}")
    public User updateUser(@PathVariable("id") Long id,@RequestBody User existUser) throws Exception {
        return this.userService.updateUser(id,existUser);
    }
}
