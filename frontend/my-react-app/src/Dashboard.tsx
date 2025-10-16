import { useState } from 'react';
import {
  AppBar,
  Toolbar,
  Typography,
  Button,
  Container,
  Box,
  Grid,
  Card,
  CardContent,
  Paper,
  Chip,
  Avatar,
  IconButton,
  Menu,
  MenuItem,
  ListItemIcon,
  ListItemText,
  Divider,
  Stack,
} from '@mui/material';
import {
  TrendingDown,
  Menu as MenuIcon,
  AccountCircle,
  Logout,
  Settings,
  Dashboard as DashboardIcon,
  Calculate,
  Description,
  Send,
  BarChart,
  Notifications,
  Help,
} from '@mui/icons-material';

interface DashboardProps {
  onLogout: () => void;
}

const Dashboard: React.FC<DashboardProps> = ({ onLogout }) => {
  const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null);
  const [userName] = useState('John Doe'); // In real app, this would come from authentication

  const handleMenuClick = (event: React.MouseEvent<HTMLElement>) => {
    setAnchorEl(event.currentTarget);
  };

  const handleMenuClose = () => {
    setAnchorEl(null);
  };

  const handleLogout = () => {
    setAnchorEl(null);
    onLogout();
  };

  const dashboardCards = [
    {
      title: 'CBAM Calculations',
      description: 'Calculate emissions for your products',
      icon: <Calculate />,
      color: '#059669',
      count: '12',
      label: 'Active Projects'
    },
    {
      title: 'Reports Generated',
      description: 'View and manage your reports',
      icon: <Description />,
      color: '#2563eb',
      count: '8',
      label: 'This Month'
    },
    {
      title: 'Client Sharing',
      description: 'Share data with EU clients',
      icon: <Send />,
      color: '#7c3aed',
      count: '24',
      label: 'Shared Reports'
    },
    {
      title: 'Analytics',
      description: 'View performance metrics',
      icon: <BarChart />,
      color: '#f59e0b',
      count: '99.8%',
      label: 'Accuracy Rate'
    }
  ];

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: 'background.default' }}>
      {/* Navigation */}
      <AppBar position="fixed" sx={{ bgcolor: 'white', color: 'text.primary', boxShadow: 1 }}>
        <Toolbar>
          <Box display="flex" alignItems="center" gap={1} sx={{ flexGrow: 1 }}>
            <TrendingDown color="primary" />
            <Typography variant="h6" component="div" sx={{ fontWeight: 700 }}>
              EPE Consulting
            </Typography>
            <Chip label="Dashboard" color="primary" size="small" sx={{ ml: 2 }} />
          </Box>
          
          <IconButton color="inherit" sx={{ mr: 1 }}>
            <Notifications />
          </IconButton>
          
          <IconButton color="inherit" sx={{ mr: 1 }}>
            <Help />
          </IconButton>

          <Button
            onClick={handleMenuClick}
            startIcon={<AccountCircle />}
            endIcon={<MenuIcon />}
            sx={{ color: 'text.primary' }}
          >
            {userName}
          </Button>
          
          <Menu
            anchorEl={anchorEl}
            open={Boolean(anchorEl)}
            onClose={handleMenuClose}
          >
            <MenuItem onClick={handleMenuClose}>
              <ListItemIcon>
                <Settings />
              </ListItemIcon>
              <ListItemText>Settings</ListItemText>
            </MenuItem>
            <Divider />
            <MenuItem onClick={handleLogout}>
              <ListItemIcon>
                <Logout />
              </ListItemIcon>
              <ListItemText>Logout</ListItemText>
            </MenuItem>
          </Menu>
        </Toolbar>
      </AppBar>

      {/* Main Content */}
      <Box sx={{ pt: 10, pb: 4 }}>
        <Container maxWidth="lg">
          {/* Welcome Section */}
          <Box mb={4}>
            <Typography variant="h4" component="h1" gutterBottom sx={{ fontWeight: 700 }}>
              Welcome back, {userName}!
            </Typography>
            <Typography variant="h6" color="text.secondary">
              Manage your CBAM compliance and emissions reporting
            </Typography>
          </Box>

          {/* Dashboard Cards */}
          <Grid container spacing={3} sx={{ mb: 4 }}>
            {dashboardCards.map((card, index) => (
              <Grid size={{ xs: 12, sm: 6, md: 3 }} key={index}>
                <Card 
                  sx={{ 
                    height: '100%',
                    background: `linear-gradient(135deg, ${card.color}15, white)`,
                    border: `1px solid ${card.color}30`,
                    '&:hover': {
                      boxShadow: 3,
                      transform: 'translateY(-2px)',
                    },
                    transition: 'all 0.3s ease',
                  }}
                >
                  <CardContent sx={{ p: 3 }}>
                    <Box display="flex" alignItems="center" justifyContent="space-between" mb={2}>
                      <Avatar sx={{ bgcolor: card.color, width: 48, height: 48 }}>
                        {card.icon}
                      </Avatar>
                      <Typography variant="h4" component="div" sx={{ fontWeight: 700, color: card.color }}>
                        {card.count}
                      </Typography>
                    </Box>
                    <Typography variant="h6" component="h3" gutterBottom sx={{ fontWeight: 600 }}>
                      {card.title}
                    </Typography>
                    <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
                      {card.description}
                    </Typography>
                    <Typography variant="caption" color="text.secondary">
                      {card.label}
                    </Typography>
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>

          {/* Quick Actions */}
          <Paper elevation={2} sx={{ p: 4, borderRadius: 2 }}>
            <Typography variant="h5" component="h2" gutterBottom sx={{ fontWeight: 600, mb: 3 }}>
              Quick Actions
            </Typography>
            <Grid container spacing={2}>
              <Grid size={{ xs: 12, sm: 6, md: 3 }}>
                <Button
                  variant="contained"
                  startIcon={<Calculate />}
                  fullWidth
                  sx={{ py: 1.5 }}
                >
                  New Calculation
                </Button>
              </Grid>
              <Grid size={{ xs: 12, sm: 6, md: 3 }}>
                <Button
                  variant="outlined"
                  startIcon={<Description />}
                  fullWidth
                  sx={{ py: 1.5 }}
                >
                  Generate Report
                </Button>
              </Grid>
              <Grid size={{ xs: 12, sm: 6, md: 3 }}>
                <Button
                  variant="outlined"
                  startIcon={<Send />}
                  fullWidth
                  sx={{ py: 1.5 }}
                >
                  Share with Client
                </Button>
              </Grid>
              <Grid size={{ xs: 12, sm: 6, md: 3 }}>
                <Button
                  variant="outlined"
                  startIcon={<BarChart />}
                  fullWidth
                  sx={{ py: 1.5 }}
                >
                  View Analytics
                </Button>
              </Grid>
            </Grid>
          </Paper>

          {/* Recent Activity */}
          <Paper elevation={2} sx={{ p: 4, borderRadius: 2, mt: 3 }}>
            <Typography variant="h5" component="h2" gutterBottom sx={{ fontWeight: 600, mb: 3 }}>
              Recent Activity
            </Typography>
            <Stack spacing={2}>
              <Box display="flex" alignItems="center" gap={2}>
                <Avatar sx={{ bgcolor: 'success.main', width: 32, height: 32 }}>
                  <Calculate />
                </Avatar>
                <Box>
                  <Typography variant="body1" sx={{ fontWeight: 500 }}>
                    Completed calculation for Steel Products
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    2 hours ago
                  </Typography>
                </Box>
              </Box>
              <Box display="flex" alignItems="center" gap={2}>
                <Avatar sx={{ bgcolor: 'primary.main', width: 32, height: 32 }}>
                  <Send />
                </Avatar>
                <Box>
                  <Typography variant="body1" sx={{ fontWeight: 500 }}>
                    Shared report with EU Client GmbH
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    5 hours ago
                  </Typography>
                </Box>
              </Box>
              <Box display="flex" alignItems="center" gap={2}>
                <Avatar sx={{ bgcolor: 'info.main', width: 32, height: 32 }}>
                  <Description />
                </Avatar>
                <Box>
                  <Typography variant="body1" sx={{ fontWeight: 500 }}>
                    Generated monthly compliance report
                  </Typography>
                  <Typography variant="caption" color="text.secondary">
                    1 day ago
                  </Typography>
                </Box>
              </Box>
            </Stack>
          </Paper>
        </Container>
      </Box>
    </Box>
  );
};

export default Dashboard;
