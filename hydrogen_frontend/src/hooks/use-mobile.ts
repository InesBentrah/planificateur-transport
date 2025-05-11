import * as React from 'react';

const MOBILE_BREAKPOINT = 768;

/**
 * Hook personnalisé React qui détermine si la largeur actuelle de la fenêtre
 * correspond à une vue mobile.
 * Il écoute les changements de taille de la fenêtre pour mettre à jour son état.
 * @returns `true` si la largeur de la fenêtre est inférieure au point de rupture mobile (768px),
 * `false` sinon. Retourne `undefined` lors du rendu initial côté serveur ou avant la première mesure.
 */
export function useIsMobile() {
  const [isMobile, setIsMobile] = React.useState<boolean | undefined>(
    undefined,
  );

  React.useEffect(() => {
    const mql = window.matchMedia(`(max-width: ${MOBILE_BREAKPOINT - 1}px)`);
    const onChange = () => {
      setIsMobile(window.innerWidth < MOBILE_BREAKPOINT);
    };
    mql.addEventListener('change', onChange);
    // Définir l'état initial après le montage côté client
    setIsMobile(window.innerWidth < MOBILE_BREAKPOINT);
    return () => mql.removeEventListener('change', onChange);
  }, []);

  return !!isMobile;
}
