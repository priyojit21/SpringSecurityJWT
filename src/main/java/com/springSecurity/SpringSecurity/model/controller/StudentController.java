package com.springSecurity.SpringSecurity.model.controller;

import com.springSecurity.SpringSecurity.jwt.JwtUtils;
import com.springSecurity.SpringSecurity.jwt.LoginRequest;
import com.springSecurity.SpringSecurity.jwt.LoginResponse;
import com.springSecurity.SpringSecurity.model.Student;
//import com.springSecurity.SpringSecurity.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/student")
public class StudentController {

    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private AuthenticationManager authenticationManager;

//    private final StudentService studentService;
//
//    @Autowired
//    public StudentController(StudentService studentService) {
//        this.studentService = studentService;
//    }
//
//    @GetMapping("/get")
//    public ResponseEntity<List<Student>> getStudents() {
//        List<Student> students = studentService.getStudents();
//        return ResponseEntity.ok(students);
//    }
//
//    @PostMapping("/add")
//    public ResponseEntity<Student> addStudent(@RequestBody Student student) {
//        Student stu = studentService.addStudent(student);
//        return  ResponseEntity.ok(stu);
//    }
//
//    @DeleteMapping(path = "{Id}")
//    public ResponseEntity<?> deleteStudent(@PathVariable("Id") Long Id) {
//        studentService.deleteEmployee(Id);
//        return ResponseEntity.ok("Student Deleted Success");
//    }

    @GetMapping("/check")
    public ResponseEntity<?> checkHealth() {
        return ResponseEntity.ok("Server up");
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user")
    public ResponseEntity<?> userHealth() {
        return ResponseEntity.ok("I am user");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public ResponseEntity<?> adminHealth() {
        return ResponseEntity.ok("I am admin");
    }

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
       //authenticate first
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(),loginRequest.getPassword()));
        }
        catch (AuthenticationException exception) {
            Map<String,Object> map = new HashMap<>();
            map.put("message","Bad credentials");
            map.put("status",false);
            return new ResponseEntity<Object>(map, HttpStatus.NOT_FOUND);
        }

        //if valid set context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        //generate jwt token
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwtToken = jwtUtils.generateTokenFromUsername(userDetails);

        //getting roles and passing in response
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        LoginResponse response = new LoginResponse(jwtToken,userDetails.getUsername(),roles);
        return ResponseEntity.ok(response);

    }

}
