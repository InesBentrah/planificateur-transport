import { useState, useEffect } from 'react';

/**
 * Informations de base sur une ligne de transport.
 */
export interface LineBasicInfo {
  color: string;
  name: string;
}

/**
 * Lignes de transport groupées par type (Rail, Métro, Bus, etc.).
 */
export interface LinesGroupedByType {
  Rail?: Record<string, LineBasicInfo>;
  Subway?: Record<string, LineBasicInfo>;
  Bus?: Record<string, LineBasicInfo>;
  Funicular?: Record<string, LineBasicInfo>;
  Tram?: Record<string, LineBasicInfo>;
  [key: string]: Record<string, LineBasicInfo> | undefined;
}

/**
 * Représente un arrêt avec son nom et ses coordonnées.
 */
export interface Stop {
  name: string;
  lat: string;
  long: string;
}

/**
 * Détails complets d'une ligne de transport, incluant ses arrêts et son tracé.
 */
export interface LineDetails {
  name: string;
  color: string;
  type: string;
  stops: Record<string, Stop>;
  graph: string[][];
}

/**
 * Hook personnalisé pour gérer la récupération et l'état des lignes de transport
 * et des détails d'une ligne sélectionnée.
 * Il gère le chargement, les erreurs et la mise en cache des détails de ligne.
 * @returns Un objet contenant les lignes, la ligne sélectionnée, les détails de la ligne,
 * l'état de chargement, les erreurs éventuelles, et les fonctions pour interagir avec les données.
 */
export default function useLines() {
  const [lines, setLines] = useState<LinesGroupedByType>({});
  const [selectedLine, setSelectedLine] = useState<string | null>(null);
  const [lineDetails, setLineDetails] = useState<LineDetails | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [lineDetailsCache, setLineDetailsCache] = useState<
    Record<string, LineDetails>
  >({});

  // Fonction pour récupérer toutes les lignes
  const fetchLines = async () => {
    // Si nous avons déjà des lignes, ne pas refetch
    if (Object.keys(lines).length > 0) return;

    setLoading(true);
    try {
      const response = await fetch('/api/lines');
      if (!response.ok) {
        throw new Error('Erreur lors de la récupération des lignes');
      }
      const data = await response.json();
      setLines(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Une erreur est survenue');
    } finally {
      setLoading(false);
    }
  };

  // Fonction pour récupérer les détails d'une ligne
  const fetchLineDetails = async (lineId: string) => {
    // Vérifier si les détails sont déjà en cache
    if (lineDetailsCache[lineId]) {
      setLineDetails(lineDetailsCache[lineId]);
      setSelectedLine(lineId);
      return;
    }

    try {
      setLoading(true);
      const response = await fetch(`/api/lines/${lineId}`);
      if (!response.ok) {
        throw new Error(
          'Erreur lors de la récupération des détails de la ligne',
        );
      }
      const data = await response.json();

      // Mettre à jour le cache
      setLineDetailsCache((prev) => ({
        ...prev,
        [lineId]: data,
      }));

      setLineDetails(data);
      setSelectedLine(lineId);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Une erreur est survenue');
    } finally {
      setLoading(false);
    }
  };

  // Réinitialiser la ligne sélectionnée
  const resetSelectedLine = () => {
    setSelectedLine(null);
    setLineDetails(null);
  };

  // Charger les lignes au montage du composant
  useEffect(() => {
    fetchLines();
  }, []);

  return {
    lines,
    selectedLine,
    lineDetails,
    loading,
    error,
    fetchLines,
    fetchLineDetails,
    resetSelectedLine,
  };
}
