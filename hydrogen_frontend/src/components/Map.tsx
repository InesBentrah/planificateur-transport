import React, { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { LatLngExpression, Icon } from 'leaflet';
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';

interface MapLocation {
  id: number;
  position: LatLngExpression;
  name: string;
  description: string;
}

interface MapProps {
  center: LatLngExpression;
  zoom: number;
  locations: MapLocation[];
}

const Map: React.FC<MapProps> = ({ center, zoom, locations }) => {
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

  return (
    <div className="map-container" style={{ height: '500px', width: '100%' }}>
      <MapContainer 
        center={center} 
        zoom={zoom} 
        scrollWheelZoom={true}
        style={{ height: '100%', width: '100%' }}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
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
    </div>
  );
};

export default Map;
