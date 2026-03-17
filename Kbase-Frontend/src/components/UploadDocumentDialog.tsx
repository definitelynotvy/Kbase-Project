import React, { useState } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  Box,
  Typography,
  Alert,
  CircularProgress,
  LinearProgress,
  Chip,
} from '@mui/material';
import CloudUploadIcon from '@mui/icons-material/CloudUpload';
import AttachFileIcon from '@mui/icons-material/AttachFile';
import { documentService } from '../services/documentService';
import { UploadDocumentRequest } from '../types';
import { showToast } from '../utils/toast';

interface UploadDocumentDialogProps {
  open: boolean;
  onClose: () => void;
  onDocumentUploaded: () => void;
  projectId: number;
}

const UploadDocumentDialog: React.FC<UploadDocumentDialogProps> = ({
  open,
  onClose,
  onDocumentUploaded,
  projectId,
}) => {
  const [file, setFile] = useState<File | null>(null);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFile = event.target.files?.[0];
    if (selectedFile) {
      setFile(selectedFile);
      if (!title) {
        // Set title to filename without extension
        const nameWithoutExt = selectedFile.name.replace(/\.[^/.]+$/, '');
        setTitle(nameWithoutExt);
      }
      setError(null);
    }
  };

  const handleUpload = async () => {
    if (!file) {
      setError('Please select a file to upload');
      return;
    }

    setUploading(true);
    setError(null);

    try {
      const uploadData: UploadDocumentRequest = {
        file,
        projectId,
        title: title.trim() || file.name,
        description: description.trim(),
      };

      await documentService.uploadDocument(uploadData);
      showToast.success('Document uploaded successfully!');
      onDocumentUploaded();
      handleClose();
    } catch (err: any) {
      if (err.response?.status === 401) {
        return; // Let API interceptor handle redirect
      }
      const errorMessage = err.response?.data?.message || 'Failed to upload document';
      setError(errorMessage);
      showToast.error(errorMessage);
    } finally {
      setUploading(false);
    }
  };

  const handleClose = () => {
    setFile(null);
    setTitle('');
    setDescription('');
    setError(null);
    onClose();
  };

  const formatFileSize = (bytes: number): string => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  const isValidFile = (file: File): boolean => {
    // Add file size limit (e.g., 50MB)
    const maxSize = 50 * 1024 * 1024; // 50MB
    return file.size <= maxSize;
  };

  return (
    <Dialog open={open} onClose={handleClose} maxWidth="sm" fullWidth>
      <DialogTitle>Upload Document</DialogTitle>
      <DialogContent>
        <Box sx={{ mb: 3 }}>
          <Typography variant="body2" color="text.secondary" gutterBottom>
            Upload a document to this project
          </Typography>
          
          {/* File Upload Button */}
          <Button
            variant="outlined"
            component="label"
            fullWidth
            startIcon={<CloudUploadIcon />}
            sx={{ mt: 2, mb: 2, py: 2 }}
            disabled={uploading}
          >
            {file ? 'Change File' : 'Choose File'}
            <input
              type="file"
              hidden
              onChange={handleFileChange}
              accept=".pdf,.doc,.docx,.txt,.jpg,.jpeg,.png,.gif,.xls,.xlsx,.ppt,.pptx"
            />
          </Button>

          {/* Selected File Info */}
          {file && (
            <Box sx={{ p: 2, bgcolor: 'grey.50', borderRadius: 1, mb: 2 }}>
              <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 1 }}>
                <AttachFileIcon color="primary" />
                <Typography variant="body2" sx={{ fontWeight: 'medium' }}>
                  {file.name}
                </Typography>
              </Box>
              <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap' }}>
                <Chip
                  label={formatFileSize(file.size)}
                  size="small"
                  variant="outlined"
                />
                <Chip
                  label={file.type || 'Unknown type'}
                  size="small"
                  variant="outlined"
                />
                {!isValidFile(file) && (
                  <Chip
                    label="File too large (max 50MB)"
                    size="small"
                    color="error"
                  />
                )}
              </Box>
            </Box>
          )}

          {/* Title Field */}
          <TextField
            fullWidth
            label="Document Title"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            margin="normal"
            disabled={uploading}
            helperText="If empty, filename will be used"
          />

          {/* Description Field */}
          <TextField
            fullWidth
            label="Description (Optional)"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            margin="normal"
            multiline
            rows={3}
            disabled={uploading}
          />

          {/* Upload Progress */}
          {uploading && (
            <Box sx={{ mt: 2 }}>
              <LinearProgress />
              <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                Uploading document...
              </Typography>
            </Box>
          )}

          {/* Error Message */}
          {error && (
            <Alert severity="error" sx={{ mt: 2 }}>
              {error}
            </Alert>
          )}
        </Box>
      </DialogContent>
      <DialogActions>
        <Button onClick={handleClose} disabled={uploading}>
          Cancel
        </Button>
        <Button
          onClick={handleUpload}
          variant="contained"
          disabled={!file || !isValidFile(file!) || uploading}
          startIcon={uploading ? <CircularProgress size={16} /> : <CloudUploadIcon />}
        >
          {uploading ? 'Uploading...' : 'Upload'}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default UploadDocumentDialog;