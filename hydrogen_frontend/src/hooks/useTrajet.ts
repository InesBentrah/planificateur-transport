import { useState } from 'react';
import { StopRep } from '@/types/StopRep';
import { Etape } from '@/types/Etape';
import { LineColor } from '@/types/LineColor';
import { convertToEtape } from '@/utils/convertToEtape';

/**
 * Structure de la réponse attendue de l'API pour un itinéraire.
 */
interface DeroulementResponse {
  deroulement: Etape[];
  distance: number;
  duree: number;
}

/**
 * Hook personnalisé pour gérer la recherche et l'affichage d'itinéraires.
 * @param position - L'arrêt de départ initial.
 * @param destination - L'arrêt de destination initial.
 * @returns Un objet contenant l'état de chargement, les erreurs, les détails de l'itinéraire
 * (arrêts, distance, durée, lignes), ainsi que les fonctions pour chercher et réinitialiser l'itinéraire.
 */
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
    currentPosition: StopRep,
    currentDestination: StopRep,
    departureTime?: string,
    stationsToAvoid?: string[],
    linesToAvoid?: string[],
  ) => {
    try {
      setLoading(true);
      setError(null);

      // Données à envoyer dans la requête POST
      const postData = {
        startLat: currentPosition.latitude,
        startLon: currentPosition.longitude,
        endLat: currentDestination.latitude,
        endLon: currentDestination.longitude,
        departureTime: departureTime, // Peut être undefined
        stationsToAvoid: stationsToAvoid || [],
        linesToAvoid: linesToAvoid || [],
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
        const errorData = await response.json().catch(() => ({})); // Essayer de parser l'erreur JSON
        throw new Error(
          `Erreur HTTP: ${response.status} - ${
            errorData.message || response.statusText
          }`,
        );
      }

      // Récupération des données JSON
      const jsonData: DeroulementResponse = await response.json();
      if (jsonData.deroulement.length > 0) {
        if (jsonData.deroulement[0].stop.coordonnees === null) {
          jsonData.deroulement[0] = convertToEtape(
            currentPosition,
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
              currentDestination,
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
        if (!current.ligne || !current.color) return acc; // S'assurer que ligne et color existent
        const existeDeja = acc.some(
          (item) =>
            item.ligne === current.ligne && item.color === current.color,
        );
        if (!existeDeja)
          acc.push({ ligne: current.ligne, color: current.color });
        return acc;
      }, [] as LineColor[]);

      setLignesUtilisees(lignesSansDoublons);
    } catch (err) {
      setError(
        err instanceof Error
          ? err
          : new Error('Une erreur inconnue est survenue'),
      );
      // En cas d'erreur, réinitialiser les données de l'itinéraire peut être une bonne pratique
      setArrets([]);
      setDistanceTotale(0);
      setDureeEstimee(0);
      setLignesUtilisees([]);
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
