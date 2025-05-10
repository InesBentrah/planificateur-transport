import { useState, useEffect } from 'react';
import { Icon } from 'leaflet';

/**
 * Interface pour les propriétés du hook useIcon.
 * @property iconUrl - URL de l'image de l'icône.
 * @property iconSize - Taille de l'icône [largeur, hauteur] (optionnel).
 * @property iconAnchor - Point d'ancrage de l'icône [x, y] (optionnel).
 * @property shadowUrl - URL de l'image de l'ombre de l'icône (optionnel).
 */
export interface IconProps { // Assurez-vous que IconProps est exporté
  iconUrl: string;
  iconSize?: [number, number];
  iconAnchor?: [number, number];
  shadowUrl?: string;
}

/**
 * Hook personnalisé pour créer et gérer une instance d'icône Leaflet.
 *
 * @param IconProps - Propriétés de l'icône à créer.
 * @returns Une instance `Icon` de Leaflet ou `null` initialement.
 */
export const useIcon = ({
  iconUrl,
  iconSize,
  iconAnchor,
  shadowUrl
} : IconProps): Icon | null => {
  const [icon, setIcon] = useState<Icon | null>(null);

  useEffect(() => {
    const DefaultIcon = new Icon({
      iconUrl: iconUrl,
      shadowUrl: shadowUrl,
      iconSize: iconSize,
      iconAnchor: iconAnchor,
    });

    setIcon(DefaultIcon);
  }, []);

  return icon;
};