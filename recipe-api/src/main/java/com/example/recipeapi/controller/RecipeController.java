package com.example.recipeapi.controller;

import com.example.recipeapi.dto.PagedRecipeResponse;
import com.example.recipeapi.model.Recipe;
import com.example.recipeapi.service.RecipeService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "http://localhost:3000")
public class RecipeController {
    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Recipe API is running");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getRecipeCount() {
        Map<String, Long> response = new HashMap<>();
        response.put("count", recipeService.getRecipeCount());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PagedRecipeResponse<Recipe>> getAllRecipes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        
        Page<Recipe> recipePage = recipeService.getAllRecipes(page, limit);
        
        PagedRecipeResponse<Recipe> response = new PagedRecipeResponse<>(
            page,
            limit,
            recipePage.getTotalElements(),
            recipePage.getContent()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, List<Recipe>>> searchRecipes(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) String rating,
            @RequestParam(required = false) String calories,
            @RequestParam(required = false) String totalTime) {

        Map<String, Float> ratingFilters = new HashMap<>();
        Map<String, Integer> timeFilters = new HashMap<>();
        Map<String, Integer> caloriesFilters = new HashMap<>();

        if (rating != null) {
            try {
                if (rating.startsWith(">=")) {
                    ratingFilters.put("gt", Float.parseFloat(rating.substring(2)));
                } else if (rating.startsWith("<=")) {
                    ratingFilters.put("lt", Float.parseFloat(rating.substring(2)));
                } else if (rating.startsWith(">")) {
                    ratingFilters.put("gt", Float.parseFloat(rating.substring(1)));
                } else if (rating.startsWith("<")) {
                    ratingFilters.put("lt", Float.parseFloat(rating.substring(1)));
                } else if (rating.startsWith("=")) {
                    ratingFilters.put("eq", Float.parseFloat(rating.substring(1)));
                }
            } catch (NumberFormatException e) {
                // Handle invalid number format
            }
        }

        if (totalTime != null) {
            try {
                if (totalTime.startsWith(">=")) {
                    timeFilters.put("gt", Integer.parseInt(totalTime.substring(2)));
                } else if (totalTime.startsWith("<=")) {
                    timeFilters.put("lt", Integer.parseInt(totalTime.substring(2)));
                } else if (totalTime.startsWith(">")) {
                    timeFilters.put("gt", Integer.parseInt(totalTime.substring(1)));
                } else if (totalTime.startsWith("<")) {
                    timeFilters.put("lt", Integer.parseInt(totalTime.substring(1)));
                } else if (totalTime.startsWith("=")) {
                    timeFilters.put("eq", Integer.parseInt(totalTime.substring(1)));
                }
            } catch (NumberFormatException e) {
                // Handle invalid number format
            }
        }

        if (calories != null) {
            try {
                if (calories.startsWith(">=")) {
                    caloriesFilters.put("gt", Integer.parseInt(calories.substring(2)));
                } else if (calories.startsWith("<=")) {
                    caloriesFilters.put("lt", Integer.parseInt(calories.substring(2)));
                } else if (calories.startsWith(">")) {
                    caloriesFilters.put("gt", Integer.parseInt(calories.substring(1)));
                } else if (calories.startsWith("<")) {
                    caloriesFilters.put("lt", Integer.parseInt(calories.substring(1)));
                } else if (calories.startsWith("=")) {
                    caloriesFilters.put("eq", Integer.parseInt(calories.substring(1)));
                }
            } catch (NumberFormatException e) {
                // Handle invalid number format
            }
        }

        List<Recipe> recipes = recipeService.searchRecipes(
            title, cuisine, ratingFilters, timeFilters, caloriesFilters);

        Map<String, List<Recipe>> response = new HashMap<>();
        response.put("data", recipes);
        return ResponseEntity.ok(response);
    }
}