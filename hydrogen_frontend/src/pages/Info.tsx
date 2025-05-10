import React, { useEffect, useState } from 'react';

interface InfoData {
  name: string;
  description: string;
  version: string;
}

/**
 * Affiche des informations (nom, description, version) récupérées depuis `/api/info`.
 *
 * @returns Le composant Info ou un message de chargement.
 */
const Info = () => {
  const [info, setInfo] = useState<InfoData | null>(null);

  useEffect(() => {
    fetch('/api/info')
      .then((response) => response.json())
      .then((data) => setInfo(data))
      .catch((error) =>
        console.error('Erreur lors de la récupération des infos :', error),
      );
  }, []);

  if (!info) {
    return <div>Loading...</div>;
  }

  return (
    <div className="flex justify-center items-center w-full h-full">
      <h1>{info.name}</h1>
      <p>{info.description}</p>
      <p>Version: {info.version}</p>
    </div>
  );
};

export default Info;
