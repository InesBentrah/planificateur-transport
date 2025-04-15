import React from 'react';
import { useNavigate } from 'react-router-dom';

import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarGroupContent,
  SidebarGroupLabel,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
} from '@/components/ui/sidebar';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';

import SearchCard from '@/components/card/SearchCard';
import IntineraryCard from './card/ItineraryCard';
import { ChevronUp } from 'lucide-react';
import { StopRep } from '@/types/StopRep';
import { Etape } from '@/types/Etape';
import { LineColor } from '@/types/LineColor';

type Props = Readonly<{
  position: StopRep | null;
  destination: StopRep | null;
  handlePositionChange: (value: StopRep | null) => void;
  handleDestinationChange: (value: StopRep | null) => void;
  currentRoute: string;
  onSearchItinerary: () => void;
  loading: boolean;
  error: Error | null;
  arrets: Etape[];
  distanceTotale: number;
  dureeEstimee: number;
  lignesUtilisees: LineColor[];
}>;

export function AppSidebar({
  position,
  destination,
  handlePositionChange,
  handleDestinationChange,
  currentRoute,
  onSearchItinerary,
  loading,
  error,
  arrets,
  distanceTotale,
  dureeEstimee,
  lignesUtilisees,
}: Props) {
  const navigate = useNavigate();

  return (
    <Sidebar>
      <SidebarContent>
        <SidebarGroup>
          <SidebarGroupLabel>Chercher un itinéraire</SidebarGroupLabel>
          <SidebarGroupContent>
            <SearchCard
              position={position}
              destination={destination}
              onPositionChange={handlePositionChange}
              onDestinationChange={handleDestinationChange}
              onSearchItinerary={onSearchItinerary}
              loading={loading}
            />
          </SidebarGroupContent>
          <SidebarGroupLabel>Itinéraire</SidebarGroupLabel>
          <SidebarGroupContent>
            <IntineraryCard
              loading={loading}
              error={error}
              arrets={arrets}
              distanceTotale={distanceTotale}
              dureeEstimee={dureeEstimee}
              lignesUtilisees={lignesUtilisees}
            />
          </SidebarGroupContent>
        </SidebarGroup>
      </SidebarContent>
      <SidebarFooter>
        <SidebarMenu>
          <SidebarMenuItem>
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <SidebarMenuButton>
                  {currentRoute}
                  <ChevronUp className="ml-auto" />
                </SidebarMenuButton>
              </DropdownMenuTrigger>
              <DropdownMenuContent
                side="top"
                className="w-[--radix-popper-anchor-width]"
              >
                <DropdownMenuItem onClick={() => navigate('/')}>
                  <span>Accueil</span>
                </DropdownMenuItem>
                <DropdownMenuItem onClick={() => navigate('/info')}>
                  <span>Info</span>
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </SidebarMenuItem>
        </SidebarMenu>
      </SidebarFooter>
    </Sidebar>
  );
}
