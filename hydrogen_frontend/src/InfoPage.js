import React, { useEffect, useState } from 'react';
import axios from 'axios';

const InfoPage = () => {
    const [info, setInfo] = useState(null);

    useEffect(() => {
        // Ici, on utilise bien la route /api/info pour récupérer les informations, et non /info
        axios.get('/api/info')
            .then(response => setInfo(response.data))
            .catch(error => console.error('Erreur lors de la récupération des infos :', error));
    }, []);

    if (!info) {
        return <div>Loading...</div>;
    }

    return (
        <div>
            <h1>{info.name}</h1>
            <p>{info.description}</p>
            <p>Version: {info.version}</p>
        </div>
    );
};

export default InfoPage;