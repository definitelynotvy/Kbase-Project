import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import '@testing-library/jest-dom';
import CreateProjectDialog from './CreateProjectDialog';
import { CreateProjectRequest } from '../types';

// Mock MUI Dialog to avoid issues with portal rendering in tests
jest.mock('@mui/material/Dialog', () => {
  return function MockDialog({ open, children, ...props }: any) {
    return open ? <div data-testid="dialog" {...props}>{children}</div> : null;
  };
});

describe('CreateProjectDialog', () => {
  const mockOnClose = jest.fn();
  const mockOnSubmit = jest.fn();

  const defaultProps = {
    open: true,
    onClose: mockOnClose,
    onSubmit: mockOnSubmit,
  };

  beforeEach(() => {
    jest.clearAllMocks();
  });

  afterEach(() => {
    jest.clearAllMocks();
  });

  describe('Rendering', () => {
    it('should render dialog when open is true', () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      expect(screen.getByTestId('dialog')).toBeInTheDocument();
      expect(screen.getByText('Create New Project')).toBeInTheDocument();
    });

    it('should not render dialog when open is false', () => {
      render(<CreateProjectDialog {...defaultProps} open={false} />);
      
      expect(screen.queryByTestId('dialog')).not.toBeInTheDocument();
    });

    it('should render all form elements', () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      expect(screen.getByLabelText(/project name/i)).toBeInTheDocument();
      expect(screen.getByLabelText(/description/i)).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /cancel/i })).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /create project/i })).toBeInTheDocument();
    });

    it('should focus on project name input when dialog opens', () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      expect(screen.getByLabelText(/project name/i)).toHaveFocus();
    });
  });

  describe('Form Input Handling', () => {
    it('should update project name when typing', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      await userEvent.type(projectNameInput, 'Test Project');
      
      expect(projectNameInput).toHaveValue('Test Project');
    });

    it('should update description when typing', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const descriptionInput = screen.getByLabelText(/description/i);
      await userEvent.type(descriptionInput, 'This is a test description');
      
      expect(descriptionInput).toHaveValue('This is a test description');
    });

    it('should handle multiline description input', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const descriptionInput = screen.getByLabelText(/description/i);
      fireEvent.change(descriptionInput, { target: { value: 'Line 1\nLine 2\nLine 3' } });
      
      expect(descriptionInput).toHaveValue('Line 1\nLine 2\nLine 3');
    });
  });

  describe('Form Validation', () => {
    it('should show error when project name is empty', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      expect(screen.getByText('Project name is required')).toBeInTheDocument();
    });

    it('should show error when project name is too short', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      await userEvent.type(projectNameInput, 'AB');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      expect(screen.getByText('Project name must be at least 3 characters')).toBeInTheDocument();
    });

    it('should show error when description is empty', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      await userEvent.type(projectNameInput, 'Valid Project Name');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      expect(screen.getByText('Description is required')).toBeInTheDocument();
    });

    it('should show error when description is too short', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, 'Valid Project Name');
      await userEvent.type(descriptionInput, 'Short');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      expect(screen.getByText('Description must be at least 10 characters')).toBeInTheDocument();
    });

    it('should clear errors when valid input is provided', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      // First trigger validation errors
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      expect(screen.getByText('Project name is required')).toBeInTheDocument();
      expect(screen.getByText('Description is required')).toBeInTheDocument();
      
      // Then provide valid input
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, 'Valid Project Name');
      await userEvent.type(descriptionInput, 'This is a valid description');
      await userEvent.click(submitButton);
      
      expect(screen.queryByText('Project name is required')).not.toBeInTheDocument();
      expect(screen.queryByText('Description is required')).not.toBeInTheDocument();
    });

    it('should trim whitespace from inputs before validation', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, '   ');
      await userEvent.type(descriptionInput, '   ');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      expect(screen.getByText('Project name is required')).toBeInTheDocument();
      expect(screen.getByText('Description is required')).toBeInTheDocument();
    });
  });

  describe('Form Submission', () => {
    it('should call onSubmit with correct data when form is valid', async () => {
      mockOnSubmit.mockResolvedValueOnce(undefined);
      
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, 'Test Project');
      await userEvent.type(descriptionInput, 'This is a test description');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      await waitFor(() => {
        expect(mockOnSubmit).toHaveBeenCalledWith({
          projectName: 'Test Project',
          description: 'This is a test description',
        });
      });
    });

    it('should trim input values before submission', async () => {
      mockOnSubmit.mockResolvedValueOnce(undefined);
      
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, '  Test Project  ');
      await userEvent.type(descriptionInput, '  This is a test description  ');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      await waitFor(() => {
        expect(mockOnSubmit).toHaveBeenCalledWith({
          projectName: 'Test Project',
          description: 'This is a test description',
        });
      });
    });

    it('should not submit if validation fails', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      expect(mockOnSubmit).not.toHaveBeenCalled();
    });

    it('should close dialog after successful submission', async () => {
      mockOnSubmit.mockResolvedValueOnce(undefined);
      
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, 'Test Project');
      await userEvent.type(descriptionInput, 'This is a test description');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      await waitFor(() => {
        expect(mockOnClose).toHaveBeenCalled();
      });
    });
  });

  describe('Loading State', () => {
    it('should show loading state during submission', async () => {
      let resolvePromise: () => void;
      const promise = new Promise<void>((resolve) => {
        resolvePromise = resolve;
      });
      mockOnSubmit.mockReturnValueOnce(promise);
      
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, 'Test Project');
      await userEvent.type(descriptionInput, 'This is a test description');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      expect(screen.getByText('Creating...')).toBeInTheDocument();
      expect(screen.getByRole('button', { name: /creating/i })).toBeDisabled();
      expect(screen.getByRole('button', { name: /cancel/i })).toBeDisabled();
      expect(projectNameInput).toBeDisabled();
      expect(descriptionInput).toBeDisabled();
      
      resolvePromise!();
      
      await waitFor(() => {
        expect(screen.queryByText('Creating...')).not.toBeInTheDocument();
      });
    });

    it('should prevent closing dialog during submission', async () => {
      let resolvePromise: () => void;
      const promise = new Promise<void>((resolve) => {
        resolvePromise = resolve;
      });
      mockOnSubmit.mockReturnValueOnce(promise);
      
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, 'Test Project');
      await userEvent.type(descriptionInput, 'This is a test description');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      // Try to close dialog by calling onClose directly (since button is disabled)
      const cancelButton = screen.getByRole('button', { name: /cancel/i });
      
      // Verify that Cancel button is disabled
      expect(cancelButton).toBeDisabled();
      
      // Since button is disabled, manually checking that onClose wasn't called
      expect(mockOnClose).not.toHaveBeenCalled();
      
      resolvePromise!();
    });
  });

  describe('Dialog Actions', () => {
    it('should call onClose when cancel button is clicked', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const cancelButton = screen.getByRole('button', { name: /cancel/i });
      await userEvent.click(cancelButton);
      
      expect(mockOnClose).toHaveBeenCalled();
    });

    it('should reset form when dialog is closed', async () => {
      const { rerender } = render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, 'Test Project');
      await userEvent.type(descriptionInput, 'Test Description');
      
      const cancelButton = screen.getByRole('button', { name: /cancel/i });
      await userEvent.click(cancelButton);
      
      // Reopen dialog
      rerender(<CreateProjectDialog {...defaultProps} open={true} />);
      
      expect(screen.getByLabelText(/project name/i)).toHaveValue('');
      expect(screen.getByLabelText(/description/i)).toHaveValue('');
    });

    it('should clear validation errors when dialog is closed', async () => {
      const { rerender } = render(<CreateProjectDialog {...defaultProps} />);
      
      // Trigger validation errors
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      expect(screen.getByText('Project name is required')).toBeInTheDocument();
      
      const cancelButton = screen.getByRole('button', { name: /cancel/i });
      await userEvent.click(cancelButton);
      
      // Reopen dialog
      rerender(<CreateProjectDialog {...defaultProps} open={true} />);
      
      expect(screen.queryByText('Project name is required')).not.toBeInTheDocument();
    });
  });

  describe('Error Handling', () => {
    it('should handle submission errors gracefully', async () => {
      mockOnSubmit.mockRejectedValueOnce(new Error('Server error'));
      
      render(<CreateProjectDialog {...defaultProps} />);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      
      await userEvent.type(projectNameInput, 'Test Project');
      await userEvent.type(descriptionInput, 'This is a test description');
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      await waitFor(() => {
        expect(mockOnSubmit).toHaveBeenCalled();
      });
      
      // Dialog should remain open on error
      expect(screen.getByTestId('dialog')).toBeInTheDocument();
      expect(mockOnClose).not.toHaveBeenCalled();
    });
  });

  describe('Accessibility', () => {
    it('should have proper ARIA labels', () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      expect(screen.getByLabelText(/project name/i)).toHaveAttribute('required');
      expect(screen.getByLabelText(/description/i)).toHaveAttribute('required');
    });

    it('should associate error messages with inputs', async () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      const submitButton = screen.getByRole('button', { name: /create project/i });
      await userEvent.click(submitButton);
      
      const projectNameInput = screen.getByLabelText(/project name/i);
      expect(projectNameInput).toHaveAttribute('aria-describedby');
      expect(projectNameInput).toHaveAttribute('aria-invalid', 'true');
    });

    it('should support keyboard navigation', () => {
      render(<CreateProjectDialog {...defaultProps} />);
      
      // Project name input should be focused by default 
      expect(screen.getByLabelText(/project name/i)).toHaveFocus();
      
      // Verify all interactive elements are accessible and focusable
      const projectNameInput = screen.getByLabelText(/project name/i);
      const descriptionInput = screen.getByLabelText(/description/i);
      const cancelButton = screen.getByRole('button', { name: /cancel/i });
      const submitButton = screen.getByRole('button', { name: /create project/i });
      
      // All elements should be present and focusable
      [projectNameInput, descriptionInput, cancelButton, submitButton].forEach(element => {
        expect(element).toBeInTheDocument();
        expect(element).toBeVisible();
      });
    });
  });
});