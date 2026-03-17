import apiClient from './api';
import { ProjectsResponse, CreateProjectRequest, Project, SearchUser, AddMemberRequest } from '../types';

export const projectService = {
  /**
   * Get all projects with pagination
   */
  getProjects: async (page: number = 0, size: number = 10): Promise<ProjectsResponse> => {
    const response = await apiClient.get<ProjectsResponse>('/projects', {
      params: { page, size },
    });
    return response.data;
  },

  /**
   * Create a new project
   */
  createProject: async (projectData: CreateProjectRequest): Promise<Project> => {
    const formData = new FormData();
    formData.append('projectName', projectData.projectName);
    formData.append('description', projectData.description);
    
    const response = await apiClient.post<Project>('/projects', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  /**
   * Get a single project by ID
   */
  getProjectById: async (id: number): Promise<Project> => {
    const response = await apiClient.get<Project>(`/projects/${id}`);
    return response.data;
  },

  /**
   * Update a project
   */
  updateProject: async (id: number, projectData: Partial<CreateProjectRequest>): Promise<Project> => {
    const response = await apiClient.put<Project>(`/projects/${id}`, projectData);
    return response.data;
  },

  /**
   * Delete a project
   */
  deleteProject: async (id: number): Promise<void> => {
    await apiClient.delete(`/projects/${id}`);
  },

  /**
   * Search users by email
   */
  searchUsers: async (email: string): Promise<SearchUser[]> => {
    const response = await apiClient.get<SearchUser[]>('/users/search', {
      params: { email },
    });
    return response.data;
  },

  /**
   * Add a member to a project
   */
  addMemberToProject: async (projectId: number, userId: number): Promise<void> => {
    const formData = new FormData();
    formData.append('userId', userId.toString());
    
    await apiClient.post(`/projects/${projectId}/members`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },
};
