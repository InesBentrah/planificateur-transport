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
import ItineraryCard from './card/ItineraryCard';
import LinesCard from './card/LinesCard';
import { ChevronUp } from 'lucide-react';
import { StopRep } from '@/types/StopRep';
import { Etape } from '@/types/Etape';
import { LineColor } from '@/types/LineColor';
import { LinesGroupedByType, LineDetails } from '@/hooks/useLines';
import LineCardDetailed from './card/LineCardDetailed';

type Props = Readonly<{
  position: StopRep | null;
  destination: StopRep | null;
  handlePositionChange: (value: StopRep | null) => void;
  handleDestinationChange: (value: StopRep | null) => void;
  currentRoute: string;
  onSearchItinerary: (
    departureTime?: string,
  ) => void;
  loading: boolean;
  error: Error | null;
  arrets: Etape[];
  distanceTotale: number;
  dureeEstimee: number;
  lignesUtilisees: LineColor[];
  lines: LinesGroupedByType;
  selectedLine: string | null;
  linesLoading: boolean;
  linesError: string | null;
  lineDetails: LineDetails | null;
  resetSelectedLine: () => void;
  resetItineraire: () => void;
  onLineSelect: (lineId: string, color: string) => void;
}>;

/**
 * Composant représentant la barre latérale principale de l'application.
 * Il affiche soit la recherche d'itinéraire et les détails de l'itinéraire,
 * soit les informations sur les lignes de transport, en fonction de la route actuelle.
 * Il permet également de naviguer entre les différentes sections de l'application.
 * @param props - Les propriétés du composant.
 * @returns Le composant de la barre latérale.
 */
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
  lines,
  selectedLine,
  linesLoading,
  linesError,
  lineDetails,
  resetSelectedLine,
  resetItineraire,
  onLineSelect,
}: Props) {
  const navigate = useNavigate();

  return (
    <Sidebar>
      <SidebarContent>
        {currentRoute === 'Lignes' ? (
          <SidebarGroup>
            <SidebarGroupLabel>Informations Lignes</SidebarGroupLabel>
            <SidebarGroupContent>
              <LinesCard
                lines={lines}
                selectedLine={selectedLine}
                loading={linesLoading}
                error={linesError}
                onLineSelect={onLineSelect}
              />
              <LineCardDetailed
                lineDetails={lineDetails}
                onClose={resetSelectedLine}
              />
            </SidebarGroupContent>
          </SidebarGroup>
        ) : (
          <>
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
            </SidebarGroup>
            <SidebarGroup>
              <SidebarGroupLabel>Itinéraire</SidebarGroupLabel>
              <SidebarGroupContent>
                <ItineraryCard
                  loading={loading}
                  error={error}
                  arrets={arrets}
                  distanceTotale={distanceTotale}
                  dureeEstimee={dureeEstimee}
                  lignesUtilisees={lignesUtilisees}
                />
              </SidebarGroupContent>
            </SidebarGroup>
          </>
        )}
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
                <DropdownMenuItem onClick={() => {
                  navigate('/');
                  resetSelectedLine();
                }}>
                  <span>Accueil</span>
                </DropdownMenuItem>
                <DropdownMenuItem onClick={() => {
                  navigate('/lines')
                  resetItineraire();
                  handleDestinationChange(null);
                  handlePositionChange(null);
                }}>
                  <span>Lignes</span>
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </SidebarMenuItem>
        </SidebarMenu>
      </SidebarFooter>
    </Sidebar>
  );
}
