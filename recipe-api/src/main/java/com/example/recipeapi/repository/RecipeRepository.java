package com.example.recipeapi.repository;

import com.example.recipeapi.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long>, JpaSpecificationExecutor<Recipe> {
    List<Recipe> findByTitleContainingIgnoreCase(String title);
    List<Recipe> findByCuisineIgnoreCase(String cuisine);
}