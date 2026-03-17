import apiClient from './api';
import { Document, UploadDocumentRequest } from '../types';

export const documentService = {
  /**
   * Upload a document
   */
  uploadDocument: async (uploadData: UploadDocumentRequest): Promise<Document> => {
    const formData = new FormData();
    formData.append('file', uploadData.file);
    
    if (uploadData.projectId !== undefined) {
      formData.append('projectId', uploadData.projectId.toString());
    }
    if (uploadData.title) {
      formData.append('title', uploadData.title);
    }
    if (uploadData.description) {
      formData.append('description', uploadData.description);
    }
    
    const response = await apiClient.post<Document>('/documents/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  /**
   * Download a document by ID
   */
  downloadDocument: async (documentId: number): Promise<Blob> => {
    const response = await apiClient.get(`/documents/${documentId}/download`, {
      responseType: 'blob',
    });
    return response.data;
  },

  /**
   * Get documents for a project
   */
  getProjectDocuments: async (projectId: number): Promise<Document[]> => {
    const response = await apiClient.get<Document[]>(`/documents/project/${projectId}`);
    return response.data;
  },

  /**
   * Delete a document (soft delete - changes status)
   */
  deleteDocument: async (documentId: number): Promise<void> => {
    await apiClient.delete(`/documents/${documentId}`);
  },
};