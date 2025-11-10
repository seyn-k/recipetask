# Recipe Application

This is a full-stack recipe application built with Spring Boot and React.

## Project Structure

```
recipe-api/     # Backend Spring Boot application
recipe-ui/      # Frontend React application
```

## Backend Setup

1. Navigate to the backend directory:
```bash
cd recipe-api
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The backend will start on http://localhost:8080

## Frontend Setup

1. Navigate to the frontend directory:
```bash
cd recipe-ui
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm start
```

The frontend will start on http://localhost:3000

## API Documentation

### Get All Recipes (Paginated)
```
GET /api/recipes?page=1&limit=10
```

### Search Recipes
```
GET /api/recipes/search
```

Query Parameters:
- title: Search by recipe title (partial match)
- cuisine: Filter by cuisine
- ratingGt: Filter by rating greater than
- ratingLt: Filter by rating less than
- ratingEq: Filter by rating equals
- totalTimeGt: Filter by total time greater than
- totalTimeLt: Filter by total time less than
- totalTimeEq: Filter by total time equals
- caloriesGt: Filter by calories greater than
- caloriesLt: Filter by calories less than
- caloriesEq: Filter by calories equals

## Sample cURL Requests

Get all recipes (first page):
```bash
curl http://localhost:8080/api/recipes
```

Search recipes:
```bash
curl "http://localhost:8080/api/recipes/search?title=pasta&cuisine=italian&ratingGt=4"
```