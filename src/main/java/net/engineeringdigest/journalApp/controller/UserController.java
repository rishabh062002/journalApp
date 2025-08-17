package net.engineeringdigest.journalApp.controller;


import lombok.extern.slf4j.Slf4j;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.repository.UserRepo;
import net.engineeringdigest.journalApp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userEntityService;

    @Autowired
    private UserRepo userRepo;

    @PutMapping
    public ResponseEntity<?> updateUser(@RequestBody User user) {

        log.info("Received request to update user: {}", user);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String userName = authentication.getName();
        log.info("Authenticated user name: {}", userName);

        User userInDB = userEntityService.findByUserName(userName);

        if (userInDB == null) {
            log.error("No user found in DB with username: {}", userName);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        log.info("Updating user data in DB for user: {}", userName);
        userInDB.setUserName(user.getUserName());
        userInDB.setPassword(user.getPassword());
        userEntityService.saveNewUser(userInDB);
        log.info("User updated successfully: {}", userInDB);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping
    public ResponseEntity<?> deleteUser(){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        userRepo.deleteByUserName(authentication.getName());

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
