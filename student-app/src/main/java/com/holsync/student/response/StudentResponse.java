package com.holsync.student.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class StudentResponse {
    private Integer studentId;
    private String firstName;
    private AddressResponse addressResponse;
}
