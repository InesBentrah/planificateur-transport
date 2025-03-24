import React, { useState } from "react";
import SearchCard from "../components/card/SearchCard";

const Home = () => {
  const [position, setPosition] = useState('');
  const [destination, setDestination] = useState('');

  return (
    <main className="container mx-auto">
      <SearchCard
        position={position}
        setPosition={setPosition}
        destination={destination}
        setDestination={setDestination}
      />
    </main>
  );
};

export default Home;
