import React from 'react'

import {
  Card,
  CardContent,
  CardFooter,
  CardHeader,
  CardTitle,
} from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Button } from '@/components/ui/button';
import { Search, ArrowLeftRight, MapPin } from 'lucide-react';

interface SearchCardProps {
  position: string;
  setPosition: (position: string) => void;
  destination: string;
  setDestination: (destination: string) => void;
}

const SearchCard = ({
  position,
  setPosition,
  destination,
  setDestination,
}: SearchCardProps) => {

  const switchPositionAndDestination = () => {
    setPosition(destination);
    setDestination(position);
  }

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
          <div className="w-full">
            <label htmlFor="position" className="block text-gray-700 mb-2">
              Votre Position
            </label>
            <Input
              id="input-1"
              type="text"
              value={position}
              onChange={(e) => setPosition(e.target.value)}
              placeholder="Entrer votre position actuelle"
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
            <Input
              id="destination"
              type="text"
              value={destination}
              onChange={(e) => setDestination(e.target.value)}
              placeholder="Entrer votre destination"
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
