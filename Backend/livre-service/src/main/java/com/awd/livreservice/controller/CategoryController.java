package com.awd.livreservice.controller;

import com.awd.livreservice.entity.Category;
import com.awd.livreservice.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService service;

    // GET /api/categories -> 200
    @GetMapping
    public List<Category> getAll() {
        return service.getAll();
    }

    // GET /api/categories/{id} -> 200, 404
    @GetMapping("/{id}")
    public Category getById(@PathVariable String id) {
        return service.getById(id);
    }

    // POST /api/categories -> 201, 400, 409
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category create(@RequestBody Category category) {
        return service.create(category);
    }

    // PUT /api/categories/{id} -> 200, 400, 404, 409
    @PutMapping("/{id}")
    public Category update(@PathVariable String id, @RequestBody Category category) {
        return service.update(id, category);
    }

    // DELETE /api/categories/{id} -> 204, 404, 409
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
