import React, { useState, useEffect } from 'react';
import axios from 'axios';
import {
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Paper,
  TextField, Select, MenuItem, Drawer, IconButton, Typography, Box,
  Pagination, FormControl, InputLabel
} from '@mui/material';
import CloseIcon from '@mui/icons-material/Close';
import StarIcon from '@mui/icons-material/Star';
import StarBorderIcon from '@mui/icons-material/StarBorder';
import ExpandMoreIcon from '@mui/icons-material/ExpandMore';
import ExpandLessIcon from '@mui/icons-material/ExpandLess';

const API_BASE_URL = 'http://localhost:8080/api';

const RecipeApp = () => {
  const [recipes, setRecipes] = useState([]);
  const [page, setPage] = useState(1);
  const [limit, setLimit] = useState(10);
  const [totalRecipes, setTotalRecipes] = useState(0);
  const [selectedRecipe, setSelectedRecipe] = useState(null);
  const [sortConfig, setSortConfig] = useState({
    key: 'rating',
    direction: 'desc'
  });
  const [filters, setFilters] = useState({
    title: '',
    cuisine: '',
    rating: '',
    totalTime: ''
  });
  const [timeExpanded, setTimeExpanded] = useState(false);

  useEffect(() => {
    fetchRecipes();
  }, [page, limit]);

  const fetchRecipes = async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/recipes`, {
        params: { page, limit }
      });
      setRecipes(response.data.data);
      setTotalRecipes(response.data.total);
    } catch (error) {
      console.error('Error fetching recipes:', error);
    }
  };

  const handleSearch = async () => {
    try {
      const params = {};
      if (filters.title) params.title = filters.title;
      if (filters.cuisine) params.cuisine = filters.cuisine;
      if (filters.rating) params.ratingGt = filters.rating;
      if (filters.totalTime) params.totalTimeGt = filters.totalTime;

      const response = await axios.get(`${API_BASE_URL}/recipes/search`, { params });
      setRecipes(response.data.data);
    } catch (error) {
      console.error('Error searching recipes:', error);
    }
  };

  const handleFilterChange = (field, value) => {
    setFilters(prev => ({ ...prev, [field]: value }));
  };

  const handleSort = (key) => {
    let direction = 'asc';
    if (sortConfig.key === key && sortConfig.direction === 'asc') {
      direction = 'desc';
    }
    setSortConfig({ key, direction });
    
    const sortedRecipes = [...recipes].sort((a, b) => {
      if (a[key] == null || a[key] === '') return 1;
      if (b[key] == null || b[key] === '') return -1;
      
      let aValue = a[key];
      let bValue = b[key];
      
      // Convert string numbers to floats for numeric comparison
      if (key === 'rating' || key === 'totalTime') {
        aValue = parseFloat(aValue) || 0; // use 0 if NaN
        bValue = parseFloat(bValue) || 0; // use 0 if NaN
      }
      
      if (typeof aValue === 'number' && typeof bValue === 'number') {
        return direction === 'asc' ? aValue - bValue : bValue - aValue;
      }
      
      // Default to string comparison
      return direction === 'asc'
        ? String(aValue).localeCompare(String(bValue))
        : String(bValue).localeCompare(String(aValue));
    });
    
    setRecipes(sortedRecipes);
  };

  const renderStarRating = (rating) => {
    const numericRating = parseFloat(rating) || 0;
    const stars = [];
    for (let i = 1; i <= 5; i++) {
      stars.push(
        i <= numericRating ? <StarIcon key={i} color="primary" /> : <StarBorderIcon key={i} />
      );
    }
    return (
      <Box sx={{ display: 'flex', alignItems: 'center' }}>
        <Box sx={{ display: 'flex', mr: 1 }}>{stars}</Box>
        <Typography variant="body2" color="text.secondary">
          ({numericRating.toFixed(1)})
        </Typography>
      </Box>
    );
  };

  return (
    <div style={{ padding: '20px' }}>
      <Box sx={{ mb: 3 }}>
        <Typography variant="h4" gutterBottom>Recipe Database</Typography>
        <Box sx={{ display: 'flex', gap: 2, mb: 2 }}>
          <TextField
            label="Search by Title"
            value={filters.title}
            onChange={(e) => handleFilterChange('title', e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
          />
          <FormControl sx={{ minWidth: 120 }}>
            <InputLabel>Cuisine</InputLabel>
            <Select
              value={filters.cuisine}
              onChange={(e) => handleFilterChange('cuisine', e.target.value)}
              label="Cuisine"
            >
              <MenuItem value="">All</MenuItem>
              <MenuItem value="Italian">Italian</MenuItem>
              <MenuItem value="Mexican">Mexican</MenuItem>
              <MenuItem value="Indian">Indian</MenuItem>
              {/* Add more cuisines */}
            </Select>
          </FormControl>
          <TextField
            label="Minimum Rating"
            type="number"
            value={filters.rating}
            onChange={(e) => handleFilterChange('rating', e.target.value)}
            inputProps={{ min: 0, max: 5, step: 0.1 }}
          />
        </Box>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell 
                onClick={() => handleSort('title')}
                sx={{ cursor: 'pointer', userSelect: 'none' }}
              >
                Title
                {sortConfig.key === 'title' && (
                  sortConfig.direction === 'asc' ? ' ↑' : ' ↓'
                )}
              </TableCell>
              <TableCell>Cuisine</TableCell>
              <TableCell 
                onClick={() => handleSort('rating')}
                sx={{ cursor: 'pointer', userSelect: 'none' }}
              >
                Rating
                {sortConfig.key === 'rating' && (
                  sortConfig.direction === 'asc' ? ' ↑' : ' ↓'
                )}
              </TableCell>
              <TableCell 
                onClick={() => handleSort('totalTime')}
                sx={{ cursor: 'pointer', userSelect: 'none' }}
              >
                Total Time
                {sortConfig.key === 'totalTime' && (
                  sortConfig.direction === 'asc' ? ' ↑' : ' ↓'
                )}
              </TableCell>
              <TableCell>Serves</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {recipes.map((recipe) => (
              <TableRow 
                key={recipe.id}
                hover
                onClick={() => setSelectedRecipe(recipe)}
                sx={{ cursor: 'pointer' }}
              >
                <TableCell>{recipe.title}</TableCell>
                <TableCell>{recipe.cuisine}</TableCell>
                <TableCell>{renderStarRating(recipe.rating)}</TableCell>
                <TableCell>{recipe.totalTime} mins</TableCell>
                <TableCell>{recipe.serves}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Box sx={{ mt: 2, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <FormControl sx={{ minWidth: 120 }}>
          <InputLabel>Results per page</InputLabel>
          <Select
            value={limit}
            onChange={(e) => setLimit(e.target.value)}
            label="Results per page"
          >
            <MenuItem value={10}>10</MenuItem>
            <MenuItem value={25}>25</MenuItem>
            <MenuItem value={50}>50</MenuItem>
          </Select>
        </FormControl>
        <Pagination
          count={Math.ceil(totalRecipes / limit)}
          page={page}
          onChange={(e, value) => setPage(value)}
        />
      </Box>

      <Drawer
        anchor="right"
        open={Boolean(selectedRecipe)}
        onClose={() => setSelectedRecipe(null)}
      >
        {selectedRecipe && (
          <Box sx={{ width: 400, p: 3 }}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
              <Typography variant="h6">{selectedRecipe.title}</Typography>
              <IconButton onClick={() => setSelectedRecipe(null)}>
                <CloseIcon />
              </IconButton>
            </Box>

            <Typography variant="subtitle1" gutterBottom>
              {selectedRecipe.cuisine}
            </Typography>

            <Typography variant="body1" paragraph>
              {selectedRecipe.description}
            </Typography>

            <Box 
              sx={{ cursor: 'pointer', mb: 2 }}
              onClick={() => setTimeExpanded(!timeExpanded)}
            >
              <Typography variant="h6" sx={{ display: 'flex', alignItems: 'center' }}>
                Total Time: {selectedRecipe.totalTime} mins
                {timeExpanded ? <ExpandLessIcon /> : <ExpandMoreIcon />}
              </Typography>
            </Box>

            {timeExpanded && (
              <Box sx={{ ml: 2, mb: 2 }}>
                <Typography>Prep Time: {selectedRecipe.prepTime} mins</Typography>
                <Typography>Cook Time: {selectedRecipe.cookTime} mins</Typography>
              </Box>
            )}

            <Typography variant="h6" gutterBottom>Nutrition Information</Typography>
            <TableContainer component={Paper} sx={{ mb: 2 }}>
              <Table size="small">
                <TableBody>
                  {selectedRecipe.nutrients && Object.entries(selectedRecipe.nutrients).map(([key, value]) => (
                    <TableRow key={key}>
                      <TableCell component="th" scope="row">
                        {key.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase())}
                      </TableCell>
                      <TableCell align="right">{value}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          </Box>
        )}
      </Drawer>
    </div>
  );
};

export default RecipeApp;