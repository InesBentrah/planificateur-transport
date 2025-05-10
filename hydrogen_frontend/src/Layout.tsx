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

  const handleSearchItinerary = (departureTime?: string, stationsToAvoid?: string[], linesToAvoid?: string[]) => {
    if (position && destination) {
      fetchItineraire(position, destination, departureTime, stationsToAvoid, linesToAvoid);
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
