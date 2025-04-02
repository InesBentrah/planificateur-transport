import React from 'react';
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

const SearchCardOnline = ({
  position,
  setPosition,
  destination,
  setDestination,
}: SearchCardProps) => {
  return (
    <Card className="w-full max-w-[850px] mx-auto">
      <CardHeader>
        <CardTitle className="flex items-center gap-2">
          <MapPin className="w-5 h-5" />
          <span className="text-xl">Trouver le meilleur itinéraire</span>
        </CardTitle>
      </CardHeader>

      <CardContent>
        <div className="flex flex-col gap-4">
          <div className="w-full">
            <label htmlFor="position" className="block text-gray-700 mb-2">
              Votre Position
            </label>
            <Input
              id="position"
              type="text"
              value={position}
              onChange={(e) => setPosition(e.target.value)}
              placeholder="Entrer votre position actuelle"
              className="w-full"
            />
          </div>

          <div className="flex justify-center">
            <Button variant="outline" size="icon">
              <ArrowLeftRight className="w-4 h-4" />
            </Button>
          </div>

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
              className="w-full"
            />
          </div>

          <Button className="w-full mt-2">
            <span className="mr-2">Trouver l&apos;itinéraire</span>
            <Search className="w-4 h-4" />
          </Button>
        </div>
      </CardContent>

      <CardFooter />
    </Card>
  );
};

export default SearchCardOnline;