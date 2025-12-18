package com.holsync.student.controller;

import com.holsync.student.request.StudentRequest;
import com.holsync.student.response.StudentResponse;
import com.holsync.student.service.StudentService;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/student")
@RestController
@RefreshScope
public class StudentController {

    StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('admin') or hasRole('student')")
    public ResponseEntity<StudentResponse>getStudentByID(@PathVariable int id){
        StudentResponse studentResponse = studentService.getStudentById(id);
        return new ResponseEntity<>(studentResponse, HttpStatus.OK);
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('admin')")
    public ResponseEntity<StudentResponse>createStudent(@RequestBody StudentRequest studentRequest){
        StudentResponse  studentResponse = studentService.createStudent(studentRequest);
        return new ResponseEntity<>(studentResponse, HttpStatus.CREATED);
    }

}
