//package com.springSecurity.SpringSecurity.service;
//
//import com.springSecurity.SpringSecurity.model.Student;
//import com.springSecurity.SpringSecurity.model.repo.StudentRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class StudentService {
//
//    private final StudentRepository studentRepository;
//
//    @Autowired
//    public StudentService(StudentRepository studentRepository) {
//        this.studentRepository = studentRepository;
//    }
//
//    //add
//    public Student addStudent(Student student) {
//        return studentRepository.save(student);
//    }
//
//    //get
//    public List<Student> getStudents() {
//        return studentRepository.findAll();
//    }
//
//    //delete
//    public void deleteEmployee(Long Id) {
//        boolean exists = studentRepository.existsById(Id);
//        if(!exists) {
//            throw new IllegalStateException("No student found");
//        }
//        studentRepository.deleteById(Id);
//    }
//}
