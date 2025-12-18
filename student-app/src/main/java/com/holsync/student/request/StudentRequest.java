package com.holsync.student.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class StudentRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    // Address fields
    private String street;
    private String city;
}
