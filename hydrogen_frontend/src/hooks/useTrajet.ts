import { useState } from 'react';
import { StopRep } from '@/types/StopRep';
import { Etape } from '@/types/Etape';
import { LineColor } from '@/types/LineColor';
import { convertToEtape } from '@/utils/convertToEtape';

interface DeroulementResponse {
  deroulement: Etape[];
  distance: number;
  duree: number;
}

// Hook personnalisé
const useTrajet = (position: StopRep | null, destination: StopRep | null) => {
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<Error | null>(null);

  // Données calculées
  const [arrets, setArrets] = useState<Etape[]>([]);
  const [distanceTotale, setDistanceTotale] = useState<number>(0);
  const [dureeEstimee, setDureeEstimee] = useState<number>(0);
  const [lignesUtilisees, setLignesUtilisees] = useState<LineColor[]>([]);

  // Fonction pour récupérer l'itinéraire
  const fetchItineraire = async (
    position: StopRep,
    destination: StopRep,
    departureTime?: string, // Format HH:mm
    stationsToAvoid?: string[],
    linesToAvoid?: string[]
  ) => {
    try {
      setLoading(true);

      // Données à envoyer dans la requête POST
      const postData = {
        startLat: position.latitude,
        startLon: position.longitude,
        endLat: destination.latitude,
        endLon: destination.longitude,
        departureTime: departureTime, // Peut être undefined
        stationsToAvoid: stationsToAvoid || [],
        linesToAvoid: linesToAvoid || []
      };

      // URL de l'API
      const url = '/api/itineraries';

      // Requête POST
      const response = await fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(postData),
      });

      // Vérification de la réponse
      if (!response.ok) {
        throw new Error(`Erreur HTTP: ${response.status}`);
      }

      // Récupération des données JSON
      const jsonData: DeroulementResponse = await response.json();
      if (jsonData.deroulement.length > 0) {
        if (jsonData.deroulement[0].stop.coordonnees === null) {
          jsonData.deroulement[0] = convertToEtape(
            position,
            'Marche à pied',
            'C1D95C',
            jsonData.deroulement[0].time,
          );
        }
        if (
          jsonData.deroulement[jsonData.deroulement.length - 1].stop
            .coordonnees === null
        ) {
          jsonData.deroulement[jsonData.deroulement.length - 1] =
            convertToEtape(
              destination,
              'Marche à pied',
              'C1D95C',
              jsonData.deroulement[jsonData.deroulement.length - 1].time,
            );
        }
      }
      setArrets(jsonData.deroulement);

      // Calcul de la distance
      setDistanceTotale(jsonData.distance);

      // Durée estimée
      setDureeEstimee(jsonData.duree);

      // Extraction des lignes utilisées avec leur couleur (sans doublons et sans valeurs null)
      const lignesSansDoublons = jsonData.deroulement.reduce((acc, current) => {
        if (!current.ligne) return acc;
        const existeDeja = acc.some(
          (item) =>
            item.ligne === current.ligne && item.color === current.color,
        );
        if (!existeDeja)
          acc.push({ ligne: current.ligne, color: current.color });
        return acc;
      }, [] as { ligne: string | null; color: string | null }[]);

      setLignesUtilisees(lignesSansDoublons);
    } catch (err) {
      setError(
        err instanceof Error
          ? err
          : new Error('Une erreur inconnue est survenue'),
      );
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
    resetItineraire,
    position,
    destination,
  };
};

export default useTrajet;
