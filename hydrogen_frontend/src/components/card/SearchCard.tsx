import React, { useState } from 'react';
import {
  Card,
  CardContent,
  CardFooter,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { AutoComplete } from '@/components/autocomplete';

import { Search, ArrowLeftRight, MapPin } from 'lucide-react';

import { Stop } from '../../types/Stop';

const SearchCard = () => {
  const Stops = [
    {name: 'Paris', latitude: 48.8566, longitude: 2.3522},
    {name: 'Lyon', latitude: 45.7640, longitude: 4.8357},
    {name: 'Marseille', latitude: 43.2965, longitude: 5.3698},
    {name: 'Toulouse', latitude: 43.6047, longitude: 1.4442}
  ];

  const [position, setPosition] = useState<Stop | undefined>(undefined);
  const [positionIsLoading] = useState(false);
  const [positionIsDisabled] = useState(false);

  const [destination, setDestination] = useState<Stop | undefined>(undefined);
  const [destinationIsLoading] = useState(false);
  const [destinationIsDisabled] = useState(false);

  const switchPositionAndDestination = () => {
    setPosition((prev) => {
      setDestination(prev);
      return destination;
    });
  }

  const handlePositionChange = (value: Stop) => {
    setPosition(value);
  }

  const handleDestinationChange = (value: Stop) => {
    setDestination(value);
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
        <div className="flex items-end gap-4 w-full">
          <div className="w-full relative">
            <label htmlFor="position" className="block text-gray-700 mb-2">
              Votre Position
            </label>
            <AutoComplete
              options={Stops}
              emptyMessage="Aucun résultats."
              placeholder="Votre position"
              isLoading={positionIsLoading}
              onValueChange={handlePositionChange}
              value={position}
              disabled={positionIsDisabled}
            />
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
              Votre Destination
            </label>
            <AutoComplete
              options={Stops}
              emptyMessage="Aucun résultats."
              placeholder="Votre destination"
              isLoading={destinationIsLoading}
              onValueChange={handleDestinationChange}
              value={destination}
              disabled={destinationIsDisabled}
            />
          </div>

          <Button className="hover:cursor-pointer">
            Trouver l&apos;itinéraire
            <Search />
          </Button>
        </div>
      </CardContent>

      <CardFooter />
    </Card>
  );
};

export default SearchCard;
