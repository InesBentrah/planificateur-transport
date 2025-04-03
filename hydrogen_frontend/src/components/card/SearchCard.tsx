import React, { useState } from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { AutoComplete } from '@/components/autocomplete';

import { Search, ArrowLeftRight, MapPin } from 'lucide-react';

import { Stop } from '@/types/Stop';
import { Badge } from '@/components/ui/badge';
import { ScrollArea } from '@/components/ui/scroll-area';

const SearchCard = () => {
  const [position, setPosition] = useState<Stop | null>(null);
  const [destination, setDestination] = useState<Stop | null>(null);

  const handlePositionChange = (value: Stop | null) => {
    setPosition(value);
  };

  const handleDestinationChange = (value: Stop | null) => {
    setDestination(value);
  };

  const switchPositionAndDestination = () => {
    const temp = position;
    handlePositionChange(destination);
    handleDestinationChange(temp);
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
    <Card className="w-[850px] mx-auto">
      <CardHeader>
        <CardTitle className="flex items-center">
          <MapPin />
          <span className="text-xl">Trouver le meilleur itinéraire</span>
        </CardTitle>
      </CardHeader>
      <CardContent className="flex w-full justify-center">
        <div className="flex items-center gap-4 w-full p-2">
          <div className="w-full">
            <label htmlFor="position" className="block text-gray-700 mb-2">
              Départ
            </label>
            <AutoComplete
              fetchOptions={fetchStops}
              emptyMessage="Aucun résultats."
              placeholder="Votre position"
              onValueChange={handlePositionChange}
              value={position}
            />
            <ScrollArea className="h-10 pt-1">
              <div className="flex gap-2 flex-wrap">
                {position?.connections?.map((connection) => (
                  <Badge key={connection} variant="outline" className="text-sm">
                    {connection}
                  </Badge>
                ))}
              </div>
            </ScrollArea>
          </div>
          <Button
            variant="outline"
            className="cursor-pointer"
            size="icon"
            onClick={switchPositionAndDestination}
          >
            <ArrowLeftRight />
          </Button>
          <div className="w-full">
            <label htmlFor="destination" className="block text-gray-700 mb-2">
              Arrivée
            </label>
            <AutoComplete
              fetchOptions={fetchStops}
              emptyMessage="Aucun résultats."
              placeholder="Votre destination"
              onValueChange={handleDestinationChange}
              value={destination}
            />
            <ScrollArea className="h-10 pt-1">
              <div className="flex gap-2 flex-wrap">
                {destination?.connections?.map((connection) => (
                  <Badge key={connection} variant="outline" className="text-sm">
                    {connection}
                  </Badge>
                ))}
              </div>
            </ScrollArea>
          </div>

          <Button className="hover:cursor-pointer" size="lg">
            Trouver l&apos;itinéraire
            <Search />
          </Button>
        </div>
      </CardContent>
    </Card>
  );
};

export default SearchCard;
