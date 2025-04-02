import React from 'react';
import SearchCard from '../components/card/SearchCard';
import { Link } from 'react-router-dom';

const Home = () => {
  return (
    <main className="container mx-auto">
      <div className="flex justify-center mb-3">
        <span className="text-white rounded-2xl underline">
          <Link className="m-3" to="/online">
            Cliquez ici si vous êtes connecté à internet
          </Link>
        </span>
      </div>
      <SearchCard />
    </main>
  );
};

export default Home;
