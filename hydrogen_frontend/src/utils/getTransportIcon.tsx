import React from 'react';
import { Bus, CableCar, SquareM, TramFront, TrainFront } from 'lucide-react';

/**
 * Retourne une icône correspondant au type de transport spécifié.
 *
 * @param type - Le type de transport (ex: 'rail', 'subway', 'bus').
 * @returns Un composant d'icône React ou `null` si le type n'est pas reconnu.
 */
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
