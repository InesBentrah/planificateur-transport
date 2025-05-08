import { useState, useEffect } from 'react';
import { Icon } from 'leaflet';

interface IconProps {
  iconUrl: string;
  iconSize?: [number, number];
  iconAnchor?: [number, number];
  shadowUrl?: string;
}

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