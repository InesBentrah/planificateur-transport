import { useState } from 'react';
import { StopRep } from '@/types/StopRep';
import { Etape } from '@/types/Etape';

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
  const [arrets, setArrets] = useState<Etape[]>([]);
  const [distanceTotale, setDistanceTotale] = useState<number>(0);
  const [dureeEstimee, setDureeEstimee] = useState<number>(0);
  const [lignesUtilisees, setLignesUtilisees] = useState<string[]>([]);

  // Fonction pour récupérer l'itinéraire
  const fetchItineraire = async (position: StopRep, destination: StopRep) => {
    try {
      setLoading(true);

      // Fausses données pour le développement
      // const postData = {
      //   startLat: 49.033283246923645,
      //   startLon: 2.634610246629475,
      //   endLat: 49.04813753798484,
      //   endLon: 2.5063301963915667,
      // };
  
      // Données à envoyer dans la requête POST
      const postData = {
        startLat: position.latitude,
        startLon: position.longitude,
        endLat: destination.latitude,
        endLon: destination.longitude,
      };
  
      // URL de l'API
      const url = '/api/itineraries';
  
      // Requête POST
      const response = await fetch(url, {
        method: 'POST', // Type de requête
        headers: {
          'Content-Type': 'application/json', // Indique que le corps est en JSON
        },
        body: JSON.stringify(postData), // Convertit les données en JSON
      });
  
      // Vérification de la réponse
      if (!response.ok) {
        throw new Error(`Erreur HTTP: ${response.status}`);
      }
  
      // Récupération des données JSON
      const jsonData: DeroulementResponse = await response.json();
  
      setArrets(jsonData.deroulement);
  
      // Calcul de la distance
      setDistanceTotale(jsonData.distance);
  
      // Durée estimée
      setDureeEstimee(jsonData.duree);
  
      // Extraction des lignes utilisées (sans doublons et sans valeurs null)
      const lignes = jsonData.deroulement
        .map((etape) => etape.ligne)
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
