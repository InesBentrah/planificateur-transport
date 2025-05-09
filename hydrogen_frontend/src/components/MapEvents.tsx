import React from "react";
import { useMapEvents, Marker, Popup } from "react-leaflet";
import { LatLngExpression } from "leaflet";
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';
import { StopRep } from "@/types/StopRep";
import { useIcon } from "@/hooks/useIcon";

interface MapEventsProps {
    markers: LatLngExpression[];
    setMarkers: React.Dispatch<React.SetStateAction<LatLngExpression[]>>;
    handlePositionChange: (value: StopRep | null) => void;
    handleDestinationChange: (value: StopRep | null) => void;
    disableMapClicks?: boolean; // New prop to disable map clicks
}

const MapEvents: React.FC<MapEventsProps> = ({ 
        markers, 
        setMarkers, 
        handlePositionChange, 
        handleDestinationChange,
        disableMapClicks = false // Default to false (clicks enabled)
    }) => {
    const defaultIcon = useIcon({
        iconUrl: icon,
        iconSize: [25, 41],
        iconAnchor: [12, 41],
        shadowUrl: iconShadow,
    });
    
    useMapEvents({
        click(e) {
            if (disableMapClicks) return;
            
            if (markers.length < 2) {
                const newMarker = [e.latlng.lat, e.latlng.lng] as LatLngExpression;
                setMarkers((prevMarkers) => [...prevMarkers, newMarker]); 
                if (markers.length === 0) {
                    handlePositionChange({
                        lname: "Position",
                        latitude: e.latlng.lat,
                        longitude: e.latlng.lng,
                        connections: [],
                    });
                } else {
                    handleDestinationChange({
                        lname: "Destination",
                        latitude: e.latlng.lat,
                        longitude: e.latlng.lng,
                        connections: [],
                    });
                }
            }
        },
    });

    return (
        <>
            {markers.map((marker, index) => (
                <Marker key={index} position={marker} icon={defaultIcon || undefined}>
                    <Popup>
                        <div>
                            <h3>{index === 0 ? "Position" : "Destination"}</h3>
                            <button
                                onClick={(e) => {
                                    e.stopPropagation();
                                    setMarkers((prevMarkers) => prevMarkers.filter((_, i) => i !== index));
                                    handlePositionChange(null);
                                    handleDestinationChange(null);
                                    setMarkers([]);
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

export default MapEvents;
