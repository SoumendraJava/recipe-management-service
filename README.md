# Recipe Management Service

## Description:

This service will allow you to manage favourite recipes and filter.

## Functionalities

- User can add, update, delete and fetch recipes. Example:
  1. Search recipe by name.
  2. Search recipe by id.
  3. Delete recipe by id.
  4. Add new recipe.
- User can filter available recipes based on different criteria. Examples:
  1. Is the dish vegetarian or not.
  2. The number of servings.
  3. Specific ingredients (either include or exclude).
  4. Text search within the instructions.


## Tech Stack

- Java 21
- Spring Boot
- Spring Web
- Spring Data MongoDB, Bean Validation
- MongoDB (local instance, default port 27017)
- MapStruct 1.6.3 for entity/DTO mapping
- springdoc-openapi 3.x (Swagger UI + OpenAPI JSON)
- JUnit 5 (Jupiter), Mockito, AssertJ

## Pre-requisite

- Java 21
- Maven
- Git bash (Or any IDE from where you can connect to git)

## Steps to run the application

- Checkout the code / Download from git repo(https://github.com/SoumendraJava/recipe-management-service.git)
- checkout : open git bash and run command `git clone https://github.com/SoumendraJava/recipe-management-service.git`
- open command prompt(cmd)
- go inside the project folder
- run command `mvn clean install`
- once its successfully build run command `mvn spring-boot: run`

Now application is up and running (http://localhost:8080/swagger-ui/index.html)