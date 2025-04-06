import React, { useState } from 'react';
import { useLocation, Routes, Route } from 'react-router-dom';

import { SidebarProvider, SidebarTrigger } from '@/components/ui/sidebar';
import { AppSidebar } from '@/components/app-sidebar';

import { AnimatePresence } from 'framer-motion';
import Home from './pages/Home';
import Info from './pages/Info';
import { Stop } from '@/types/Stop';

function Layout() {
  const location = useLocation();

    const [position, setPosition] = useState<Stop | null>(null);
    const [destination, setDestination] = useState<Stop | null>(null);
  
    const handlePositionChange = (value: Stop | null) => {
      setPosition(value);
    };
  
    const handleDestinationChange = (value: Stop | null) => {
      setDestination(value);
    };

  return (
    <SidebarProvider>
      <AppSidebar
        position={position}
        destination={destination}
        handlePositionChange={handlePositionChange}
        handleDestinationChange={handleDestinationChange}
        currentRoute={location.pathname}
      />
      <main className="flex flex-col w-full relative">
        <SidebarTrigger size="lg" className="absolute top-4 left-4 z-50" variant="outline" />
        <AnimatePresence mode="wait" initial={false}>
          <Routes location={location} key={location.pathname}>
            <Route path="/" element={<Home />} />
            <Route path="/info" element={<Info />} />
          </Routes>
        </AnimatePresence>
      </main>
    </SidebarProvider>
  );
}

export default Layout