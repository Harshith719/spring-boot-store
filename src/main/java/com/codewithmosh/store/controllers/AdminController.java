package com.codewithmosh.store.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    @GetMapping("/hello")
    public ResponseEntity<?>  getAdmin(){
        return ResponseEntity.status(HttpStatus.OK).body("WELCOME ADMIN!");
    }
}
