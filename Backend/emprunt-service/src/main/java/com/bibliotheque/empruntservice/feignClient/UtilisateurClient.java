package com.bibliotheque.empruntservice.feignClient;

import com.bibliotheque.empruntservice.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "utilisateur-service")
public interface UtilisateurClient {
    @GetMapping("/api/users/{id}")
    UserDto findById(@PathVariable("id") Long id);
}