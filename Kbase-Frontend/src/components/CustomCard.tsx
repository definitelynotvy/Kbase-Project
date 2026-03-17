import React from 'react';
import {
  Card,
  CardContent,
  CardActions,
  Typography,
  Button,
  Box,
} from '@mui/material';

interface CustomCardProps {
  title: string;
  description: string;
  actionText?: string;
  onAction?: () => void;
}
//
const CustomCard: React.FC<CustomCardProps> = ({
  title,
  description,
  
  actionText = 'Learn More',
  onAction,
}) => {
  return (
    <Card sx={{ minWidth: 275, height: '100%' }}>
      <CardContent>
        <Typography variant="h5" component="div" gutterBottom>
          {title}
        </Typography>
        <Typography variant="body2" color="text.secondary">
          {description}
        </Typography>
      </CardContent>
      {onAction && (
        <CardActions>
          <Button size="small" onClick={onAction}>
            {actionText}
          </Button>
        </CardActions>
      )}
    </Card>
  );
};

export default CustomCard;
