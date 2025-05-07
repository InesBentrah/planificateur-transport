import React, { useState } from 'react';
import { useLocation, Routes, Route } from 'react-router-dom';

import { SidebarProvider, SidebarTrigger } from '@/components/ui/sidebar';
import { AppSidebar } from '@/components/app-sidebar';

import { AnimatePresence } from 'framer-motion';
import Home from './pages/Home';
import Info from './pages/Info';
import { StopRep } from '@/types/StopRep';

import useTrajet from './hooks/useTrajet';

function Layout() {
  const location = useLocation();

  const [position, setPosition] = useState<StopRep | null>(null);
  const [destination, setDestination] = useState<StopRep | null>(null);
  
  const {
    loading,
    error,
    arrets,
    distanceTotale,
    dureeEstimee,
    lignesUtilisees,
    fetchItineraire,
    resetItineraire
  } = useTrajet(
    position,
    destination
  );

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
    <SidebarProvider>
      <AppSidebar
        position={position}
        destination={destination}
        handlePositionChange={handlePositionChange}
        handleDestinationChange={handleDestinationChange}
        currentRoute={getCurrentRouteName()}
        onSearchItinerary={handleSearchItinerary}
        loading={loading}
        error={error}
        arrets={arrets}
        distanceTotale={distanceTotale}
        dureeEstimee={dureeEstimee}
        lignesUtilisees={lignesUtilisees}
      />
      <main className="flex flex-col w-full relative">
        <SidebarTrigger size="lg" className="absolute top-4 left-4 z-50" variant="outline" />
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
                />} 
            />
            <Route
              path="/lines"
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
            <Route path="/info" element={<Info />} />
          </Routes>
        </AnimatePresence>
      </main>
    </SidebarProvider>
  );
}

export default Layout;
