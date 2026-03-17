import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authService } from '../services/authService';
import { UserProfile } from '../types';
import { toast } from 'react-toastify';
import {
  Box,
  Container,
  Paper,
  Typography,
  CircularProgress,
  Alert,
  Chip,
  Divider,
  Grid,
} from '@mui/material';
import PersonIcon from '@mui/icons-material/Person';
import EmailIcon from '@mui/icons-material/Email';
import AdminPanelSettingsIcon from '@mui/icons-material/AdminPanelSettings';
import CalendarTodayIcon from '@mui/icons-material/CalendarToday';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import CancelIcon from '@mui/icons-material/Cancel';

const ProfilePage: React.FC = () => {
  const navigate = useNavigate();
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchProfile();
  }, []);

  const fetchProfile = async () => {
    try {
      setLoading(true);
      const data = await authService.getUserProfile();
      setProfile(data);
    } catch (err: any) {
      const errorMessage = err.response?.data?.message || 'Failed to load profile';
      setError(errorMessage);
      toast.error(errorMessage);
      
      if (err.response?.status === 401) {
        navigate('/login');
      }
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };
  //
  const getRoleColor = (role: string) => {
    switch (role) {
      case 'OWNER':
        return 'error';
      case 'ADMIN':
        return 'warning';
      default:
        return 'primary';
    }
  };

  if (loading) {
    return (
      <Container maxWidth="md" sx={{ mt: 4, display: 'flex', justifyContent: 'center' }}>
        <CircularProgress />
      </Container>
    );
  }
//calykn 
//hcgngc
  if (error || !profile) {
    return (
      <Container maxWidth="md" sx={{ mt: 4 }}>
        <Alert severity="error">{error || 'Failed to load profile'}</Alert>
      </Container>
    );
  }

  return (
    <Container maxWidth="md" sx={{ mt: 4, mb: 4 }}>
      <Paper elevation={3} sx={{ p: 4 }}>
        {/* Header */}
        <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
          <Box
            sx={{
              bgcolor: 'primary.main',
              color: 'white',
              borderRadius: '50%',
              p: 2,
              mr: 2,
            }}
          >
            <PersonIcon sx={{ fontSize: 40 }} />
          </Box>
          <Box>
            <Typography variant="h4" gutterBottom>
              {profile.fullName}
            </Typography>
            <Chip
              label={profile.role}
              color={getRoleColor(profile.role)}
              size="small"
              icon={<AdminPanelSettingsIcon />}
            />
          </Box>
        </Box>

        <Divider sx={{ my: 3 }} />

        {/* Profile Details */}
        {/* <Grid container spacing={2}> */}
          {/* Email */}
          <Grid item xs={12}>
            <Box sx={{ display: 'flex', alignItems: 'center' }}>
              <EmailIcon sx={{ mr: 2, color: 'text.secondary' }} />
              <Box>
                <Typography variant="caption" color="text.secondary">
                  Email
                </Typography>
                <Typography variant="body1">{profile.email}</Typography>
              </Box>
            </Box>
          </Grid>

          {/* User ID
          <Grid item xs={12} sm={6}>
            <Box>
              <Typography variant="caption" color="text.secondary">
                User ID
              </Typography>
              <Typography variant="body1">{profile.id}</Typography>
            </Box>
          </Grid> */}

          {/* Status */}
          <Grid item xs={12} sm={6}>
            <Box>
              <Typography variant="caption" color="text.secondary">
                Account Status
              </Typography>
              <Box sx={{ display: 'flex', alignItems: 'center', mt: 0.5 }}>
                {profile.active ? (
                  <>
                    <CheckCircleIcon sx={{ color: 'success.main', mr: 1, fontSize: 20 }} />
                    <Typography variant="body1" color="success.main">
                      Active
                    </Typography>
                  </>
                ) : (
                  <>
                    <CancelIcon sx={{ color: 'error.main', mr: 1, fontSize: 20 }} />
                    <Typography variant="body1" color="error.main">
                      Inactive
                    </Typography>
                  </>
                )}
              </Box>
            </Box>
          </Grid>

          {/* Created At */}
          <Grid item xs={12} sm={6}>
            <Box sx={{ display: 'flex', alignItems: 'flex-start' }}>
              <CalendarTodayIcon sx={{ mr: 2, color: 'text.secondary', mt: 0.5 }} />
              <Box>
                <Typography variant="caption" color="text.secondary">
                  Member Since
                </Typography>
                <Typography variant="body2">{formatDate(profile.createdAt)}</Typography>
              </Box>
            </Box>
          </Grid>

          {/* Updated At */}
          {/* <Grid item xs={12} sm={6}>
            <Box sx={{ display: 'flex', alignItems: 'flex-start' }}>
              <CalendarTodayIcon sx={{ mr: 2, color: 'text.secondary', mt: 0.5 }} />
              <Box>
                <Typography variant="caption" color="text.secondary">
                  Last Updated
                </Typography>
                <Typography variant="body2">{formatDate(profile.updatedAt)}</Typography>
              </Box>
            </Box>
          </Grid>
        </Grid> */}

        <Divider sx={{ my: 3 }} />

        {/* Permissions */}
        <Box>
          <Typography variant="h6" gutterBottom>
            Permissions
          </Typography>
          <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap', mt: 2 }}>
            {profile.owner && (
              <Chip label="Owner" color="error" size="small" variant="outlined" />
            )}
            {profile.admin && (
              <Chip label="Admin" color="warning" size="small" variant="outlined" />
            )}
            {profile.user && (
              <Chip label="User" color="primary" size="small" variant="outlined" />
            )}
          </Box>
        </Box>
      </Paper>
    </Container>
  );
};

export default ProfilePage;
