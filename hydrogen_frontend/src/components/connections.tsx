import React from "react";

import { Badge } from "@/components/ui/badge";
import { ScrollArea } from "@/components/ui/scroll-area";
import { StopRep } from "@/types/StopRep";

type ConnectionProps = {
  stop : StopRep
};

/**
 * Affiche les correspondances (connexions) pour un arrêt donné.
 * Les correspondances sont présentées sous forme de badges dans une zone de défilement.
 * @param props - Les propriétés du composant.
 * @param props.stop - L'objet représentant l'arrêt et ses connexions.
 * @returns Le composant affichant les connexions de l'arrêt.
 */
export const Connection = ({
  stop
}: ConnectionProps) => {
  return (
    <ScrollArea className="h-10 pt-1">
      <div className="flex gap-2 flex-wrap">
        {stop?.connections?.map((connection) => (
          <Badge key={connection} variant="outline" className="text-sm">
            {connection}
          </Badge>
        ))}
      </div>
    </ScrollArea>
  );
}
