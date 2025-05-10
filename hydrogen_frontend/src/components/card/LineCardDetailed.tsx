import React from 'react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { LineDetails } from '@/hooks/useLines';
import { ScrollArea } from '@/components/ui/scroll-area';
import { Button } from '@/components/ui/button';
import { X, MapPin, ArrowRight } from 'lucide-react';
import { getContrastColor } from '@/utils/colorUtils';

/**
 * Propriétés pour le composant `LineCardDetailed`.
 */
interface LineCardDetailedProps {
  /** Les détails complets de la ligne à afficher, ou `null` si aucune ligne n'est sélectionnée. */
  lineDetails: LineDetails | null;
  /** Fonction de rappel appelée lorsque l'utilisateur souhaite fermer la vue détaillée. */
  onClose: () => void;
}

/**
 * Composant `LineCardDetailed` qui affiche les informations détaillées d'une ligne de transport.
 * Cela inclut le nom, le type, la couleur, la liste des arrêts, et les différentes branches de la ligne.
 *
 * @param props - Les propriétés du composant.
 * @returns Le composant carte affichant les détails de la ligne, ou `null` si `lineDetails` est `null`.
 */
const LineCardDetailed: React.FC<LineCardDetailedProps> = ({
  lineDetails,
  onClose,
}) => {
  if (!lineDetails) return null;

  /**
   * Calcule le nombre de connexions (segments de ligne) pour chaque arrêt.
   * Un arrêt est connecté à un autre s'il existe un segment de ligne entre eux.
   * @returns Une `Map` où la clé est le nom de l'arrêt et la valeur est le nombre de connexions.
   */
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

  /**
   * Identifie les arrêts terminaux de la ligne.
   * Un arrêt terminal est défini comme un arrêt n'ayant qu'une seule connexion.
   */
  const terminalStops = Object.entries(lineDetails.stops)
    .filter(([name]) => stopConnections.get(name) === 1)
    .map(([name]) => name);

  /**
   * Construit une représentation sous forme de graphe (liste d'adjacence) des arrêts de la ligne.
   * Utilisé pour faciliter la traversée et la recherche de chemins.
   * @returns Une `Map` où la clé est le nom d'un arrêt et la valeur est un tableau des arrêts directement connectés.
   */
  const buildGraph = () => {
    const graph = new Map<string, string[]>();

    lineDetails.graph.forEach(([from, to]) => {
      if (!graph.has(from)) {
        graph.set(from, []);
      }
      graph.get(from)!.push(to);

      // Ajoute aussi la connexion inverse pour faciliter la navigation bidirectionnelle
      if (!graph.has(to)) {
        graph.set(to, []);
      }
      graph.get(to)!.push(from);
    });

    return graph;
  };

  /**
   * Tente de trouver les différentes branches (chemins entre arrêts terminaux) de la ligne.
   * Une branche est un chemin simple entre deux arrêts terminaux distincts.
   * @returns Un tableau de tableaux de chaînes, où chaque tableau interne représente une branche (liste d'arrêts).
   */
  const findBranches = () => {
    const graph = buildGraph();
    const branches: string[][] = [];
    const visitedInBranch = new Set<string>(); // Pour éviter de réutiliser un arrêt terminal déjà dans une branche trouvée

    for (let i = 0; i < terminalStops.length; i++) {
      const start = terminalStops[i];
      if (visitedInBranch.has(start)) continue;

      for (let j = i + 1; j < terminalStops.length; j++) {
        const end = terminalStops[j];
        if (visitedInBranch.has(end)) continue;

        const path = findPath(graph, start, end, new Set([start])); // Visited set pour le chemin actuel

        if (path.length > 0) {
          branches.push([start, ...path]);
          // Marquer les arrêts de cette branche comme utilisés pour ne pas les réutiliser comme début/fin d'une autre branche principale
          // Cela est une simplification, des logiques plus complexes pourraient être nécessaires pour des graphes très ramifiés.
          [start, ...path].forEach((stop) => visitedInBranch.add(stop));
          break; // On a trouvé une branche pour ce 'start', on passe au suivant
        }
      }
    }
    return branches;
  };

  /**
   * Recherche un chemin entre un arrêt `current` et un arrêt `target` dans le graphe.
   * Utilise un algorithme de parcours en profondeur (DFS).
   * @param graph - Le graphe des arrêts.
   * @param current - L'arrêt de départ actuel pour la recherche.
   * @param target - L'arrêt de destination à atteindre.
   * @param visited - Un ensemble des arrêts déjà visités dans le chemin actuel pour éviter les cycles.
   * @returns Un tableau de chaînes représentant le chemin trouvé (sans l'arrêt `current` initial), ou un tableau vide si aucun chemin n'est trouvé.
   */
  const findPath = (
    graph: Map<string, string[]>,
    current: string,
    target: string,
    visited: Set<string>,
  ): string[] => {
    const neighbors = graph.get(current) || [];

    for (const neighbor of neighbors) {
      if (neighbor === target) {
        return [target]; // Chemin trouvé
      }
      if (!visited.has(neighbor)) {
        visited.add(neighbor);
        const path = findPath(graph, neighbor, target, visited);
        if (path.length > 0) {
          return [neighbor, ...path];
        }
        // Backtrack: si on ne veut pas marquer 'neighbor' comme visité globalement pour d'autres chemins
        // visited.delete(neighbor); // Dépend de la stratégie de visite souhaitée
      }
    }
    return []; // Aucun chemin trouvé à partir de ce point
  };

  const branches = findBranches();

  /** Liste de tous les noms d'arrêts de la ligne. */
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
