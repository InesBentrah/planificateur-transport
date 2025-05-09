import React, { useState } from 'react';
import { useLocation, Routes, Route } from 'react-router-dom';

import { SidebarProvider, SidebarTrigger } from '@/components/ui/sidebar';
import { AppSidebar } from '@/components/app-sidebar';

import { AnimatePresence } from 'framer-motion';
import Home from './pages/Home';
import Info from './pages/Info';

import { StopRep } from '@/types/StopRep';
import { Etape } from '@/types/Etape';

import useTrajet from './hooks/useTrajet';
import useLines from './hooks/useLines';

function Layout() {
  const location = useLocation();

  const [position, setPosition] = useState<StopRep | null>(null);
  const [destination, setDestination] = useState<StopRep | null>(null);

  const {
    loading: trajetLoading,
    error: trajetError,
    arrets,
    distanceTotale,
    dureeEstimee,
    lignesUtilisees,
    fetchItineraire,
    resetItineraire,
  } = useTrajet(position, destination);

  const {
    lines,
    selectedLine,
    lineDetails,
    loading: linesLoading,
    error: linesError,
    fetchLineDetails,
    resetSelectedLine,
  } = useLines();

  const handlePositionChange = (value: StopRep | null) => {
    setPosition(value);
    if (value === null || destination === null) {
      resetItineraire();
    }
  };

  const handleDestinationChange = (value: StopRep | null) => {
    setDestination(value);
    if (value === null || position === null) {
      resetItineraire();
    }
  };

  const handleSearchItinerary = () => {
    if (position && destination) {
      fetchItineraire(position, destination);
    }
  };

  const handleLineSelect = (lineId: string) => {
    resetSelectedLine();
    fetchLineDetails(lineId);
  };

  // Déterminer le nom de la route actuelle pour l'affichage
  const getCurrentRouteName = () => {
    switch (location.pathname) {
      case '/':
        return 'Accueil';
      case '/info':
        return 'Info';
      case '/lines':
        return 'Lignes';
      default:
        return 'Accueil';
    }
  };

  // Convertir les données de lineDetails en format compatible avec MapCard
  const getLineStopsForMap = () => {
    if (!lineDetails) return [];

    // Créer un tableau d'étapes à partir des arrêts de la ligne
    const lineStops: Etape[] = Object.values(lineDetails.stops).map(
      (stop, index) => ({
        stop: {
          nomArret: stop.name,
          coordonnees: {
            latitude: parseFloat(stop.lat),
            longitude: parseFloat(stop.long),
          },
        },
        ligne: lineDetails.name,
        color: lineDetails.color,
        index,
      }),
    );

    // Réorganiser les arrêts selon le graphe pour respecter l'ordre de la ligne
    const orderedStops: Etape[] = [];
    if (lineDetails.graph && lineDetails.graph.length > 0) {
      // Créer un graphe à partir des connexions
      const connections = new Map();
      lineDetails.graph.forEach(([from, to]) => {
        if (!connections.has(from)) {
          connections.set(from, []);
        }
        connections.get(from).push(to);
      });

      // Trouver un point de départ (un arrêt qui n'est pas une destination)
      const allDestinations = new Set(lineDetails.graph.map(([, to]) => to));
      const startingPoints = Object.keys(lineDetails.stops).filter(
        (stopName) =>
          !allDestinations.has(stopName) && connections.has(stopName),
      );

      if (startingPoints.length > 0) {
        // Parcourir le graphe à partir du premier point de départ
        const visited = new Set();
        const traverseGraph = (stopName: string) => {
          if (visited.has(stopName)) return;
          visited.add(stopName);

          const stop = lineStops.find((s) => s.stop.nomArret === stopName);
          if (stop) orderedStops.push(stop);

          const nextStops = connections.get(stopName) || [];
          nextStops.forEach(traverseGraph);
        };

        traverseGraph(startingPoints[0]);
      }
    }
    return orderedStops.length > 0 ? orderedStops : lineStops;
  };

  return (
    <SidebarProvider>
      <AppSidebar
        position={position}
        destination={destination}
        handlePositionChange={handlePositionChange}
        handleDestinationChange={handleDestinationChange}
        currentRoute={getCurrentRouteName()}
        onSearchItinerary={handleSearchItinerary}
        loading={trajetLoading}
        error={trajetError}
        arrets={arrets}
        distanceTotale={distanceTotale}
        dureeEstimee={dureeEstimee}
        lignesUtilisees={lignesUtilisees}
        lines={lines}
        selectedLine={selectedLine}
        linesLoading={linesLoading}
        linesError={linesError}
        lineDetails={lineDetails}
        resetSelectedLine={resetSelectedLine}
        onLineSelect={handleLineSelect}
      />
      <main className="flex flex-col w-full relative">
        <SidebarTrigger
          size="lg"
          className="absolute top-4 left-4 z-50"
          variant="outline"
        />
        <AnimatePresence mode="wait" initial={false}>
          <Routes location={location} key={location.pathname}>
            <Route
              path="/"
              element={
                <Home
                  arrets={arrets}
                  position={position}
                  destination={destination}
                  setPosition={handlePositionChange}
                  setDestination={handleDestinationChange}
                />
              }
            />
            <Route
              path="/lines"
              element={
                <Home
                  arrets={
                    location.pathname === '/lines' && lineDetails
                      ? getLineStopsForMap()
                      : arrets
                  }
                  position={position}
                  destination={destination}
                  setPosition={handlePositionChange}
                  setDestination={handleDestinationChange}
                  lineDetails={lineDetails}
                />
              }
            />
            <Route path="/info" element={<Info />} />
          </Routes>
        </AnimatePresence>
      </main>
    </SidebarProvider>
  );
}

export default Layout;
