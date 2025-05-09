import { useState, useEffect } from 'react';

export interface LineBasicInfo {
  color: string;
  name: string;
}

export interface LinesGroupedByType {
  Rail?: Record<string, LineBasicInfo>;
  Subway?: Record<string, LineBasicInfo>;
  Bus?: Record<string, LineBasicInfo>;
  Funicular?: Record<string, LineBasicInfo>;
  Tram?: Record<string, LineBasicInfo>;
  [key: string]: Record<string, LineBasicInfo> | undefined;
}

export interface Stop {
  name: string;
  lat: string;
  long: string;
}

export interface LineDetails {
  name: string;
  color: string;
  type: string;
  stops: Record<string, Stop>;
  graph: string[][];
}

export default function useLines() {
  const [lines, setLines] = useState<LinesGroupedByType>({});
  const [selectedLine, setSelectedLine] = useState<string | null>(null);
  const [lineDetails, setLineDetails] = useState<LineDetails | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  // Fonction pour récupérer toutes les lignes
  const fetchLines = async () => {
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
    try {
      setLoading(true);
      const response = await fetch(`/api/lines/${lineId}`);
      if (!response.ok) {
        throw new Error(
          'Erreur lors de la récupération des détails de la ligne',
        );
      }
      const data = await response.json();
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
