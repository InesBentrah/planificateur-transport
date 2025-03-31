import React, { useState } from "react";
import SearchCard from "../components/card/SearchCard";
import Map from '../components/Map';

const Home = () => {
  const [position, setPosition] = useState('');
  const [destination, setDestination] = useState('');

  const mapCenter: LatLngExpression = [48.86, 2.33];
  const locations: MapLocation[] = [
    {
      id: 1,
      position: [	48.858370, 2.294481],
      name: "Tour Eiffel",
      description: "Tour Eiffel"
    }
  ];

  return (
    <main className="container mx-auto">
      <SearchCard
        position={position}
        setPosition={setPosition}
        destination={destination}
        setDestination={setDestination}
      />

    <Map 
        center={mapCenter}
        zoom={9}
        locations={locations}
    />
    </main>
  );
};

export default Home;
