import React from 'react';
import { Outlet } from "react-router-dom";
import Nav from '../components/Nav'

const Layout = () => {
    return (
        <>
            <Nav />
            <main>
                <div className='h-14 bg-linear-to-r from-cyan-500 to-blue-500'>
                    <Outlet /> {/* Affiche le contenu des routes enfants */}
                </div>
            </main>
        </>
    );
};

export default Layout;
