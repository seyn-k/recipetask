package com.example.recipeapi.config;

import com.example.recipeapi.model.Recipe;
import com.example.recipeapi.repository.RecipeRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(RecipeRepository repository) {
        return args -> {
            ObjectMapper mapper = new ObjectMapper();
            try {
                InputStream inputStream = new ClassPathResource("recipes.json").getInputStream();
                Map<String, Map<String, Object>> recipesMap = mapper.readValue(inputStream, new TypeReference<>() {});
                
                for (Map.Entry<String, Map<String, Object>> entry : recipesMap.entrySet()) {
                    Map<String, Object> recipeData = entry.getValue();
                    Recipe recipe = new Recipe();
                    
                    // Title is mandatory, skip if not present
                    String title = (String) recipeData.get("title");
                    if (title == null) {
                        continue;
                    }
                    recipe.setTitle(title);
                    
                    // Set other fields
                    recipe.setContinent((String) recipeData.get("Contient")); // Note: typo in JSON
                    recipe.setCountryState((String) recipeData.get("Country_State"));
                    recipe.setCuisine((String) recipeData.get("cuisine"));
                    recipe.setUrl((String) recipeData.get("URL"));
                    recipe.setDescription((String) recipeData.get("description"));
                    recipe.setServes((String) recipeData.get("serves"));
                    
                    // Handle numeric fields carefully
                    Object rating = recipeData.get("rating");
                    if (rating != null && !rating.toString().equals("NaN")) {
                        recipe.setRating(Float.parseFloat(rating.toString()));
                    }
                    
                    Object prepTime = recipeData.get("prep_time");
                    if (prepTime != null && !prepTime.toString().equals("NaN")) {
                        recipe.setPrepTime(Integer.parseInt(prepTime.toString()));
                    }
                    
                    Object cookTime = recipeData.get("cook_time");
                    if (cookTime != null && !cookTime.toString().equals("NaN")) {
                        recipe.setCookTime(Integer.parseInt(cookTime.toString()));
                    }
                    
                    Object totalTime = recipeData.get("total_time");
                    if (totalTime != null && !totalTime.toString().equals("NaN")) {
                        recipe.setTotalTime(Integer.parseInt(totalTime.toString()));
                    }
                    
                    @SuppressWarnings("unchecked")
                    Map<String, Object> nutrients = (Map<String, Object>) recipeData.get("nutrients");
                    recipe.setNutrients(nutrients);
                    
                    // Handle arrays/lists
                    @SuppressWarnings("unchecked")
                    List<String> ingredients = (List<String>) recipeData.get("ingredients");
                    if (ingredients == null) {
                        ingredients = new ArrayList<>();
                    }
                    recipe.setIngredients(ingredients);
                    
                    @SuppressWarnings("unchecked")
                    List<String> instructions = (List<String>) recipeData.get("instructions");
                    if (instructions == null) {
                        instructions = new ArrayList<>();
                    }
                    recipe.setInstructions(instructions);
                    
                    repository.save(recipe);
                }
            } catch (Exception e) {
                throw new RuntimeException("Could not initialize database", e);
            }
        };
    }
}