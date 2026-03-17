export interface User {
  id: string;
  name: string;
  email: string;
  role?: string;
  createdAt?: string;
}

// User Profile from /api/users/me
export interface UserProfile {
  id: number;
  email: string;
  fullName: string;
  role: string;
  createdAt: string;
  updatedAt: string;
  active: boolean;
  owner: boolean;
  admin: boolean;
  user: boolean;
}

// Auth Request Types
export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
}

// Auth Response Types
export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  email: string;
  role: string;
}

export interface RegisterResponse {
  message: string;
}

export interface AuthResponse {
  user: User;
  token: string;
}

export interface ApiError {
  message: string;
  code?: string;
  status?: number;
}

// Project Types
export interface ProjectOwner {
  id: number;
  email: string;
  fullName: string;
  role: string;
}

export interface ProjectMember {
  id: number;
  user: {
    id: number;
    email: string;
    fullName: string;
    role: string;
  };
  role: string;
  joinedAt: string;
}

export interface Project {
  id: number;
  projectName: string;
  description: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
  owner: ProjectOwner;
  documentCount: number;
  members: ProjectMember[];
}

export interface ProjectsResponse {
  content: Project[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  lastPage: boolean;
}

export interface CreateProjectRequest {
  projectName: string;
  description: string;
}

// User Search Types
export interface SearchUser {
  id: number;
  email: string;
  fullName: string;
  role: string;
  createdAt: string;
  updatedAt: string;
  active: boolean;
  owner: boolean;
  admin: boolean;
  user: boolean;
}

export interface AddMemberRequest {
  userId: number;
}

// Document Types
export interface Document {
  id: number;
  projectId: number | null;
  uploadedBy: UserProfile | null;
  title: string;
  fileName: string;
  fileType: string;
  fileSize: number;
  mimeType: string;
  description: string;
  createdAt: string;
  updatedAt: string;
}

export interface UploadDocumentRequest {
  file: File;
  projectId?: number;
  title?: string;
  description?: string;
}
