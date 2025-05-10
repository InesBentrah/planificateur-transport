import React, { useEffect, useState } from 'react';
import {
  MapContainer,
  TileLayer,
  Marker,
  Popup,
  useMap,
  ZoomControl,
  Polyline,
} from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import { LatLngExpression, LatLngBoundsExpression } from 'leaflet';
import { Etape } from '@/types/Etape';
import { useSidebar } from '@/components/ui/sidebar';
import { StopRep } from '@/types/StopRep';
import MapEvents from '../MapEvents';
import { useIcon } from '@/hooks/useIcon';
import { iconCircle } from '../../../public/index';
import { LineDetails } from '@/hooks/useLines';

const franceBounds: LatLngBoundsExpression = [
  [42.86724335803936, -5.115694769961799], // Coin sud-ouest (lat, lng)
  [50.889126785527864, 8.550363242396145], // Coin nord-est (lat, lng)
];

const idfBounds: LatLngBoundsExpression = [
  [48.46, 1.76], // Coin sud-ouest (lat, lng)
  [49.153, 3.16], // Coin nord-est (lat, lng)
];

interface MapProps {
  center: LatLngExpression;
  zoom: number;
  showRoute?: boolean;
  arrets: Etape[];
  handlePositionChange: (value: StopRep | null) => void;
  handleDestinationChange: (value: StopRep | null) => void;
  lineDetails?: LineDetails | null;
  disableMapClicks?: boolean;
}

interface MapSettingsUpdaterProps {
  useOnlineTiles: boolean;
}

interface CenterMapProps {
  arrets: Etape[];
  lineDetails?: LineDetails | null;
}

const MapResizeHandler: React.FC = () => {
  const map = useMap();
  const { state } = useSidebar();

  useEffect(() => {
    const currentCenter = map.getCenter();

    const timeoutId = setTimeout(() => {
      map.invalidateSize({ animate: true, pan: false });

      setTimeout(() => {
        map.panTo(currentCenter);

        const currentBounds = map.getBounds();
        map.panInsideBounds(currentBounds.pad(0.1), { animate: false });

        map.invalidateSize({ animate: false });
      }, 200);
    }, 100);

    return () => clearTimeout(timeoutId);
  }, [state, map]);

  return null;
};

const MapSettingsUpdater: React.FC<MapSettingsUpdaterProps> = ({
  useOnlineTiles,
}) => {
  const map = useMap();

  useEffect(() => {
    if (useOnlineTiles) {
      map.setMinZoom(0);
      map.setMaxZoom(18);
      map.setMaxBounds(franceBounds);
    } else {
      map.setMinZoom(10);
      map.setMaxZoom(15);
      map.setMaxBounds(idfBounds);
    }
  }, [useOnlineTiles, map]);

  return null;
};

/**
 * Composant React principal pour afficher la carte Leaflet.
 * Gère l'affichage des arrêts, des itinéraires et les interactions utilisateur.
 * @param {MapProps} props - Les propriétés du composant.
 * @returns {JSX.Element} Le composant de la carte (implémentation non fournie dans ce snippet).
 */
const MapCard: React.FC<MapProps> = ({
  center,
  zoom,
  showRoute = false,
  arrets,
  handlePositionChange,
  handleDestinationChange,
  lineDetails,
  disableMapClicks = false,
}) => {
  const defaultIcon = useIcon({
    iconUrl: iconCircle,
    iconSize: [10, 10],
    iconAnchor: [5, 5],
  });
  const [useOnlineTiles, setUseOnlineTiles] = useState<boolean>(false);
  const [markers, setMarkers] = useState<LatLngExpression[]>([]);

  useEffect(() => {
    const checkOnlineTiles = async () => {
      try {
        const response = await fetch(
          'https://a.tile.openstreetmap.org/0/0/0.png',
          {
            method: 'HEAD',
            cache: 'no-store',
            signal: AbortSignal.timeout(2000), // 2 second timeout
          }
        );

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

    const intervalId = setInterval(checkOnlineTiles, 3000);

    return () => {
      clearInterval(intervalId);
    };
  }, [useOnlineTiles]);

  const CenterMap: React.FC<CenterMapProps> = ({ arrets, lineDetails }) => {
    const map = useMap();
    
    useEffect(() => {
      if (lineDetails && Object.keys(lineDetails.stops).length > 0) {
        // Calculate the center of all stops in lineDetails
        const stops = Object.values(lineDetails.stops);
        const lats = stops.map(stop => parseFloat(stop.lat));
        const longs = stops.map(stop => parseFloat(stop.long));
        
        // Find the center point
        const centerLat = lats.reduce((a, b) => a + b, 0) / lats.length;
        const centerLong = longs.reduce((a, b) => a + b, 0) / longs.length;
        
        // Calculate the appropriate zoom level based on the spread of stops
        const minLat = Math.min(...lats);
        const maxLat = Math.max(...lats);
        const minLong = Math.min(...longs);
        const maxLong = Math.max(...longs);
        
        // Calculate the distance between the furthest points
        const latDiff = maxLat - minLat;
        const longDiff = maxLong - minLong;
        
        // Determine zoom level based on the spread (larger spread = lower zoom)
        // These values may need adjustment based on your specific needs
        let zoomLevel = 13;
        const maxSpread = Math.max(latDiff, longDiff);
        
        if (maxSpread > 0.1) zoomLevel = 11;
        if (maxSpread > 0.2) zoomLevel = 10;
        if (maxSpread > 0.5) zoomLevel = 10;
        
        // Use flyTo with the calculated center and zoom level
        map.flyTo([centerLat, centerLong], zoomLevel, {
          animate: true,
          duration: 1.5
        });
        
        return;
      }
      
      if (arrets && arrets.length > 0) {
        const center = Math.floor(arrets.length / 2);
        const latlng: LatLngExpression = [
          arrets[center].stop.coordonnees.latitude,
          arrets[center].stop.coordonnees.longitude,
        ];

        map.flyTo(latlng, 12);
      }
    }, [arrets, lineDetails, map]);

    return null;
  };

  // Générer une clé unique pour la polyline basée sur les arrêts
  const polyLineKey = arrets
    .map(
      (stop) =>
        stop.stop.coordonnees.latitude + stop.stop.coordonnees.longitude
    )
    .join('-');

  // Générer les connexions du graphe pour la ligne sélectionnée
  const getLineConnections = () => {
    if (!lineDetails?.graph) return [];

    const connections = [];
    const stopsMap = new Map(
      Object.entries(lineDetails.stops).map(([name, stop]) => [
        name,
        { lat: parseFloat(stop.lat), lng: parseFloat(stop.long) },
      ])
    );

    for (const [from, to] of lineDetails.graph) {
      const fromCoords = stopsMap.get(from);
      const toCoords = stopsMap.get(to);

      if (fromCoords && toCoords) {
        connections.push({
          from: fromCoords,
          to: toCoords,
          color: lineDetails.color,
        });
      }
    }

    return connections;
  };

  const lineConnections = lineDetails ? getLineConnections() : [];

  return (
    <div className="map-container w-full h-screen">
      <MapContainer
        center={center}
        zoom={zoom}
        scrollWheelZoom={true}
        zoomControl={false}
        style={{ height: '100%', width: '100%' }}
        className="z-0"
      >
        <MapResizeHandler />
        <MapSettingsUpdater useOnlineTiles={useOnlineTiles} />

        <ZoomControl position="topright" />
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url={
            useOnlineTiles
              ? 'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png'
              : '/api/tiles/{z}/{x}/{y}.png'
          }
        />

        {/* Pass both arrets and lineDetails to CenterMap */}
        <CenterMap arrets={arrets} lineDetails={lineDetails} />

        {/* Afficher les arrêts et les segments d'itinéraire */}
        {showRoute &&
          !lineDetails &&
          arrets.map((stop1, index) => {
            const stop2 = index + 1 < arrets.length ? arrets[index + 1] : null;
            const color = stop2?.ligne === "Marche à pied" ? "000000" : stop2?.color;

            return (
              <React.Fragment key={`route-segment-${index}`}>
                {defaultIcon && (
                  <Marker
                    key={`marker-${index}`}
                    position={[
                      stop1.stop.coordonnees.latitude,
                      stop1.stop.coordonnees.longitude,
                    ]}
                    icon={defaultIcon}
                  >
                    <Popup>
                      <div>
                        <h3>{stop1.stop.nomArret}</h3>
                      </div>
                    </Popup>
                  </Marker>
                )}
                {stop2 && (
                  <Polyline
                    key={`polyline-${polyLineKey}-${index}`}
                    positions={[
                      [
                        stop1.stop.coordonnees.latitude,
                        stop1.stop.coordonnees.longitude,
                      ],
                      [
                        stop2.stop.coordonnees.latitude,
                        stop2.stop.coordonnees.longitude,
                      ],
                    ]}
                    color={"#"+color}
                    weight={5}
                    dashArray= {stop2.ligne === "Marche à pied" ? "10, 10": ""}
                  />
                )}
              </React.Fragment>
            );
          })}

        {/* Afficher le graphe de la ligne sélectionnée */}
        {showRoute && lineDetails && (
          <>
            {/* Afficher les arrêts */}
            {Object.values(lineDetails.stops).map(
              (stop, index) =>
                defaultIcon && (
                  <Marker
                    key={`line-stop-${index}`}
                    position={[parseFloat(stop.lat), parseFloat(stop.long)]}
                    icon={defaultIcon}
                  >
                    <Popup>
                      <div>
                        <h3>{stop.name}</h3>
                      </div>
                    </Popup>
                  </Marker>
                )
            )}

            {/* Afficher les connexions du graphe */}
            {lineConnections.map((connection, index) => (
              <Polyline
                key={`line-connection-${index}`}
                positions={[
                  [connection.from.lat, connection.from.lng],
                  [connection.to.lat, connection.to.lng],
                ]}
                color={`#${connection.color}`}
                weight={5}
              />
            ))}
          </>
        )}

        <MapEvents
          markers={markers}
          setMarkers={setMarkers}
          handlePositionChange={handlePositionChange}
          handleDestinationChange={handleDestinationChange}
          disableMapClicks={disableMapClicks}
        />
        
      </MapContainer>
    </div>
  );
};

export default MapCard;
