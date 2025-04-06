import React, { useState, useEffect } from 'react';

import SearchCard from '../components/card/SearchCard';
import MapCard from '../components/card/MapCard';

import { LatLngExpression } from 'leaflet';
import { MapLocation } from '@/types/MapLocation';

import { WifiOff } from 'lucide-react';
import IntineraryCard from '@/components/card/ItineraryCard';
import { Stop } from '@/types/Stop';

const Home = () => {
  const [position, setPosition] = useState<Stop | null>(null);
  const [destination, setDestination] = useState<Stop | null>(null);

  const handlePositionChange = (value: Stop | null) => {
    setPosition(value);
  };

  const handleDestinationChange = (value: Stop | null) => {
    setDestination(value);
  };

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
    <main className="flex gap-2 mx-4">
      <div className="flex flex-col justify-center h-full gap-2">
        <SearchCard
          position={position}
          destination={destination}
          onPositionChange={handlePositionChange}
          onDestinationChange={handleDestinationChange}
        />
        <IntineraryCard />
      </div>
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
