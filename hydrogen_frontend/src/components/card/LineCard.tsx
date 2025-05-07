import React from 'react';
import { Card, CardContent } from '@/components/ui/card';

interface LineCardProps {

}

const LineCard: React.FC<LineCardProps> = () => {


  return (
    <Card>
      <CardContent className="flex w-full gap-4">
        <span className='text-gray-500 animate-pulse'>
          Développement en cours
        </span>
      </CardContent>
    </Card>
  );
};

export default LineCard;
