import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Typography,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  CircularProgress,
  Alert,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Divider,
  Grid,
  Tabs,
  Tab,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import FolderIcon from '@mui/icons-material/Folder';
import PersonIcon from '@mui/icons-material/Person';
import PersonAddIcon from '@mui/icons-material/PersonAdd';
import CloudUploadIcon from '@mui/icons-material/CloudUpload';
import DescriptionIcon from '@mui/icons-material/Description';
import CalendarTodayIcon from '@mui/icons-material/CalendarToday';
import { projectService } from '../services/projectService';
import { authService } from '../services/authService';
import { Project, UserProfile } from '../types';
import { showToast } from '../utils/toast';
import AddMemberDialog from '../components/AddMemberDialog';
import DocumentsSection from '../components/DocumentsSection';

const ProjectDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [project, setProject] = useState<Project | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [userProfile, setUserProfile] = useState<UserProfile | null>(null);
  const [addMemberDialogOpen, setAddMemberDialogOpen] = useState(false);
  const [selectedTab, setSelectedTab] = useState(0);

  useEffect(() => {
    if (id) {
      fetchProjectDetail(parseInt(id));
      fetchUserProfile();
    }
  }, [id]);

  const fetchUserProfile = async () => {
    try {
      const profile = await authService.getUserProfile();
      setUserProfile(profile);
    } catch (err: any) {
      if (err?.response?.status !== 401) {
        console.error('Failed to fetch user profile:', err);
      }
    }
  };

  const fetchProjectDetail = async (projectId: number) => {
    setLoading(true);
    setError(null);
    try {
      const data = await projectService.getProjectById(projectId);
      setProject(data);
    } catch (err: any) {
      if (err.response?.status === 401) {
        return;
      }
      setError(err.response?.data?.message || 'Failed to load project details');
      showToast.error('Failed to load project details');
    } finally {
      setLoading(false);
    }
  };

  const handleMemberAdded = () => {
    if (id) {
      fetchProjectDetail(parseInt(id));
    }
  };

  const canAddMembers = () => {
    if (!userProfile || !project) return false;
    return (
      userProfile.owner ||
      userProfile.admin ||
      project.owner.id === userProfile.id
    );
  };

  const canManageProject = () => {
    if (!userProfile || !project) return false;
    return (
      userProfile.owner ||
      userProfile.admin ||
      project.owner.id === userProfile.id
    );
  };

  const handleTabChange = (event: React.SyntheticEvent, newValue: number) => {
    setSelectedTab(newValue);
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

  const getRoleColor = (role: string) => {
    switch (role.toUpperCase()) {
      case 'OWNER':
        return 'error';
      case 'ADMIN':
        return 'warning';
      case 'MEMBER':
        return 'info';
      default:
        return 'default';
    }
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
        <CircularProgress />
      </Box>
    );
  }

  if (error || !project) {
    return (
      <Box>
        <Button
          startIcon={<ArrowBackIcon />}
          onClick={() => navigate('/')}
          sx={{ mb: 3 }}
        >
          Back to Projects
        </Button>
        <Alert severity="error">{error || 'Project not found'}</Alert>
      </Box>
    );
  }

  return (
    <Box sx={{ maxWidth: '1400px', mx: 'auto' }}>
      <Button
        startIcon={<ArrowBackIcon />}
        onClick={() => navigate('/')}
        sx={{ mb: 3 }}
      >
        Back to Projects
      </Button>

      <Grid container spacing={3}>
        {/* Main Content */}
        <Grid item xs={12} md={8}>
          {/* Project Header */}
          <Card sx={{ mb: 3 }}>
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <FolderIcon sx={{ fontSize: 40, mr: 2, color: 'primary.main' }} />
                <Box sx={{ flexGrow: 1 }}>
                  <Typography variant="h4" component="h1" gutterBottom>
                    {project.projectName}
                  </Typography>
                  <Box sx={{ display: 'flex', gap: 1, mt: 1 }}>
                    <Chip
                      label={project.isActive ? 'Active' : 'Inactive'}
                      color={project.isActive ? 'success' : 'default'}
                      size="small"
                    />
                  </Box>
                </Box>
              </Box>

              <Typography variant="body1" sx={{ mb: 3, color: 'text.secondary' }}>
                {project.description}
              </Typography>

              <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, flexWrap: 'wrap' }}>
                <Box sx={{ display: 'flex', alignItems: 'center' }}>
                  <PersonIcon sx={{ mr: 1, color: 'text.secondary', fontSize: 18 }} />
                  <Typography variant="body2" color="text.secondary">
                    Owner: {project.owner.fullName}
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', alignItems: 'center' }}>
                  <DescriptionIcon sx={{ mr: 1, color: 'text.secondary', fontSize: 18 }} />
                  <Typography variant="body2" color="text.secondary">
                    {project.documentCount} documents
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', alignItems: 'center' }}>
                  <CalendarTodayIcon sx={{ mr: 1, color: 'text.secondary', fontSize: 18 }} />
                  <Typography variant="body2" color="text.secondary">
                    Created {formatDate(project.createdAt)}
                  </Typography>
                </Box>
              </Box>
            </CardContent>
          </Card>

          {/* Tabs for Content Sections */}
          <Paper sx={{ mb: 3 }}>
            <Tabs value={selectedTab} onChange={handleTabChange} indicatorColor="primary">
              <Tab label={`Team Members (${project.members.length})`} />
              <Tab label={`Documents (${project.documentCount})`} />
            </Tabs>

            {/* Team Members Tab */}
            {selectedTab === 0 && (
              <Box sx={{ p: 3 }}>
                {canAddMembers() && (
                  <Box sx={{ display: 'flex', justifyContent: 'flex-end', mb: 2 }}>
                    <Button
                      variant="outlined"
                      startIcon={<PersonAddIcon />}
                      onClick={() => setAddMemberDialogOpen(true)}
                      size="small"
                    >
                      Add Member
                    </Button>
                  </Box>
                )}
                <TableContainer>
                  <Table>
                    <TableHead>
                      <TableRow>
                        <TableCell>Name</TableCell>
                        <TableCell>Email</TableCell>
                        <TableCell>Role</TableCell>
                        <TableCell>Joined</TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {project.members.map((member) => (
                        <TableRow key={member.id} hover>
                          <TableCell>{member.user.fullName}</TableCell>
                          <TableCell>{member.user.email}</TableCell>
                          <TableCell>
                            <Chip
                              label={member.role}
                              color={getRoleColor(member.role)}
                              size="small"
                            />
                          </TableCell>
                          <TableCell>{formatDate(member.joinedAt)}</TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </TableContainer>
              </Box>
            )}

            {/* Documents Tab */}
            {selectedTab === 1 && (
              <DocumentsSection
                projectId={project.id}
                userProfile={userProfile}
                canManageProject={canManageProject()}
              />
            )}
          </Paper>
        </Grid>

        {/* Sidebar */}
        <Grid item xs={12} md={4}>
          {/* Project Stats */}
          <Paper sx={{ p: 3, mb: 3 }}>
            <Typography variant="h6" gutterBottom>
              Project Overview
            </Typography>
            <Box sx={{ space: 2 }}>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2 }}>
                <Typography variant="body2" color="text.secondary">Status</Typography>
                <Chip
                  label={project.isActive ? 'Active' : 'Inactive'}
                  color={project.isActive ? 'success' : 'default'}
                  size="small"
                />
              </Box>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2 }}>
                <Typography variant="body2" color="text.secondary">Members</Typography>
                <Typography variant="body2">{project.members.length}</Typography>
              </Box>
              <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 2 }}>
                <Typography variant="body2" color="text.secondary">Documents</Typography>
                <Typography variant="body2">{project.documentCount}</Typography>
              </Box>
              <Divider sx={{ my: 2 }} />
              <Box sx={{ mb: 1 }}>
                <Typography variant="body2" color="text.secondary">Owner</Typography>
                <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                  {project.owner.fullName}
                </Typography>
                <Typography variant="caption" color="text.secondary">
                  {project.owner.email}
                </Typography>
              </Box>
            </Box>
          </Paper>

          {/* Quick Actions */}
          {canManageProject() && (
            <Paper sx={{ p: 3, mb: 3 }}>
              <Typography variant="h6" gutterBottom>
                Quick Actions
              </Typography>
              <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
                <Button
                  variant="outlined"
                  startIcon={<PersonAddIcon />}
                  onClick={() => setAddMemberDialogOpen(true)}
                  fullWidth
                >
                  Add Member
                </Button>
                <Button
                  variant="outlined"
                  startIcon={<CloudUploadIcon />}
                  onClick={() => {
                    setSelectedTab(1); // Switch to documents tab
                    // Note: Upload button will be available in the documents section
                  }}
                  fullWidth
                >
                  View Documents
                </Button>
              </Box>
            </Paper>
          )}

          {/* Project Details */}
          <Paper sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom>
              Project Details
            </Typography>
            <Box sx={{ space: 2 }}>
              <Box sx={{ mb: 2 }}>
                <Typography variant="body2" color="text.secondary">Created</Typography>
                <Typography variant="body2">{formatDate(project.createdAt)}</Typography>
              </Box>
              <Box sx={{ mb: 2 }}>
                <Typography variant="body2" color="text.secondary">Last Updated</Typography>
                <Typography variant="body2">{formatDate(project.updatedAt)}</Typography>
              </Box>
            </Box>
          </Paper>
        </Grid>
      </Grid>

      {/* Add Member Dialog */}
      <AddMemberDialog
        open={addMemberDialogOpen}
        onClose={() => setAddMemberDialogOpen(false)}
        onMemberAdded={handleMemberAdded}
        projectId={project.id}
        existingMemberEmails={[project.owner.email, ...project.members.map(m => m.user.email)]}
      />
    </Box>
  );
};

export default ProjectDetailPage;
