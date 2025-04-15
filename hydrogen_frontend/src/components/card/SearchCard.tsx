import React from 'react';
import { Card, CardContent } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { AutoComplete } from '@/components/autocomplete';

import { Search, ArrowDownUp } from 'lucide-react';

import { StopRep } from '@/types/StopRep';

interface SearchCardProps {
  position: StopRep | null;
  destination: StopRep | null;
  onPositionChange: (value: StopRep | null) => void;
  onDestinationChange: (value: StopRep | null) => void;
  onSearchItinerary: () => void;
  loading?: boolean;
}

const SearchCard: React.FC<SearchCardProps> = ({
  position,
  destination,
  onPositionChange,
  onDestinationChange,
  onSearchItinerary,
  loading = false,
}) => {
  const switchPositionAndDestination = () => {
    const temp = position;
    onPositionChange(destination);
    onDestinationChange(temp);
  };

  const fetchStops = async (query: string) => {
    try {
      const response = await fetch(
        `/api/stops?query=${encodeURIComponent(query)}`,
      );

      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }

      return await response.json();
    } catch (error) {
      console.error('Failed to fetch stops:', error);
      throw error;
    }
  };

  const isSearchDisabled = !position || !destination || loading;

  return (
    <Card className="flex w-full justify-center items-center">
      <CardContent className="flex flex-col w-full gap-4">
        <div className="flex items-center gap-2 w-full">
          <div className="flex flex-col items-center gap-4 w-full p-2">
            <AutoComplete
              fetchOptions={fetchStops}
              emptyMessage="Aucun résultats."
              placeholder="Votre position"
              onValueChange={onPositionChange}
              value={position}
            />
            <AutoComplete
              fetchOptions={fetchStops}
              emptyMessage="Aucun résultats."
              placeholder="Votre destination"
              onValueChange={onDestinationChange}
              value={destination}
            />
          </div>
          <Button
            variant="ghost"
            className="cursor-pointer"
            size="icon"
            onClick={switchPositionAndDestination}
            disabled={!position && !destination}
          >
            <ArrowDownUp />
          </Button>
        </div>

        <Button 
          className="w-full hover:cursor-pointer" 
          size="lg"
          onClick={onSearchItinerary}
          disabled={isSearchDisabled}
        >
          {loading ? 'Recherche en cours...' : 'Trouver l\'itinéraire'}
          <Search className="ml-2" />
        </Button>
      </CardContent>
    </Card>
  );
};

export default SearchCard;
