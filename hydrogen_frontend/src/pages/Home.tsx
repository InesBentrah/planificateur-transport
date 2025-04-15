import React, { useState, useEffect } from 'react';

import MapCard from '../components/card/MapCard';

import { LatLngExpression } from 'leaflet';
import { MapLocation } from '@/types/MapLocation';

import { WifiOff } from 'lucide-react';

const Home = () => {
  const mapCenter: LatLngExpression = [48.86, 2.33];

  const locations: MapLocation[] = [
    {
      id: 1,
      position: [48.85837, 2.294481],
      name: 'Tour Eiffel',
      description: 'Tour Eiffel',
    },
  ];

  return (
    <div className="w-full h-full">
      {(
        <MapCard
          center={mapCenter}
          zoom={14}
          locations={locations}
          showRoute={true}
        />
      )}
    </div>
  );
};

export default Home;
