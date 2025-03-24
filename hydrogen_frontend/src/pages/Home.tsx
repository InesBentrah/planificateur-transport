import React, { useState } from "react";

const Home = () => {

    const [position, setPosition] = useState('');
    const [destination, setDestination] = useState('');

    return (
        <main className="container mx-auto p-6 mt-8">
            <div className="bg-white rounded-lg shadow-lg p-6 max-w-md mx-auto">

                <h1 className="text-xl font-mono text-gray-800 mb-6 text-center">Trouver le meilleur itinéraire.</h1>
                
                <div className="space-y-4">
                    <div>
                        <label htmlFor="position" className="block text-gray-700 mb-2 font-mono">Votre Position</label>
                        <input
                            id="position"
                            type="text"
                            value={position}
                            onChange={(e) => setPosition(e.target.value)}
                            placeholder="Entrer votre position actuelle"
                            className="w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-onhover"
                        />
                    </div>
                    
                    <div>
                        <label htmlFor="destination" className="block text-gray-700 mb-2 font-mono">Votre Destination</label>
                        <input
                            id="destination"
                            type="text"
                            value={destination}
                            onChange={(e) => setDestination(e.target.value)}
                            placeholder="Entrer votre destination"
                            className="w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-onhover"
                        />
                    </div>
                    
                    <button className="w-full bg-primary text-white py-2 px-4 rounded-md hover:bg-onhover transition duration-300 mt-4 font-mono">
                        Trouver l'itinéraire
                    </button>
                </div>
            </div>
        </main>
    );
};

export default Home;