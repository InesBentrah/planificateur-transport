import React, { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup, useMap } from 'react-leaflet';
import { Card } from '@/components/ui/card';
import 'leaflet/dist/leaflet.css';
import { LatLngExpression, Icon, LatLngBoundsExpression } from 'leaflet';
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';

import { MapLocation } from '@/types/MapLocation';

interface MapProps {
  center: LatLngExpression;
  zoom: number;
  locations: MapLocation[];
}

// This component will update map settings when online status changes
interface MapSettingsUpdaterProps {
  useOnlineTiles: boolean;
  minZoomLevel: number;
  maxZoomLevel: number;
  idfBounds: LatLngBoundsExpression;
}

const MapSettingsUpdater: React.FC<MapSettingsUpdaterProps> = ({ useOnlineTiles, minZoomLevel, maxZoomLevel, idfBounds }) => {
  const map = useMap();
  
  useEffect(() => {
    if (useOnlineTiles) {
      // Remove restrictions for online mode
      map.setMinZoom(0);
      map.setMaxZoom(18);
      map.setMaxBounds(undefined);
    } else {
      // Apply restrictions for offline mode
      map.setMinZoom(minZoomLevel);
      map.setMaxZoom(maxZoomLevel);
      map.setMaxBounds(idfBounds);
    }
  }, [useOnlineTiles, map, minZoomLevel, maxZoomLevel, idfBounds]);
  
  return null;
};

const MapCard: React.FC<MapProps> = ({ center, zoom, locations }) => {
  const [defaultIcon, setDefaultIcon] = useState<Icon | null>(null);
  const [useOnlineTiles, setUseOnlineTiles] = useState<boolean>(false);

  // Offline map constraints
  const minZoomLevel = 10;
  const maxZoomLevel = 15;
  const idfBounds: LatLngBoundsExpression = [
    [48.46, 1.76],  // Coin sud-ouest (lat, lng)
    [49.153, 3.16]   // Coin nord-est (lat, lng)
  ];
  
  useEffect(() => {
    const DefaultIcon = new Icon({
      iconUrl: icon,
      shadowUrl: iconShadow,
      iconSize: [25, 41],
      iconAnchor: [12, 41]
    });
    
    setDefaultIcon(DefaultIcon);
  }, []);

  useEffect(() => {
    // Check if online tiles are available
    const checkOnlineTiles = async () => {
      try {
        // Simple ping test
        const response = await fetch("https://a.tile.openstreetmap.org/0/0/0.png", {
          method: 'HEAD',
          cache: 'no-store',
          signal: AbortSignal.timeout(2000) // 2 second timeout
        });
        
        const isOnline = response.ok;
        if (useOnlineTiles !== isOnline) {
          setUseOnlineTiles(isOnline);
        }
      } catch {
        if (useOnlineTiles) {
          setUseOnlineTiles(false);
        }
      }
    };

    checkOnlineTiles();

    // Set up periodic checking every 3 seconds
    const intervalId = setInterval(checkOnlineTiles, 3000);
    
    return () => {
      clearInterval(intervalId);
    };
  }, [useOnlineTiles]);

  return (
    <Card className="map-container w-[1000px] h-screen">
      <MapContainer
        center={center}
        zoom={zoom}
        scrollWheelZoom={true}
        style={{ height: '100%', width: '100%' }}
        // Initial values - will be updated by MapSettingsUpdater
        minZoom={useOnlineTiles ? 0 : minZoomLevel}
        maxZoom={useOnlineTiles ? 18 : maxZoomLevel}
        maxBoundsViscosity={useOnlineTiles ? undefined : 1.0}
      >
        {/* Custom component to update map settings when online status changes */}
        <MapSettingsUpdater 
          useOnlineTiles={useOnlineTiles}
          minZoomLevel={minZoomLevel}
          maxZoomLevel={maxZoomLevel}
          idfBounds={idfBounds}
        />
        
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url={useOnlineTiles
            ? "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
            : "/api/tiles/{z}/{x}/{y}.png"
          }
        />

        {defaultIcon && locations.map((location) => (
          <Marker
            key={location.id}
            position={location.position}
            icon={defaultIcon}
          >
            <Popup>
              <div>
                <h3>{location.name}</h3>
                <p>{location.description}</p>
              </div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </Card>
  );
};

export default MapCard;