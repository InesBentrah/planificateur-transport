import React from 'react';
import SearchCard from '@/components/card/SearchCard';
import MapCard from '@/components/card/MapCard';

import { Link } from 'react-router-dom';
import { LatLngExpression } from 'leaflet';
import { MapLocation } from '@/types/MapLocation';

const Online = () => {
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
    <main className="container mx-auto flex flex-col items-center gap-2 m-4">
      <div className="flex justify-center mb-3">
        <span className="text-white rounded-2xl underline">
          <Link className="m-3" to="/">
            Retourner à la version sans carte
          </Link>
        </span>
      </div>
      <SearchCard />
      <MapCard 
        center={mapCenter} 
        zoom={14} locations={locations} 
        showRoute={true} 
        />
    </main>
  );
};

export default Online;
