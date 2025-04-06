import React, { useEffect, useState } from 'react';
import {
  MapContainer,
  TileLayer,
  Marker,
  Popup,
  ZoomControl,
} from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { LatLngExpression, Icon } from 'leaflet';
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';
import RoutingMachine from '@/lib/RoutingMachine';

import { MapLocation } from '@/types/MapLocation';

interface MapProps {
  center: LatLngExpression;
  zoom: number;
  locations: MapLocation[];
  showRoute?: boolean;
}

const MapCard: React.FC<MapProps> = ({
  center,
  zoom,
  locations,
  showRoute = false,
}) => {
  const [defaultIcon, setDefaultIcon] = useState<Icon | null>(null);

  useEffect(() => {
    const DefaultIcon = new Icon({
      iconUrl: icon,
      shadowUrl: iconShadow,
      iconSize: [25, 41],
      iconAnchor: [12, 41],
    });

    setDefaultIcon(DefaultIcon);
  }, []);

  return (
    <div className="map-container w-full h-screen">
      <MapContainer
        center={center}
        zoom={zoom}
        scrollWheelZoom={true}
        zoomControl={false}
        style={{ height: '100%', width: '100%' }}
        className='z-0'
      >
        <ZoomControl position="topright" />
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        {defaultIcon &&
          locations.map((location) => (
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

        {showRoute && (
          <>
            <RoutingMachine
              start={[48.85837, 2.294481]}
              end={[48.844304, 2.374377]}
              LineColor={'#FF0000'}
            />

            <RoutingMachine
              start={[48.844304, 2.374377]}
              end={[48.847759, 2.439497]}
              LineColor={'#0000FF'}
            />
          </>
        )}
      </MapContainer>
    </div>
  );
};

export default MapCard;
