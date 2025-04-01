import React, { useState } from "react";
import SearchCardOnline from "../components/card/SearchCardOnline";
import Map from '../components/Map';
import { Link } from 'react-router-dom'


const Home = () => {
  const [position, setPosition] = useState('');
  const [destination, setDestination] = useState('');

  const mapCenter: LatLngExpression = [48.86, 2.33];
  const locations: MapLocation[] = [
    {
      id: 1,
      position: [48.858370, 2.294481],
      name: "Tour Eiffel",
      description: "Tour Eiffel"
    }
  ];

  return (
    <main className="container mx-auto flex">
        <div className="w-1/5 h-full me-3 rounded-2xl">  
            <SearchCardOnline
                position={position}
                setPosition={setPosition}
                destination={destination}
                setDestination={setDestination}
            />
        </div>

        <div className="w-4/5 h-full rounded-2xl z-0">  
            <Map 
                center={mapCenter}
                zoom={9}
                locations={locations}
            />
        </div>
    </main>
  );
};

export default Home;
