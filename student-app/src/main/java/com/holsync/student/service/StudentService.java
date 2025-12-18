package com.holsync.student.service;

import com.holsync.student.request.StudentRequest;
import com.holsync.student.response.StudentResponse;

public interface StudentService {
    public StudentResponse createStudent(StudentRequest studentRequest);

    public StudentResponse getStudentById(int id);
}
