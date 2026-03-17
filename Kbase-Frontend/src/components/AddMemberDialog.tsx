import React, { useState } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  Box,
  List,
  ListItem,
  ListItemText,
  ListItemSecondaryAction,
  IconButton,
  Typography,
  Alert,
  CircularProgress,
  Chip,
} from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import PersonAddIcon from '@mui/icons-material/PersonAdd';
import { projectService } from '../services/projectService';
import { SearchUser } from '../types';
import { showToast } from '../utils/toast';

interface AddMemberDialogProps {
  open: boolean;
  onClose: () => void;
  onMemberAdded: () => void;
  projectId: number;
  existingMemberEmails: string[];
}

const AddMemberDialog: React.FC<AddMemberDialogProps> = ({
  open,
  onClose,
  onMemberAdded,
  projectId,
  existingMemberEmails,
}) => {
  const [searchEmail, setSearchEmail] = useState('');
  const [searchResults, setSearchResults] = useState<SearchUser[]>([]);
  const [searching, setSearching] = useState(false);
  const [addingMember, setAddingMember] = useState(false);
  const [searchError, setSearchError] = useState<string | null>(null);

  const handleSearch = async () => {
    if (!searchEmail.trim()) {
      setSearchError('Please enter an email to search');
      return;
    }

    setSearching(true);
    setSearchError(null);
    try {
      const results = await projectService.searchUsers(searchEmail.trim());
      setSearchResults(results);
      if (results.length === 0) {
        setSearchError('No users found with this email');
      }
    } catch (err: any) {
      setSearchError(err.response?.data?.message || 'Failed to search users');
    } finally {
      setSearching(false);
    }
  };

  const handleAddMember = async (user: SearchUser) => {
    // Check if user is already a member
    if (existingMemberEmails.includes(user.email)) {
      showToast.warning('User is already a member of this project');
      return;
    }

    setAddingMember(true);
    try {
      await projectService.addMemberToProject(projectId, user.id);
      showToast.success(`${user.fullName} has been added to the project`);
      onMemberAdded();
      handleClose();
    } catch (err: any) {
      if (err.response?.status === 401) {
        return; // Let API interceptor handle redirect
      }
      showToast.error(err.response?.data?.message || 'Failed to add member');
    } finally {
      setAddingMember(false);
    }
  };

  const handleClose = () => {
    setSearchEmail('');
    setSearchResults([]);
    setSearchError(null);
    onClose();
  };

  const handleKeyPress = (event: React.KeyboardEvent) => {
    if (event.key === 'Enter') {
      handleSearch();
    }
  };

  const getRoleColor = (role: string) => {
    switch (role.toUpperCase()) {
      case 'OWNER':
        return 'error';
      case 'ADMIN':
        return 'warning';
      case 'USER':
        return 'info';
      default:
        return 'default';
    }
  };

  return (
    <Dialog open={open} onClose={handleClose} maxWidth="sm" fullWidth>
      <DialogTitle>Add Member to Project</DialogTitle>
      <DialogContent>
        <Box sx={{ mb: 3 }}>
          <Typography variant="body2" color="text.secondary" gutterBottom>
            Search for users by email address to add them to the project
          </Typography>
          <Box sx={{ display: 'flex', gap: 1, mt: 2 }}>
            <TextField
              fullWidth
              label="Email address"
              value={searchEmail}
              onChange={(e) => setSearchEmail(e.target.value)}
              onKeyPress={handleKeyPress}
              disabled={searching}
              error={!!searchError}
              helperText={searchError}
            />
            <Button
              variant="contained"
              onClick={handleSearch}
              disabled={searching || !searchEmail.trim()}
              startIcon={searching ? <CircularProgress size={16} /> : <SearchIcon />}
              sx={{ minWidth: 100 }}
            >
              {searching ? 'Searching...' : 'Search'}
            </Button>
          </Box>
        </Box>

        {searchResults.length > 0 && (
          <Box>
            <Typography variant="h6" gutterBottom>
              Search Results ({searchResults.length})
            </Typography>
            <List>
              {searchResults.map((user) => (
                <ListItem key={user.id} divider>
                  <ListItemText
                    primary={user.fullName}
                    secondary={
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mt: 0.5 }}>
                        <Typography variant="body2" color="text.secondary">
                          {user.email}
                        </Typography>
                        <Chip
                          label={user.role}
                          size="small"
                          color={getRoleColor(user.role)}
                        />
                        {user.active && (
                          <Chip label="Active" size="small" color="success" variant="outlined" />
                        )}
                      </Box>
                    }
                  />
                  <ListItemSecondaryAction>
                    {existingMemberEmails.includes(user.email) ? (
                      <Chip label="Already Member" size="small" />
                    ) : (
                      <IconButton
                        color="primary"
                        onClick={() => handleAddMember(user)}
                        disabled={addingMember}
                        title={`Add ${user.fullName} to project`}
                      >
                        {addingMember ? (
                          <CircularProgress size={20} />
                        ) : (
                          <PersonAddIcon />
                        )}
                      </IconButton>
                    )}
                  </ListItemSecondaryAction>
                </ListItem>
              ))}
            </List>
          </Box>
        )}

        {searchEmail && searchResults.length === 0 && !searching && !searchError && (
          <Alert severity="info" sx={{ mt: 2 }}>
            No users found. Please try a different email address.
          </Alert>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={handleClose}>Close</Button>
      </DialogActions>
    </Dialog>
  );
};

export default AddMemberDialog;