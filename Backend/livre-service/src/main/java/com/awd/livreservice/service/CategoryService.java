package com.awd.livreservice.service;

import com.awd.livreservice.entity.Category;
import com.awd.livreservice.repository.BookRepository;
import com.awd.livreservice.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository repo;

    @Autowired
    private BookRepository bookRepo;

    public List<Category> getAll() {
        return repo.findAll();
    }

    // 404 si la categorie n'existe pas
    public Category getById(String id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categorie introuvable"));
    }

    // 400 si nom vide, 409 si le nom existe deja
    public Category create(Category category) {
        if (category.getName() == null || category.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom de categorie obligatoire");
        }
        if (repo.existsByNameIgnoreCase(category.getName().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette categorie existe deja");
        }
        category.setId(null);
        category.setName(category.getName().trim());
        return repo.save(category);
    }

    // 404 si inexistante, 400 si nom vide, 409 si le nom est pris par une autre categorie
    public Category update(String id, Category category) {
        Category existing = getById(id);
        if (category.getName() == null || category.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom de categorie obligatoire");
        }
        String newName = category.getName().trim();
        if (!existing.getName().equalsIgnoreCase(newName) && repo.existsByNameIgnoreCase(newName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette categorie existe deja");
        }
        existing.setName(newName);
        existing.setDescription(category.getDescription());
        return repo.save(existing);
    }

    // 404 si inexistante, 409 si des livres utilisent encore cette categorie
    public void delete(String id) {
        getById(id);
        if (bookRepo.existsByCategoryId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer : des livres utilisent cette categorie");
        }
        repo.deleteById(id);
    }
}
