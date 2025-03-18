import React from 'react';
import { Outlet, Link } from "react-router-dom";

const Layout = () => {
    return (
        <>
            <nav>
                <ul>
                    <li><Link to="/">Accueil</Link></li>
                    <li><Link to="/info">Info</Link></li>
                </ul>
            </nav>
            <main>
                <Outlet /> {/* Affiche le contenu des routes enfants */}
            </main>
        </>
    );
};

export default Layout;
