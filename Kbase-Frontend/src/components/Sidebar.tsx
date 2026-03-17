import React, { useState, useEffect } from 'react';
import {
  Box,
  Paper,
  Typography,
  Chip,
  Divider,
  Card,
  CardContent,
  Avatar,
  CircularProgress,
} from '@mui/material';
import FolderIcon from '@mui/icons-material/Folder';
import DescriptionIcon from '@mui/icons-material/Description';
import PersonIcon from '@mui/icons-material/Person';
import { authService } from '../services/authService';
import { projectService } from '../services/projectService';
import { UserProfile, ProjectsResponse } from '../types';

interface DashboardStats {
  totalProjects: number;
  activeProjects: number;
  totalDocuments: number;
  recentProjects: any[];
}

const Sidebar: React.FC = () => {
  const [userProfile, setUserProfile] = useState<UserProfile | null>(null);
  const [stats, setStats] = useState<DashboardStats>({
    totalProjects: 0,
    activeProjects: 0,
    totalDocuments: 0,
    recentProjects: [],
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchSidebarData();
  }, []);

  const fetchSidebarData = async () => {
    try {
      const [profile, projectsResponse] = await Promise.all([
        authService.getUserProfile(),
        projectService.getProjects(0, 5), // Get first 5 projects for recent list
      ]);

      setUserProfile(profile);
      
      // Calculate stats
      const totalDocuments = projectsResponse.content.reduce(
        (sum, project) => sum + project.documentCount,
        0
      );
      const activeProjects = projectsResponse.content.filter(
        (project) => project.isActive
      ).length;

      setStats({
        totalProjects: projectsResponse.totalElements,
        activeProjects,
        totalDocuments,
        recentProjects: projectsResponse.content.slice(0, 3),
      });
    } catch (error) {
      console.error('Failed to fetch sidebar data:', error);
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
    });
  };

  if (loading) {
    return (
      <Box sx={{ p: 2, display: 'flex', justifyContent: 'center' }}>
        <CircularProgress size={24} />
      </Box>
    );
  }

  return (
    <Box sx={{ width: 220, pr: 2 }}>
      {/* User Profile */}
      {userProfile && (
        <Card sx={{ mb: 2 }}>
          <CardContent sx={{ p: 2, '&:last-child': { pb: 2 } }}>
            <Box sx={{ display: 'flex', alignItems: 'center', mb: 1 }}>
              <Avatar sx={{ bgcolor: 'primary.main', mr: 1.5, width: 32, height: 32 }}>
                <PersonIcon fontSize="small" />
              </Avatar>
              <Box sx={{ minWidth: 0 }}>
                <Typography variant="subtitle2" noWrap>
                  {userProfile.fullName}
                </Typography>
                <Typography variant="caption" color="text.secondary" noWrap>
                  {userProfile.email}
                </Typography>
              </Box>
            </Box>
            <Chip
              label={userProfile.role}
              size="small"
              color={userProfile.owner ? 'error' : userProfile.admin ? 'warning' : 'info'}
              sx={{ fontSize: '0.7rem' }}
            />
          </CardContent>
        </Card>
      )}

      {/* Quick Stats */}
      <Paper sx={{ p: 2, mb: 2 }}>
        <Typography variant="subtitle1" gutterBottom sx={{ fontSize: '0.9rem', fontWeight: 600 }}>
          Overview
        </Typography>
        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1 }}>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <Box sx={{ display: 'flex', alignItems: 'center' }}>
              <FolderIcon sx={{ fontSize: 16, mr: 1, color: 'primary.main' }} />
              <Typography variant="body2">Projects</Typography>
            </Box>
            <Typography variant="body2" sx={{ fontWeight: 600 }}>
              {stats.totalProjects} ({stats.activeProjects} active)
            </Typography>
          </Box>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <Box sx={{ display: 'flex', alignItems: 'center' }}>
              <DescriptionIcon sx={{ fontSize: 16, mr: 1, color: 'secondary.main' }} />
              <Typography variant="body2">Documents</Typography>
            </Box>
            <Typography variant="body2" sx={{ fontWeight: 600 }}>
              {stats.totalDocuments}
            </Typography>
          </Box>
        </Box>
      </Paper>

      {/* Recent Projects */}
      {stats.recentProjects.length > 0 && (
        <Paper sx={{ p: 2 }}>
          <Typography variant="subtitle1" gutterBottom sx={{ fontSize: '0.9rem', fontWeight: 600 }}>
            Recent Activity
          </Typography>
          {stats.recentProjects.slice(0, 3).map((project, index) => (
            <Box key={project.id} sx={{ mb: index < 2 ? 1.5 : 0 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 0.5 }}>
                <FolderIcon 
                  sx={{ 
                    fontSize: 16, 
                    mr: 1, 
                    color: project.isActive ? 'primary.main' : 'text.disabled' 
                  }} 
                />
                <Typography variant="body2" noWrap sx={{ fontWeight: 500 }}>
                  {project.projectName}
                </Typography>
              </Box>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', ml: 3 }}>
                <Typography variant="caption" color="text.secondary">
                  {project.documentCount} docs
                </Typography>
                <Typography variant="caption" color="text.secondary">
                  {formatDate(project.updatedAt)}
                </Typography>
              </Box>
              {index < 2 && <Divider sx={{ mt: 1.5 }} />}
            </Box>
          ))}
        </Paper>
      )}
    </Box>
  );
};

export default Sidebar;