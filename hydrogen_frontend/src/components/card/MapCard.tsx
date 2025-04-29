import React, { useEffect, useState } from 'react';
import {
  MapContainer,
  TileLayer,
  Marker,
  Popup,
  useMap,
  ZoomControl,
  Polyline,
  useMapEvents
} from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { LatLngExpression, Icon, LatLngBoundsExpression } from 'leaflet';
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';
import RoutingMachine from '@/lib/RoutingMachine';

import { MapLocation } from '@/types/MapLocation';
import { Etape } from '@/types/Etape';
import { useSidebar } from '@/components/ui/sidebar';
import { keyframes } from 'framer-motion';
import { StopRep } from '@/types/StopRep';


const franceBounds: LatLngBoundsExpression = [
  [42.86724335803936, -5.115694769961799],  // Coin sud-ouest (lat, lng)
  [50.889126785527864, 8.550363242396145]   // Coin nord-est (lat, lng)
];

const idfBounds: LatLngBoundsExpression = [
  [48.46, 1.76],  // Coin sud-ouest (lat, lng)
  [49.153, 3.16]   // Coin nord-est (lat, lng)
];

interface MapProps {
  center: LatLngExpression;
  zoom: number;
  showRoute?: boolean;
  arrets: Etape[];
  position: StopRep | null;
  destination: StopRep | null;
  handlePositionChange: (value: StopRep | null) => void;
  handleDestinationChange: (value: StopRep | null) => void;
}

// This component will update map settings when online status changes
interface MapSettingsUpdaterProps {
  useOnlineTiles: boolean;
}

const MapResizeHandler: React.FC = () => {
  const map = useMap();
  const { state } = useSidebar();
  
  useEffect(() => {
    // Store current center
    const currentCenter = map.getCenter();
    
    // First timeout to handle the initial resize
    const timeoutId = setTimeout(() => {
      map.invalidateSize({animate: true, pan: false});
      
      // Second timeout to ensure tiles get loaded properly after resize
      setTimeout(() => {
        // Force map to recenter which triggers loading tiles in all directions
        map.panTo(currentCenter);
        
        // Small movements in each direction to trigger tile loading
        const currentBounds = map.getBounds();
        map.panInsideBounds(currentBounds.pad(0.1), {animate: false});
        
        // Final invalidation to ensure everything is updated
        map.invalidateSize({animate: false});
      }, 200);
    }, 100);
    
    return () => clearTimeout(timeoutId);
  }, [state, map]);
  
  return null;
};

const MapSettingsUpdater: React.FC<MapSettingsUpdaterProps> = ({useOnlineTiles}) => {
  const map = useMap();
  
  useEffect(() => {
    if (useOnlineTiles) {
      // Remove restrictions for online mode
      map.setMinZoom(0);
      map.setMaxZoom(18);
      map.setMaxBounds(franceBounds);
    } else {
      // Apply restrictions for offline mode
      map.setMinZoom(10);
      map.setMaxZoom(15);
      map.setMaxBounds(idfBounds);
    }
  }, [useOnlineTiles, map]);
  
  return null;
};

const MapCard: React.FC<MapProps> = ({
  center,
  zoom,
  showRoute = false,
  arrets,
  position,
  destination,
  handlePositionChange,
  handleDestinationChange,
}) => {
  const [defaultIcon, setDefaultIcon] = useState<Icon | null>(null);
  const [useOnlineTiles, setUseOnlineTiles] = useState<boolean>(false);

  useEffect(() => {
    const DefaultIcon = new Icon({
      iconUrl: icon,
      shadowUrl: iconShadow,
      iconSize: [25, 41],
      iconAnchor: [12, 41],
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


  const MapEvents = () => {
    const [markers, setMarkers] = useState<LatLngExpression[]>([]);

    useMapEvents({
      click(e) {
        if (markers.length < 2) {
          const newMarker = [e.latlng.lat, e.latlng.lng] as LatLngExpression;
          setMarkers((prevMarkers) => [...prevMarkers, newMarker]);
          
          handlePositionChange({
            lname: "Position",
            latitude: e.latlng.lat,
            longitude: e.latlng.lng,
            connections: [],
          })
        }
      },
    });

    return (
      <>
        {markers.map((marker, index) => (
          <Marker
            key={index}
            position={marker}
            icon={defaultIcon || undefined}
          >
            <Popup>
              <div>
                <h3>{index == 0 ? "Départ" : 'Destination'}</h3>
                <button
                  onClick={(e) => {
                    e.stopPropagation(); // Prevent map click event from being triggered
                    setMarkers((prevMarkers) => prevMarkers.filter((_, i) => i !== index));
                  }}
                  className="bg-red-500 text-white px-2 py-1 rounded mt-2"
                >
                  Supprimer
                </button>
              </div>
            </Popup>
          </Marker>
        ))} 
      </>
    );
  };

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
        {/* Custom component to handle map resizing when sidebar state changes */}
        <MapResizeHandler />
        {/* Custom component to update map settings when online status changes */}
        <MapSettingsUpdater useOnlineTiles={useOnlineTiles}/>
        
        <ZoomControl position="topright" />
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url={useOnlineTiles
            ? "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
            : "/api/tiles/{z}/{x}/{y}.png"
          }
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
        <MapEvents />
      </MapContainer>
    </div>
  );
};

export default MapCard;