
package com.Exam.Backend;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = encoder.encode("Admin@123");

        System.out.println("Encrypted Password: " + password);
    }
}

