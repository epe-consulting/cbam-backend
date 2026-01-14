import { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  Container,
  Box,
  Button,
  Typography,
  Paper,
  Grid,
  TextField,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
  Radio,
  RadioGroup,
  FormControlLabel,
  FormLabel,
} from '@mui/material';
import {
  ArrowBack,
  ArrowForward,
} from '@mui/icons-material';

const NewCalculation: React.FC = () => {
  const navigate = useNavigate();
  const { categoryParam, productTypeParam, processParam } = useParams<{ categoryParam?: string; productTypeParam?: string; processParam?: string }>();
  const [category, setCategory] = useState('');
  const [productName, setProductName] = useState('');
  const [step, setStep] = useState(1);
  const [aluminumProductType, setAluminumProductType] = useState('');
  const [productionProcess, setProductionProcess] = useState('');
  const [dataQualityLevel, setDataQualityLevel] = useState('');

  // Helper function to convert category name to URL slug
  const categoryToSlug = (cat: string) => {
    return cat.toLowerCase().split(/\s+/).join('-');
  };

  // Helper function to convert URL slug to category name
  const slugToCategory = (slug: string) => {
    return slug.split('-').map(word => word.charAt(0).toUpperCase() + word.slice(1)).join(' ');
  };

  // Helper function to convert product type to URL slug
  const productTypeToSlug = (productType: string) => {
    if (productType === 'products') {
      return 'al-products';
    }
    return productType; // 'unwrought' stays as is
  };

  // Helper function to convert URL slug to product type
  const slugToProductType = (slug: string) => {
    if (slug === 'al-products') {
      return 'products';
    }
    return slug; // 'unwrought' stays as is
  };

  // Helper function to convert production process to URL slug
  const processToSlug = (process: string) => {
    if (process === 'primary') return 'primary';
    if (process === 'secondary') return 'secundary';
    if (process === 'unknown') return 'dkn';
    return process;
  };

  // Helper function to convert URL slug to production process
  const slugToProcess = (slug: string) => {
    if (slug === 'primary') return 'primary';
    if (slug === 'secundary') return 'secondary';
    if (slug === 'dkn') return 'unknown';
    return slug;
  };

  // Initialize from URL params on mount
  useEffect(() => {
    if (categoryParam && !category) {
      const categoryFromUrl = slugToCategory(categoryParam);
      if (categories.includes(categoryFromUrl)) {
        setCategory(categoryFromUrl);
        setStep(2);
      }
    }
    if (productTypeParam && !aluminumProductType && (productTypeParam === 'unwrought' || productTypeParam === 'al-products')) {
      setAluminumProductType(slugToProductType(productTypeParam));
      if (productTypeParam === 'unwrought') {
        setStep(3);
      } else {
        setStep(4);
      }
    }
    if (processParam && !productionProcess && (processParam === 'primary' || processParam === 'secundary' || processParam === 'dkn')) {
      setProductionProcess(slugToProcess(processParam));
      setStep(4);
    }
  }, [categoryParam, productTypeParam, processParam]);


  const categories = [
    'Cement',
    'Iron and Steel',
    'Aluminium',
    'Fertilizers',
    'Electricity',
    'Hydrogen'
  ];

  const handleBackToDashboard = () => {
    navigate('/dashboard');
  };

  const handleNext = () => {
    if (step === 1) {
      if (!category || !productName) {
        return;
      }
      const slug = categoryToSlug(category);
      // Navigate first, then update step
      navigate(`/dashboard/new-calculation/${slug}`, { replace: true });
      setStep(2);
    } else if (step === 2) {
      // If Aluminium and no product type selected, don't proceed
      if (category === 'Aluminium' && !aluminumProductType) {
        return;
      }
      if (category === 'Aluminium' && aluminumProductType) {
        // If unwrought, go to production process question (step 3)
        // If products, go to calculation form (step 4)
        if (aluminumProductType === 'unwrought') {
          const slug = categoryToSlug(category);
          const productTypeSlug = productTypeToSlug(aluminumProductType);
          navigate(`/dashboard/new-calculation/${slug}/${productTypeSlug}`, { replace: true });
          setStep(3);
        } else {
          // For al-products, go directly to step 5 (calculation form)
          const slug = categoryToSlug(category);
          const productTypeSlug = productTypeToSlug(aluminumProductType);
          navigate(`/dashboard/new-calculation/${slug}/${productTypeSlug}`, { replace: true });
          setStep(5);
        }
      } else {
        setStep(3);
      }
    } else if (step === 3) {
      // Step 3 is the production process question for unwrought aluminium
      if (category === 'Aluminium' && aluminumProductType === 'unwrought' && !productionProcess) {
        return; // Validation
      }
      // If "Ne znam / miješano" is selected, treat it as "primarni" internally but keep 'unknown' for URL
      const finalProcess = productionProcess === 'unknown' ? 'primary' : productionProcess;
      setProductionProcess(finalProcess);
      // Navigate with production process in URL
      const slug = categoryToSlug(category);
      const productTypeSlug = productTypeToSlug(aluminumProductType);
      const processSlug = processToSlug(productionProcess); // Use original value for URL
      navigate(`/dashboard/new-calculation/${slug}/${productTypeSlug}/${processSlug}`, { replace: true });
      setStep(4); // Go to data quality level question
    } else if (step === 4) {
      // Step 4 is the data quality level question for unwrought aluminium
      if (category === 'Aluminium' && aluminumProductType === 'unwrought' && !dataQualityLevel) {
        return; // Validation
      }
      setStep(5); // Go to calculation form (A3, A4, or A5 based on selection)
    }
  };

  const handleBack = () => {
    if (step === 5) {
      // Going back from step 5 (calculation form) to step 4 (data quality question)
      if (category === 'Aluminium' && aluminumProductType === 'unwrought') {
        setDataQualityLevel('');
        setStep(4);
      } else {
        setStep(4);
      }
    } else if (step === 4) {
      // Going back from step 4 (data quality) to step 3 (production process)
      if (category === 'Aluminium' && aluminumProductType === 'unwrought') {
        // Go back to production process question (remove process from URL)
        const slug = categoryToSlug(category);
        const productTypeSlug = productTypeToSlug(aluminumProductType);
        navigate(`/dashboard/new-calculation/${slug}/${productTypeSlug}`, { replace: true });
        setProductionProcess('');
        setStep(3);
      } else {
        // For other cases, go back to step 2
        const slug = categoryToSlug(category);
        const productTypeSlug = productTypeToSlug(aluminumProductType);
        navigate(`/dashboard/new-calculation/${slug}/${productTypeSlug}`, { replace: true });
        setStep(2);
      }
    } else if (step === 3) {
      // Going back from step 3 to step 2
      if (category === 'Aluminium' && aluminumProductType) {
        // Go back to category URL (remove product type)
        const slug = categoryToSlug(category);
        navigate(`/dashboard/new-calculation/${slug}`, { replace: true });
        setAluminumProductType(''); // Clear product type when going back
        setStep(2);
      } else if (category) {
        // For non-Aluminium, go back to category URL
        const slug = categoryToSlug(category);
        navigate(`/dashboard/new-calculation/${slug}`, { replace: true });
        setStep(2);
      } else {
        setStep(2);
      }
    } else if (step === 2) {
      // Going back from step 2 to step 1
      navigate('/dashboard/new-calculation', { replace: true });
      setStep(1);
    } else if (step === 1) {
      navigate('/dashboard');
    }
  };

  return (
    <Container maxWidth="lg">
      <Box mb={4}>
        <Button startIcon={<ArrowBack />} onClick={handleBackToDashboard} sx={{ mb: 2 }}>
          Back to Dashboard
        </Button>
        <Typography variant="h4" component="h1" gutterBottom sx={{ fontWeight: 700 }}>
          New CBAM Calculation
        </Typography>
        <Typography variant="h6" color="text.secondary">
          Calculate embedded emissions for your products
        </Typography>
      </Box>

      <Paper elevation={2} sx={{ p: 4, borderRadius: 2 }}>
        {step === 1 && (
          <>
            <Typography variant="h5" component="h2" gutterBottom sx={{ fontWeight: 600, mb: 3 }}>
              Product Information
            </Typography>
            <Grid container spacing={3}>
              <Grid size={{ xs: 12, md: 6 }}>
                <TextField 
                  fullWidth 
                  label="Product Name" 
                  variant="outlined"
                  value={productName}
                  onChange={(e) => setProductName(e.target.value)}
                />
              </Grid>
              <Grid size={{ xs: 12, md: 6 }}>
                <FormControl fullWidth>
                  <InputLabel>Product Category</InputLabel>
                  <Select
                    value={category}
                    label="Product Category"
                    onChange={(e) => {
                      setCategory(e.target.value);
                    }}
                  >
                    {categories.map((cat) => (
                      <MenuItem key={cat} value={cat}>
                        {cat}
                      </MenuItem>
                    ))}
                  </Select>
                </FormControl>
              </Grid>
              <Grid size={12}>
                <Box display="flex" justifyContent="flex-end" sx={{ mt: 2 }}>
                  <Button 
                    variant="contained" 
                    size="large" 
                    endIcon={<ArrowForward />}
                    onClick={handleNext}
                    disabled={!category || !productName}
                  >
                    Next
                  </Button>
                </Box>
              </Grid>
            </Grid>
          </>
        )}

        {step === 2 && category === 'Aluminium' && (
          <>
            <Typography variant="h6" component="h3" gutterBottom sx={{ fontWeight: 600, mb: 2 }}>
              Šta uvoznik/importer prijavljuje? (koji CBAM proizvod)
            </Typography>
            <Grid container spacing={3}>
              <Grid size={12}>
                <FormControl component="fieldset" fullWidth>
                  <FormLabel component="legend" sx={{ mb: 2, fontWeight: 500 }}>
                    Odaberite jednu opciju:
                  </FormLabel>
                  <RadioGroup
                    value={aluminumProductType}
                    onChange={(e) => {
                      setAluminumProductType(e.target.value);
                    }}
                  >
                    <FormControlLabel
                      value="unwrought"
                      control={<Radio />}
                      label="Unwrought aluminium (CN 7601…) – ingoti, blokovi, gredice"
                      sx={{ mb: 2 }}
                    />
                    <FormControlLabel
                      value="products"
                      control={<Radio />}
                      label="Aluminium products (žica, limovi, folije, profili, cijevi itd.)"
                    />
                  </RadioGroup>
                </FormControl>
              </Grid>
              <Grid size={12}>
                <Box display="flex" justifyContent="space-between" sx={{ mt: 2 }}>
                  <Button 
                    variant="outlined" 
                    size="large" 
                    startIcon={<ArrowBack />}
                    onClick={handleBack}
                  >
                    Back
                  </Button>
                  <Button 
                    variant="contained" 
                    size="large" 
                    endIcon={<ArrowForward />}
                    onClick={handleNext}
                    disabled={!aluminumProductType}
                  >
                    Next
                  </Button>
                </Box>
              </Grid>
            </Grid>
          </>
        )}

        {step === 2 && category !== 'Aluminium' && (
          <>
            <Typography variant="h5" component="h2" gutterBottom sx={{ fontWeight: 600, mb: 3 }}>
              Product: {productName}
            </Typography>
            <Typography variant="body1" color="text.secondary" sx={{ mb: 3 }}>
              Category: {category}
            </Typography>
            <Grid container spacing={3}>
              <Grid size={12}>
                <Typography variant="body1" color="text.secondary">
                  Calculation form for {category} will be displayed here.
                </Typography>
              </Grid>
              <Grid size={12}>
                <Box display="flex" justifyContent="space-between" sx={{ mt: 2 }}>
                  <Button 
                    variant="outlined" 
                    size="large" 
                    startIcon={<ArrowBack />}
                    onClick={handleBack}
                  >
                    Back
                  </Button>
                  <Button 
                    variant="contained" 
                    size="large" 
                    endIcon={<ArrowForward />}
                    onClick={handleNext}
                  >
                    Next
                  </Button>
                </Box>
              </Grid>
            </Grid>
          </>
        )}

        {step === 3 && category === 'Aluminium' && aluminumProductType === 'unwrought' && (
          <>
            <Typography variant="h5" component="h2" gutterBottom sx={{ fontWeight: 600, mb: 3 }}>
              UNWROUGHT ALUMINIUM (jednostavan proizvod)
            </Typography>
            <Typography variant="h6" component="h3" gutterBottom sx={{ fontWeight: 600, mb: 2 }}>
              Kako je proizveden taj unwrought aluminij (većina emisija se tu dešava)?
            </Typography>
            <Grid container spacing={3}>
              <Grid size={12}>
                <FormControl component="fieldset" fullWidth>
                  <FormLabel component="legend" sx={{ mb: 2, fontWeight: 500 }}>
                    Odaberite jednu opciju:
                  </FormLabel>
                  <RadioGroup
                    value={productionProcess}
                    onChange={(e) => {
                      setProductionProcess(e.target.value);
                    }}
                  >
                    <FormControlLabel
                      value="primary"
                      control={<Radio />}
                      label="Primarni aluminij (elektroliza alumine)"
                      sx={{ mb: 2 }}
                    />
                    <FormControlLabel
                      value="secondary"
                      control={<Radio />}
                      label="Sekundarni aluminij (topenje/reciklaža otpada/scrap)"
                      sx={{ mb: 2 }}
                    />
                    <FormControlLabel
                      value="unknown"
                      control={<Radio />}
                      label="Ne znam / miješano"
                    />
                  </RadioGroup>
                </FormControl>
              </Grid>
              <Grid size={12}>
                <Box display="flex" justifyContent="space-between" sx={{ mt: 2 }}>
                  <Button 
                    variant="outlined" 
                    size="large" 
                    startIcon={<ArrowBack />}
                    onClick={handleBack}
                  >
                    Back
                  </Button>
                  <Button 
                    variant="contained" 
                    size="large" 
                    endIcon={<ArrowForward />}
                    onClick={handleNext}
                    disabled={!productionProcess}
                  >
                    Next
                  </Button>
                </Box>
              </Grid>
            </Grid>
          </>
        )}

        {step === 4 && category === 'Aluminium' && aluminumProductType === 'unwrought' && (
          <>
            <Typography variant="h6" component="h3" gutterBottom sx={{ fontWeight: 600, mb: 2 }}>
              Kakve podatke korisnik ima?
            </Typography>
            <Grid container spacing={3}>
              <Grid size={12}>
                <FormControl component="fieldset" fullWidth>
                  <FormLabel component="legend" sx={{ mb: 2, fontWeight: 500 }}>
                    Odaberite jednu opciju:
                  </FormLabel>
                  <RadioGroup
                    value={dataQualityLevel}
                    onChange={(e) => {
                      setDataQualityLevel(e.target.value);
                    }}
                  >
                    <FormControlLabel
                      value="real-data"
                      control={<Radio />}
                      label="Imam stvarne podatke o gorivima, anoda, električnoj energiji itd."
                      sx={{ mb: 2 }}
                    />
                    <FormControlLabel
                      value="calculated-emissions"
                      control={<Radio />}
                      label="Nemam detalje, ali imam već izračunate emisije (npr. iz lokalnog ETS-a ili interne MRV šeme)"
                      sx={{ mb: 2 }}
                    />
                    <FormControlLabel
                      value="default-values"
                      control={<Radio />}
                      label="Nemam ništa – trebam koristiti default vrijednosti"
                    />
                  </RadioGroup>
                </FormControl>
              </Grid>
              <Grid size={12}>
                <Box display="flex" justifyContent="space-between" sx={{ mt: 2 }}>
                  <Button 
                    variant="outlined" 
                    size="large" 
                    startIcon={<ArrowBack />}
                    onClick={handleBack}
                  >
                    Back
                  </Button>
                  <Button 
                    variant="contained" 
                    size="large" 
                    endIcon={<ArrowForward />}
                    onClick={handleNext}
                    disabled={!dataQualityLevel}
                  >
                    Next
                  </Button>
                </Box>
              </Grid>
            </Grid>
          </>
        )}

        {step === 3 && !(category === 'Aluminium' && aluminumProductType === 'unwrought') && (
          <>
            <Typography variant="h5" component="h2" gutterBottom sx={{ fontWeight: 600, mb: 3 }}>
              Product: {productName}
            </Typography>
            <Typography variant="body1" color="text.secondary" sx={{ mb: 3 }}>
              Category: {category}
              {category === 'Aluminium' && aluminumProductType && (
                <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                  Product Type: {aluminumProductType === 'unwrought' ? 'Unwrought aluminium (Blok A)' : 'Aluminium products (Blok B)'}
                </Typography>
              )}
            </Typography>
            <Grid container spacing={3}>
              <Grid size={12}>
                <Typography variant="body1" color="text.secondary">
                  Calculation form for {category} will be displayed here.
                </Typography>
              </Grid>
              <Grid size={12}>
                <Box display="flex" justifyContent="space-between" sx={{ mt: 2 }}>
                  <Button 
                    variant="outlined" 
                    size="large" 
                    startIcon={<ArrowBack />}
                    onClick={handleBack}
                  >
                    Back
                  </Button>
                  <Button 
                    variant="contained" 
                    size="large" 
                    endIcon={<ArrowForward />}
                    onClick={handleNext}
                  >
                    Next
                  </Button>
                </Box>
              </Grid>
            </Grid>
          </>
        )}

        {step === 5 && (
          <>
            <Typography variant="h5" component="h2" gutterBottom sx={{ fontWeight: 600, mb: 3 }}>
              Product: {productName}
            </Typography>
            <Typography variant="body1" color="text.secondary" sx={{ mb: 3 }}>
              Category: {category}
              {category === 'Aluminium' && aluminumProductType && (
                <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                  Product Type: {aluminumProductType === 'unwrought' ? 'Unwrought aluminium (Blok A)' : 'Aluminium products (Blok B)'}
                  {aluminumProductType === 'unwrought' && productionProcess && (
                    <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                      Production Process: {(() => {
                        if (productionProcess === 'primary') return 'Primarni aluminij';
                        if (productionProcess === 'secondary') return 'Sekundarni aluminij';
                        return 'Primarni aluminij (Ne znam / miješano)';
                      })()}
                    </Typography>
                  )}
                  {aluminumProductType === 'unwrought' && dataQualityLevel && (
                    <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                      Data Quality: {(() => {
                        if (dataQualityLevel === 'real-data') return 'A3 - Detaljni unos aktivnosti';
                        if (dataQualityLevel === 'calculated-emissions') return 'A4 - Unos već izračunatih emisija';
                        if (dataQualityLevel === 'default-values') return 'A5 - Default vrijednosti';
                        return '';
                      })()}
                    </Typography>
                  )}
                </Typography>
              )}
            </Typography>
            <Grid container spacing={3}>
              <Grid size={12}>
                <Typography variant="body1" color="text.secondary">
                  Calculation form for {category} will be displayed here.
                </Typography>
              </Grid>
              <Grid size={12}>
                <Box display="flex" justifyContent="space-between" sx={{ mt: 2 }}>
                  <Button 
                    variant="outlined" 
                    size="large" 
                    startIcon={<ArrowBack />}
                    onClick={handleBack}
                  >
                    Back
                  </Button>
                  <Button 
                    variant="contained" 
                    size="large" 
                    endIcon={<ArrowForward />}
                    onClick={handleNext}
                  >
                    Next
                  </Button>
                </Box>
              </Grid>
            </Grid>
          </>
        )}
      </Paper>
    </Container>
  );
};

export default NewCalculation;

