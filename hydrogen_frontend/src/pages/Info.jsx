import React, { useEffect, useState } from 'react';

const Info = () => {
    const [info, setInfo] = useState(null);

    useEffect(() => {
        fetch('/api/info')
            .then(response => response.json())
            .then(data => {
                setInfo(data)
                console.log(data)
            })
            .catch( e => {console.error(JSON.stringify(e))})
    }, []);

    return (
        <div className="w-full h-full flex flex-col items-center justify-center">
            { info ?
                (
                    <div>
                        <h1>{info?.name}</h1>
                        <p>{info?.description}</p>
                        <p>Version: {info?.version}</p>
                    </div>
                ) :
                (
                    <div>Loading...</div>
                )
            }
        </div>
    );
};

export default Info;
