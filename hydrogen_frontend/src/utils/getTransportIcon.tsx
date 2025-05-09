import React from 'react';
import { Bus, CableCar, SquareM, TramFront, TrainFront } from 'lucide-react';

export const getTransportIcon = (type: string) => {
  switch (type.toLowerCase()) {
    case 'rail':
      return <TrainFront className="h-5 w-5 mr-2" />;
    case 'subway':
      return <SquareM className="h-5 w-5 mr-2" />;
    case 'bus':
      return <Bus className="h-5 w-5 mr-2" />;
    case 'funicular':
      return <CableCar className="h-5 w-5 mr-2" />;
    case 'tram':
      return <TramFront className="h-5 w-5 mr-2" />;
    default:
      return null;
  }
};