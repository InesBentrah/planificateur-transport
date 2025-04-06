import React from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { AutoComplete } from '@/components/autocomplete';

import { Search, ArrowLeftRight, MapPin } from 'lucide-react';

import { Stop } from '@/types/Stop';

interface SearchCardProps {
  position: Stop | null;
  destination: Stop | null;
  onPositionChange: (value: Stop | null) => void;
  onDestinationChange: (value: Stop | null) => void;
}

const SearchCard: React.FC<SearchCardProps> = ({
  position,
  destination,
  onPositionChange,
  onDestinationChange,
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

  return (
    <Card>
      <CardHeader>
        <CardTitle className="flex items-center">
          <MapPin />
          <span className="text-xl">Trouver le meilleur itinéraire</span>
        </CardTitle>
      </CardHeader>
      <CardContent className="flex w-full justify-center items-center">
        <div className="flex flex-col items-center gap-4 w-full p-2">
          <div className="w-full">
            <label htmlFor="position" className="block text-gray-700 mb-2">
              Départ
            </label>
            <AutoComplete
              fetchOptions={fetchStops}
              emptyMessage="Aucun résultats."
              placeholder="Votre position"
              onValueChange={onPositionChange}
              value={position}
            />
          </div>
          <div className="w-full">
            <label htmlFor="destination" className="block text-gray-700 mb-2">
              Arrivée
            </label>
            <AutoComplete
              fetchOptions={fetchStops}
              emptyMessage="Aucun résultats."
              placeholder="Votre destination"
              onValueChange={onDestinationChange}
              value={destination}
            />
          </div>
          <Button className="w-full hover:cursor-pointer" size="lg">
            Trouver l&apos;itinéraire
            <Search />
          </Button>
        </div>
        <Button
          variant="outline"
          className="cursor-pointer"
          size="icon"
          onClick={switchPositionAndDestination}
        >
          <ArrowLeftRight />
        </Button>
      </CardContent>
    </Card>
  );
};

export default SearchCard;
