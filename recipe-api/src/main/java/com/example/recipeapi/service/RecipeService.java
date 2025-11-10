package com.example.recipeapi.service;

import com.example.recipeapi.model.Recipe;
import com.example.recipeapi.repository.RecipeRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    public Page<Recipe> getAllRecipes(int page, int limit) {
        return recipeRepository.findAll(
            PageRequest.of(page - 1, limit, Sort.by(Sort.Direction.DESC, "rating"))
        );
    }

    public long getRecipeCount() {
        return recipeRepository.count();
    }

    public List<Recipe> searchRecipes(String title, String cuisine, 
                                    Map<String, Float> ratingFilters,
                                    Map<String, Integer> timeFilters,
                                    Map<String, Integer> caloriesFilters) {
        
        return recipeRepository.findAll((Specification<Recipe>) (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (title != null && !title.isEmpty()) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("title")),
                    "%" + title.toLowerCase() + "%"
                ));
            }

            if (cuisine != null && !cuisine.isEmpty()) {
                predicates.add(criteriaBuilder.equal(
                    criteriaBuilder.lower(root.get("cuisine")),
                    cuisine.toLowerCase()
                ));
            }

            if (ratingFilters != null) {
                if (ratingFilters.containsKey("gt")) {
                    predicates.add(criteriaBuilder.greaterThan(
                        root.get("rating"), ratingFilters.get("gt")
                    ));
                }
                if (ratingFilters.containsKey("lt")) {
                    predicates.add(criteriaBuilder.lessThan(
                        root.get("rating"), ratingFilters.get("lt")
                    ));
                }
                if (ratingFilters.containsKey("eq")) {
                    predicates.add(criteriaBuilder.equal(
                        root.get("rating"), ratingFilters.get("eq")
                    ));
                }
            }

            if (timeFilters != null) {
                if (timeFilters.containsKey("gt")) {
                    predicates.add(criteriaBuilder.greaterThan(
                        root.get("totalTime"), timeFilters.get("gt")
                    ));
                }
                if (timeFilters.containsKey("lt")) {
                    predicates.add(criteriaBuilder.lessThan(
                        root.get("totalTime"), timeFilters.get("lt")
                    ));
                }
                if (timeFilters.containsKey("eq")) {
                    predicates.add(criteriaBuilder.equal(
                        root.get("totalTime"), timeFilters.get("eq")
                    ));
                }
            }

            // Handle calories filtering using H2's JSON functions
            if (caloriesFilters != null) {
                String jsonPath = "$.calories";
                if (caloriesFilters.containsKey("gt")) {
                    predicates.add(criteriaBuilder.greaterThan(
                        criteriaBuilder.function("json_value", Integer.class,
                            root.get("nutrients"), criteriaBuilder.literal(jsonPath)
                        ),
                        caloriesFilters.get("gt")
                    ));
                }
                if (caloriesFilters.containsKey("lt")) {
                    predicates.add(criteriaBuilder.lessThan(
                        criteriaBuilder.function("json_value", Integer.class,
                            root.get("nutrients"), criteriaBuilder.literal(jsonPath)
                        ),
                        caloriesFilters.get("lt")
                    ));
                }
                if (caloriesFilters.containsKey("eq")) {
                    predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.function("json_value", Integer.class,
                            root.get("nutrients"), criteriaBuilder.literal(jsonPath)
                        ),
                        caloriesFilters.get("eq")
                    ));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        });
    }
}