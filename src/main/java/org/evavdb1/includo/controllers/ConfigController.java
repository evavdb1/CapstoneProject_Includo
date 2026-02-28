package org.evavdb1.includo.controllers;

import org.evavdb1.includo.dto.response.AdminContactResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/config")
@CrossOrigin
public class ConfigController {

    @GetMapping("/admin-contact")
    public ResponseEntity<AdminContactResponse> getAdminContact() {
        AdminContactResponse contact = new AdminContactResponse(
                "Admin & Beheer uit .java",
                "contact@includo.be",
                "+32 123 45 67 89"
        );
        return ResponseEntity.ok(contact);
    }
}