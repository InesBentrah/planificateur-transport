import React, { useState, useEffect } from 'react';

import MapCard from '../components/card/MapCard';

import { LatLngExpression } from 'leaflet';
import { MapLocation } from '@/types/MapLocation';

import { WifiOff } from 'lucide-react';
import { Etape } from '@/types/Etape';


type Props = {
  arrets: Etape[];
}

const Home = ({
  arrets
}: Props) => {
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

  return (
    <div className="w-full h-full">
      {isOnline && (
        <MapCard
          center={mapCenter}
          zoom={14}
          showRoute={true}
          arrets={arrets}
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
    </div>
  );
};

export default Home;
