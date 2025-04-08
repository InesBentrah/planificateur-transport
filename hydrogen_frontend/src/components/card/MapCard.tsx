import React, { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';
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

const MapCard: React.FC<MapProps> = ({ center, zoom, locations }) => {
  const [defaultIcon, setDefaultIcon] = useState<Icon | null>(null);
  
  useEffect(() => {
    const DefaultIcon = new Icon({
      iconUrl: icon,
      shadowUrl: iconShadow,
      iconSize: [25, 41],
      iconAnchor: [12, 41]
    });
    
    setDefaultIcon(DefaultIcon);
  }, []);

  // Les limites de zoom basées sur vos tuiles disponibles (10-16)
  const minZoomLevel = 10;
  const maxZoomLevel = 15;

  // Définir les limites géographiques de l'Île-de-France (approximatif)
  const idfBounds: LatLngBoundsExpression = [
    [48.46, 1.76],  // Coin sud-ouest (lat, lng)
    [49.153, 3.16]   // Coin nord-est (lat, lng)
  ];

  return (
    <Card className="map-container w-[1000px] h-screen">
      <MapContainer 
        center={center} 
        zoom={Math.min(Math.max(zoom, minZoomLevel), maxZoomLevel)}
        scrollWheelZoom={true}
        style={{ height: '100%', width: '100%' }}
        minZoom={minZoomLevel}
        maxZoom={maxZoomLevel}
        maxBounds={idfBounds}
        maxBoundsViscosity={1.0}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="/api/tiles/{z}/{x}/{y}.png"
          // url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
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
