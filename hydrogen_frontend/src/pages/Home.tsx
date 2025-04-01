import React, { useState } from "react";
import SearchCard from "../components/card/SearchCard";
import { Link } from 'react-router-dom'


const Home = () => {
  const [position, setPosition] = useState('');
  const [destination, setDestination] = useState('');


  return (
    <main className="container mx-auto">
      <div className="flex justify-center mb-3">
        <span className="text-white bg-red-400 rounded-2xl">
          <Link className="m-3" to='/online'>Cliquez ici si vous êtes connecté à internet</Link>
        </span>
      </div>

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
