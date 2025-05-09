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

  // Construire le graphe pour trouver les différentes branches
  const buildGraph = () => {
    const graph = new Map<string, string[]>();

    lineDetails.graph.forEach(([from, to]) => {
      if (!graph.has(from)) {
        graph.set(from, []);
      }
      graph.get(from)!.push(to);

      // Ajouter aussi la connexion inverse pour faciliter la navigation
      if (!graph.has(to)) {
        graph.set(to, []);
      }
      graph.get(to)!.push(from);
    });

    return graph;
  };

  // Trouver les différentes branches de la ligne
  const findBranches = () => {
    const graph = buildGraph();
    const branches: string[][] = [];
    const visited = new Set<string>();

    // Pour chaque arrêt terminal, trouver un chemin jusqu'à un autre arrêt terminal
    for (let i = 0; i < terminalStops.length; i++) {
      const start = terminalStops[i];

      // Si cet arrêt terminal a déjà été visité dans une branche, passer au suivant
      if (visited.has(start)) continue;

      for (let j = i + 1; j < terminalStops.length; j++) {
        const end = terminalStops[j];

        // Trouver un chemin entre ces deux arrêts terminaux
        const path = findPath(graph, start, end, new Set());

        if (path.length > 0) {
          branches.push(path);
          // Marquer tous les arrêts de cette branche comme visités
          path.forEach((stop) => visited.add(stop));
          break;
        }
      }
    }

    return branches;
  };

  // Trouver un chemin entre deux arrêts
  const findPath = (
    graph: Map<string, string[]>,
    current: string,
    target: string,
    visited: Set<string>,
  ): string[] => {
    if (current === target) {
      return [current];
    }

    visited.add(current);

    const neighbors = graph.get(current) || [];

    for (const neighbor of neighbors) {
      if (!visited.has(neighbor)) {
        const path = findPath(graph, neighbor, target, visited);
        if (path.length > 0) {
          return [current, ...path];
        }
      }
    }

    return [];
  };

  const branches = findBranches();

  // Si nous n'avons pas pu trouver de branches, utiliser tous les arrêts
  const allStops = Object.keys(lineDetails.stops);

  return (
    <Card className="mt-4">
      <CardHeader>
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
        {branches.length > 0 && (
          <div className="space-y-3 mb-3">
            {branches.map((branch, index) => (
              <div key={index} className="border rounded-md p-2">
                <div className="flex items-center justify-between text-sm mb-2">
                  <div className="flex items-center">
                    <MapPin className="h-4 w-4 mr-1" />
                    {branch[0]}
                  </div>
                  <ArrowRight className="h-4 w-4 mx-2" />
                  <div className="flex items-center">
                    <MapPin className="h-4 w-4 mr-1" />
                    {branch[branch.length - 1]}
                  </div>
                </div>
                <div className="text-xs text-muted-foreground">
                  {branch.length} arrêts
                </div>
              </div>
            ))}
          </div>
        )}

        <h3 className="font-medium mb-2">Arrêts desservis</h3>
        <ScrollArea className="h-[200px] rounded-md border p-2">
          <div className="space-y-2">
            {allStops.map((name) => (
              <div
                key={name}
                className="flex justify-between items-center p-2 rounded-md hover:bg-muted"
              >
                <div className="flex items-center">
                  <span>{name}</span>
                </div>
                <Badge
                  variant={
                    stopConnections.get(name) === 1 ? 'default' : 'outline'
                  }
                  className="text-xs"
                  style={
                    stopConnections.get(name) === 1
                      ? {
                          backgroundColor: `#${lineDetails.color}`,
                          color: getContrastColor(lineDetails.color),
                        }
                      : {}
                  }
                >
                  {stopConnections.get(name) === 1
                    ? 'Terminal'
                    : `${stopConnections.get(name) || 0} connexion(s)`}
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
