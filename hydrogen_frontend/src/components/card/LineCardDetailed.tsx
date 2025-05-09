import React from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { LineDetails } from '@/hooks/useLines';
import { ScrollArea } from '@/components/ui/scroll-area';
import { Button } from '@/components/ui/button';
import { X, MapPin, ArrowRight } from 'lucide-react';
import { getContrastColor } from '@/utils/colorUtils';

interface LineCardDetailedProps {
  lineDetails: LineDetails | null;
  onClose: () => void;
}

const LineCardDetailed: React.FC<LineCardDetailedProps> = ({
  lineDetails,
  onClose,
}) => {
  console.log('🚀 ~ lineDetails:', lineDetails);
  if (!lineDetails) return null;

  // Calculer le nombre de connexions pour chaque arrêt
  const getStopConnections = () => {
    const connections = new Map<string, number>();

    if (lineDetails.graph) {
      lineDetails.graph.forEach(([from, to]) => {
        connections.set(from, (connections.get(from) || 0) + 1);
        connections.set(to, (connections.get(to) || 0) + 1);
      });
    }

    return connections;
  };

  const stopConnections = getStopConnections();

  // Trouver les arrêts de départ et de fin (ceux qui n'ont qu'une seule connexion)
  const terminalStops = Object.entries(lineDetails.stops)
    .filter(([name]) => stopConnections.get(name) === 1)
    .map(([name]) => name);

  return (
    <Card className="mt-4">
      <CardHeader className="pb-2">
        <div className="flex justify-between items-center">
          <Badge
            className="text-lg px-3 py-1"
            style={{
              backgroundColor: `#${lineDetails.color}`,
              color: getContrastColor(lineDetails.color),
            }}
          >
            {lineDetails.name}
          </Badge>
          <Button
            variant="ghost"
            size="icon"
            onClick={onClose}
            aria-label="Fermer les détails"
          >
            <X className="h-4 w-4" />
          </Button>
        </div>
        <CardTitle className="text-lg">
          {lineDetails.type} • {Object.keys(lineDetails.stops).length} arrêts
        </CardTitle>
      </CardHeader>
      <CardContent>
        {terminalStops.length >= 2 && (
          <div className="mb-4 flex items-center justify-between text-sm text-muted-foreground">
            <div className="flex items-center">
              <MapPin className="h-4 w-4 mr-1" />
              {terminalStops[0]}
            </div>
            <ArrowRight className="h-4 w-4 mx-2" />
            <div className="flex items-center">
              <MapPin className="h-4 w-4 mr-1" />
              {terminalStops[terminalStops.length - 1]}
            </div>
          </div>
        )}

        <h3 className="font-medium mb-2">Arrêts desservis</h3>
        <ScrollArea className="h-[200px] rounded-md border p-2">
          <div className="space-y-2">
            {Object.entries(lineDetails.stops).map(([name], index) => (
              <div
                key={name}
                className="flex justify-between items-center p-2 rounded-md hover:bg-muted"
              >
                <div className="flex items-center">
                  <span className="w-6 h-6 flex items-center justify-center rounded-full bg-muted-foreground text-xs text-white mr-2">
                    {index + 1}
                  </span>
                  <span>{name}</span>
                </div>
                <Badge variant="outline" className="text-xs">
                  {stopConnections.get(name) || 0} connexion(s)
                </Badge>
              </div>
            ))}
          </div>
        </ScrollArea>
      </CardContent>
    </Card>
  );
};

export default LineCardDetailed;
