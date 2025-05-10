import React, { useState } from 'react';
import { useLocation, Routes, Route } from 'react-router-dom';

import { SidebarProvider, SidebarTrigger } from '@/components/ui/sidebar';
import { AppSidebar } from '@/components/app-sidebar';

import { AnimatePresence } from 'framer-motion';
import Home from './pages/Home';
import Info from './pages/Info';

import { StopRep } from '@/types/StopRep';

import useTrajet from './hooks/useTrajet';
import useLines from './hooks/useLines';
import { ThemeProvider } from './components/theme-provider';
import { ModeToggle } from './components/mode-toggle';

/**
 * Composant principal de la mise en page de l'application.
 * Gère l'état global lié à la recherche d'itinéraire, à l'affichage des lignes
 * et à la navigation entre les pages.
 *
 * @returns Le composant `Layout` avec la barre latérale, le contenu principal et les routes.
 */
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

  /**
   * Met à jour la position de départ et réinitialise l'itinéraire
   * si la position ou la destination est nulle.
   * @param value - La nouvelle position de départ ou `null`.
   */
  const handlePositionChange = (value: StopRep | null) => {
    setPosition(value);
    if (value === null || destination === null) {
      resetItineraire();
    }
  };

  /**
   * Met à jour la destination et réinitialise l'itinéraire
   * si la destination ou la position est nulle.
   * @param value - La nouvelle destination ou `null`.
   */
  const handleDestinationChange = (value: StopRep | null) => {
    setDestination(value);
    if (value === null || position === null) {
      resetItineraire();
    }
  };

  /**
   * Lance la recherche d'itinéraire si une position et une destination sont définies.
   * @param departureTime - Heure de départ optionnelle.
   * @param stationsToAvoid - Liste optionnelle des identifiants des stations à éviter.
   * @param linesToAvoid - Liste optionnelle des identifiants des lignes à éviter.
   */
  const handleSearchItinerary = (
    departureTime?: string,
    stationsToAvoid?: string[],
    linesToAvoid?: string[],
  ) => {
    if (position && destination) {
      fetchItineraire(
        position,
        destination,
        departureTime,
        stationsToAvoid,
        linesToAvoid,
      );
    }
  };

  /**
   * Récupère les détails d'une ligne sélectionnée.
   * Réinitialise d'abord la ligne précédemment sélectionnée.
   * @param lineId - L'identifiant de la ligne à charger.
   */
  const handleLineSelect = (lineId: string) => {
    resetSelectedLine();
    fetchLineDetails(lineId);
  };

  /**
   * Détermine le nom de la route actuelle en fonction du chemin de l'URL.
   * @returns Le nom de la route actuelle.
   */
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

  return (
    <ThemeProvider>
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
          resetItineraire={resetItineraire}
          onLineSelect={handleLineSelect}
        />
        <main className="flex flex-col w-full relative">
          <SidebarTrigger
            size="lg"
            className="absolute top-4 left-4 z-50"
            variant="outline"
          />
          <div className="absolute top-4 right-12 z-50">
            <ModeToggle />
          </div>
          <AnimatePresence mode="wait" initial={false}>
            <Routes location={location} key={location.pathname}>
              <Route
                path="/"
                element={
                  <Home
                    arrets={arrets}
                    setPosition={handlePositionChange}
                    setDestination={handleDestinationChange}
                    disableMapClicks={false}
                  />
                }
              />
              <Route
                path="/lines"
                element={
                  <Home
                    arrets={arrets}
                    setPosition={handlePositionChange}
                    setDestination={handleDestinationChange}
                    lineDetails={lineDetails}
                    disableMapClicks={true}
                  />
                }
              />
              <Route path="/info" element={<Info />} />
            </Routes>
          </AnimatePresence>
        </main>
      </SidebarProvider>
    </ThemeProvider>
  );
}

export default Layout;
