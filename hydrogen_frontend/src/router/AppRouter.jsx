import React from 'react';

import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import Home from "../pages/Home";
import Info from "../pages/Info";

import Layout from "../layout/Layout";

const AppRouter = () => {
    return (
        <Router>
            <Routes>
                <Route path="/" element={<Layout />}>
                    <Route index element={<Home />} />
                    <Route path="info" element={<Info />} />
                </Route>
            </Routes>
        </Router>
    );
};

export default AppRouter;
