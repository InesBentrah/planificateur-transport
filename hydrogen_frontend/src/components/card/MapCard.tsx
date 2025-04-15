import React, { useEffect, useState } from 'react';
import {
  MapContainer,
  TileLayer,
  Marker,
  Popup,
  ZoomControl,
  Polyline,
} from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { LatLngExpression, Icon } from 'leaflet';
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';
import RoutingMachine from '@/lib/RoutingMachine';

import { MapLocation } from '@/types/MapLocation';
import { Etape } from '@/types/Etape';

interface MapProps {
  center: LatLngExpression;
  zoom: number;
  showRoute?: boolean;
  arrets: Etape[];
}

const MapCard: React.FC<MapProps> = ({
  center,
  zoom,
  showRoute = false,
  arrets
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

        {showRoute && 
          arrets.slice(0, -1).map((_, index) => {
            const stop1 = arrets[index];
            const stop2 = arrets[index + 1];

            return (
              <>
              {
              defaultIcon && (
                  <Marker
                    key={index}
                    position={[stop1['stop']['coordonnees']['latitude'], stop1['stop']['coordonnees']['longitude']]}
                    icon={defaultIcon}
                  >
                    <Popup>
                      <div>
                        <h3>{stop1['ligne']}</h3>
                      </div>
                    </Popup>
                  </Marker>
                )
              }
              <Polyline 
                positions={[[stop1['stop']['coordonnees']['latitude'], stop1['stop']['coordonnees']['longitude']],
                  [stop2['stop']['coordonnees']['latitude'], stop2['stop']['coordonnees']['longitude']]]}
                color={"#"+stop1['color']}
                weight={5}
              />
              </>
            );
          })
        }
      </MapContainer>
    </div>
  );
};

export default MapCard;
