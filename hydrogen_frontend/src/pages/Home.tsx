import React, { useState, useEffect } from 'react';

import SearchCard from '../components/card/SearchCard';
import MapCard from '../components/card/MapCard';

import { LatLngExpression } from 'leaflet';
import { MapLocation } from '@/types/MapLocation';

import { WifiOff } from 'lucide-react';

const Home = () => {
  const [isOnline, setIsOnline] = useState<boolean>(navigator.onLine);

  useEffect(() => {
    const handleOnline = () => setIsOnline(true);
    const handleOffline = () => setIsOnline(false);

    window.addEventListener('online', handleOnline);
    window.addEventListener('offline', handleOffline);

    return () => {
      window.removeEventListener('online', handleOnline);
      window.removeEventListener('offline', handleOffline);
    };
  }, []);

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
      <SearchCard />
      {isOnline && locations.length > 0 && (
        <MapCard
          center={mapCenter}
          zoom={14}
          locations={locations}
          showRoute={true}
        />
      )}
      {!isOnline && (
        <div className="flex flex-col items-center justify-center h-screen">
          <WifiOff size={48} />
          <p className="text-lg">
            Vous êtes hors ligne, pour afficher la carte, veuillez vous
            connecter à Internet.
          </p>
        </div>
      )}
    </main>
  );
};

export default Home;
