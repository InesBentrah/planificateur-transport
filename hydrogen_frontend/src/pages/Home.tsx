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
  const mapCenter: LatLngExpression = [48.86, 2.33];

  return (
    <div className="w-full h-full">
        <MapCard
          center={mapCenter}
          zoom={14}
          showRoute={true}
          arrets={arrets}
        />
    </div>
  );
};

export default Home;
