import React, { useEffect } from 'react';
import L from 'leaflet';
import 'leaflet-routing-machine';
import 'leaflet-routing-machine/dist/leaflet-routing-machine.css';
import { useMap } from 'react-leaflet';

interface RoutingMachineProps {
  start: L.LatLngExpression;
  end: L.LatLngExpression;
  LineColor: string | null;
}

const RoutingMachine: React.FC<RoutingMachineProps> = ({ start, end, LineColor}) => {
  const map = useMap();

  useEffect(() => {
    if (!map) return;

    // @ts-expect-error: L.Routing.control is not recognized by TypeScript but is valid
    const routingControl = L.Routing.control({
      waypoints: [
        L.latLng(start),
        L.latLng(end)
      ],
      routeWhileDragging: true,
      showAlternatives: true,
      fitSelectedRoutes: true,
      show: false,
      addWaypoints: false,
      draggableWaypoints: false,
      lineOptions: {
        styles: [{ color: LineColor, weight: 4 }]
      },
      createMarker: function() { return null; }
    }).addTo(map);

    return () => {
      map.removeControl(routingControl);
    };
  }, [map, start, end]);

  return null;
};

export default RoutingMachine;