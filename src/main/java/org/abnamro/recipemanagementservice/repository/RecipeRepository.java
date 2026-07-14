package org.abnamro.recipemanagementservice.repository;

import org.abnamro.recipemanagementservice.model.Recipe;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface RecipeRepository extends MongoRepository<Recipe, String>,
        RecipeCustomRepository {
}