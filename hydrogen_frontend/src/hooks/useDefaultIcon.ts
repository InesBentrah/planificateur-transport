import { useState, useEffect } from 'react';
import { Icon } from 'leaflet';
import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';

/**
 * Hook personnalisé React qui fournit une instance de l'icône par défaut de Leaflet.
 * @returns Une instance de `L.Icon` représentant l'icône de marqueur par défaut,
 * ou `null` avant son initialisation.
 */
export const useDefaultIcon = () => {
  const [defaultIcon, setDefaultIcon] = useState<Icon | null>(null);

  useEffect(() => {
    const DefaultIcon = new Icon({
      iconUrl: icon,
      shadowUrl: iconShadow,
      iconSize: [25, 41],
      iconAnchor: [12, 41],
    });

    setDefaultIcon(DefaultIcon);
  }, []);

  return defaultIcon;
};
