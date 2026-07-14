package org.abnamro.recipemanagementservice.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "recipes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recipe {
    @Id
    private String id;
    private String name;
    private boolean vegetarian;
    private int numberOfServings;
    private String instructions;
    @Builder.Default
    private List<String> ingredients = new ArrayList<>();
}