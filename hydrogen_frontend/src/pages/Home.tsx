import React from 'react';

import MapCard from '../components/card/MapCard';

import { LatLngExpression } from 'leaflet';
import { Etape } from '@/types/Etape';
import { StopRep } from '@/types/StopRep';
import { LineDetails } from '@/hooks/useLines';

type Props = {
  arrets: Etape[];
  setPosition: (value: StopRep | null) => void;
  setDestination: (value: StopRep | null) => void;
  lineDetails?: LineDetails | null;
  disableMapClicks?: boolean;
};

/**
 * Composant principal de la page d'accueil.
 * Affiche une carte interactive avec les arrêts et potentiellement une ligne de transport.
 *
 * @param arrets - Liste des étapes (arrêts) à afficher sur la carte.
 * @param setPosition - Fonction pour définir l'arrêt de départ sélectionné.
 * @param setDestination - Fonction pour définir l'arrêt de destination sélectionné.
 * @param lineDetails - Détails de la ligne à afficher sur la carte (optionnel).
 * @param disableMapClicks - Booléen pour désactiver les clics sur la carte (par défaut `false`).
 * @returns Le composant de la page d'accueil.
 */
const Home = ({
  arrets,
  setPosition,
  setDestination,
  lineDetails,
  disableMapClicks = false,
}: Props) => {
  const mapCenter: LatLngExpression = [48.86, 2.33];

  return (
    <div className="w-full h-full">
      <MapCard
        center={mapCenter}
        zoom={14}
        showRoute={true}
        arrets={arrets}
        handlePositionChange={setPosition}
        handleDestinationChange={setDestination}
        lineDetails={lineDetails}
        disableMapClicks={disableMapClicks}
      />
    </div>
  );
};

export default Home;
