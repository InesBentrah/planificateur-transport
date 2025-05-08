import React, { useState, useEffect } from 'react';

import MapCard from '../components/card/MapCard';

import { LatLngExpression } from 'leaflet';
import { MapLocation } from '@/types/MapLocation';
import { Etape } from '@/types/Etape';
import { StopRep } from '@/types/StopRep';

type Props = {
  arrets: Etape[];
  position: StopRep | null;
  destination: StopRep | null;
  setPosition: (value: StopRep | null) => void;
  setDestination: (value: StopRep | null) => void;
}

const Home = ({
  arrets,
  position,
  destination,
  setPosition,
  setDestination,
}: Props) => {
  const mapCenter: LatLngExpression = [48.86, 2.33];

  return (
    <div className="w-full h-full">
        <MapCard
          center={mapCenter}
          zoom={14}
          showRoute={true}
          arrets={arrets}
          position={position}
          destination={destination}
          handlePositionChange={setPosition}
          handleDestinationChange={setDestination}
        />
    </div>
  );
};

export default Home;
