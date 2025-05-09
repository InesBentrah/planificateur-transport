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
import { Etape } from '@/types/Etape';
import { useSidebar } from '@/components/ui/sidebar';
import { StopRep } from '@/types/StopRep';
import MapEvents from '../MapEvents';
import { useIcon } from '@/hooks/useIcon';
import { iconCircle } from '../../../public/index'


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

interface CenterMapProps {
  arrets: Etape[];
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
  const defaultIcon = useIcon({
    iconUrl: iconCircle,
    iconSize: [10, 10],
    iconAnchor: [5, 5],
  });
  const [useOnlineTiles, setUseOnlineTiles] = useState<boolean>(false);
  const [markers, setMarkers] = useState<LatLngExpression[]>([]);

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

  const CenterMap: React.FC<CenterMapProps> = ({ arrets }) => {
    const map = useMap();
    let center = Math.floor(arrets.length / 2)
    useEffect(() => {
      if (!arrets || arrets.length === 0) return;
      const latlng: LatLngExpression = [
        arrets[center].stop.coordonnees.latitude,
        arrets[center].stop.coordonnees.longitude
      ];
      map.flyTo(latlng, 12); 
    }, [arrets, map]);
  
    return null;
  };

  console.log("arrets", arrets);
  const polyLineKey = arrets.map((stop) => stop.stop.coordonnees.latitude + stop.stop.coordonnees.longitude).join('-');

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

        {arrets.length > 0 &&  <CenterMap arrets={arrets} /> }

        {showRoute && 
          arrets.map((stop1, index) => {
            const stop2 = index + 1 < arrets.length ? arrets[index + 1] : null;
            const color = stop2?.ligne === "Marche à pied" ? "000000" : stop2?.color;

            return (
              <React.Fragment key={`route-segment-${index}`}>
                {
                  defaultIcon && (
                    <Marker
                      key={`marker-${index}`}
                      position={[stop1.stop.coordonnees.latitude, stop1.stop.coordonnees.longitude]}
                      icon={defaultIcon}
                    >
                      <Popup>
                        <div>
                          <h3>{stop1.stop.nomArret}</h3>
                        </div>
                      </Popup>
                    </Marker>
                  )
                }
                {
                  stop2 && (
                    <Polyline
                      key={`polyline-${polyLineKey}-${index}`}
                      positions={[
                        [stop1.stop.coordonnees.latitude, stop1.stop.coordonnees.longitude],
                        [stop2.stop.coordonnees.latitude, stop2.stop.coordonnees.longitude]
                      ]}
                      color={"#"+color}
                      weight={5}
                      dashArray= {stop2.ligne === "Marche à pied" ? "10, 10": ""}
                    />
                  )
                }
              </React.Fragment>
            );
          })
        }
        <MapEvents 
          markers={markers}
          setMarkers={setMarkers}
          handlePositionChange={handlePositionChange}
          handleDestinationChange={handleDestinationChange}
        />
      </MapContainer>
    </div>
  );
};

export default MapCard;