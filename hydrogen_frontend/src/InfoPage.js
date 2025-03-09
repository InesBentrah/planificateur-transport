import React, { useEffect, useState } from 'react';

const InfoPage = () => {
    const [info, setInfo] = useState(null);

    useEffect(() => {
        fetch('/info')
            .then(response => response.json())
            .then(data => setInfo(data));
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