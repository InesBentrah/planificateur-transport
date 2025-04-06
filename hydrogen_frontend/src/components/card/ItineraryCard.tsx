import React from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';

import { Map } from 'lucide-react';

const IntineraryCard = () => {

  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center">
          <Map />
          <span className="text-xl">Itinéraire</span>
        </CardTitle>
      </CardHeader>
      <CardContent className="flex w-full min-h-10 justify-center items-center animate-pulse">

      </CardContent>
    </Card>
  );
};

export default IntineraryCard;