import React from 'react';
import { Card, CardContent } from '@/components/ui/card';

const IntineraryCard = () => {
  return (
    <Card>
      <CardContent className="flex w-full min-h-10 justify-center items-center animate-pulse">
        <p className="text-gray-500">Développement en cours</p>
      </CardContent>
    </Card>
  );
};

export default IntineraryCard;
