import { useState } from 'react';
import { Stop } from '@/types/Stop';

interface Coordonnees {
  latitude: number;
  longitude: number;
}

interface ApiStop {
  nomArret: string;
  coordonnees: Coordonnees;
}

interface Etape {
  stop: ApiStop;
  ligne: string | null;
}

interface DeroulementResponse {
  deroulement: Etape[];
  distance: number;
  duree: number;
}

// Hook personnalisé
const useTrajet = () => {
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<Error | null>(null);

  // Données calculées
  const [arrets, setArrets] = useState<Stop[]>([]);
  const [distanceTotale, setDistanceTotale] = useState<number>(0);
  const [dureeEstimee, setDureeEstimee] = useState<number>(0);
  const [lignesUtilisees, setLignesUtilisees] = useState<string[]>([]);

  // Fonction pour convertir les arrêts API en objets Stop compatibles avec vos composants
  const convertToStop = (apiStop: ApiStop): Stop => {
    return {
      lname: apiStop.nomArret,
      latitude: apiStop.coordonnees.latitude,
      longitude: apiStop.coordonnees.longitude,
    };
  };
  // Fonction pour récupérer l'itinéraire
  const fetchItineraire = async (position: Stop, destination: Stop) => {
    try {
      setLoading(true);
      
      // Construire l'URL avec les paramètres de position et destination
      // const url = `/api/itineraire?fromLat=${position.latitude}&fromLng=${position.longitude}&toLat=${destination.latitude}&toLng=${destination.longitude}`;
      
      // Pour les tests, on peut simuler une réponse
      // Dans un environnement de production, décommentez le code ci-dessous
      /*
      const response = await fetch(url);
      
      if (!response.ok) {
        throw new Error(`Erreur HTTP: ${response.status}`);
      }
      
      const jsonData: DeroulementResponse = await response.json();
      */
      
      // Simulation de réponse pour les tests
      const jsonData: DeroulementResponse = {
        deroulement: [
          {
            stop: {
              nomArret: position.lname,
              coordonnees: {
                latitude: position.latitude,
                longitude: position.longitude
              }
            },
            ligne: "2111"
          },
          {
            stop: {
              nomArret: "Les Ouches",
              coordonnees: {
                latitude: position.latitude + 0.01,
                longitude: position.longitude + 0.01
              }
            },
            ligne: "2102"
          },
          {
            stop: {
              nomArret: "Les Ouches 2",
              coordonnees: {
                latitude: position.latitude + 0.01,
                longitude: position.longitude + 0.01
              }
            },
            ligne: "2102"
          },
          {
            stop: {
              nomArret: destination.lname,
              coordonnees: {
                latitude: destination.latitude,
                longitude: destination.longitude
              }
            },
            ligne: null
          }
        ],
        distance: 12,
        duree: 10
      };
            
      // Convertir les arrêts API en objets Stop
      const convertedStops = jsonData.deroulement.map(etape => convertToStop(etape.stop));
      setArrets(convertedStops);
      
      // Calcul de la distance
      setDistanceTotale(jsonData.distance);
      
      // Durée estimée
      setDureeEstimee(jsonData.duree);
      
      // Extraction des lignes utilisées (sans doublons et sans valeurs null)
      const lignes = jsonData.deroulement
        .map(etape => etape.ligne)
        .filter((ligne): ligne is string => ligne !== null);
      setLignesUtilisees([...new Set(lignes)]);
      
    } catch (err) {
      setError(err instanceof Error ? err : new Error('Une erreur inconnue est survenue'));
    } finally {
      setLoading(false);
    }
  };

  // Fonction pour réinitialiser les données
  const resetItineraire = () => {
    setArrets([]);
    setDistanceTotale(0);
    setDureeEstimee(0);
    setLignesUtilisees([]);
    setError(null);
  };

  return {
    loading,
    error,
    arrets,
    distanceTotale,
    dureeEstimee,
    lignesUtilisees,
    fetchItineraire,
    resetItineraire
  };
};

export default useTrajet;
