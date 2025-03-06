import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import InfoPage from './InfoPage';
import HomePage from './HomePage';

const App = () => {
    return (
        <Router>
            <Routes>
                <Route exact path="/" element={<HomePage />} />
                <Route path="/info" element={<InfoPage />} />
            </Routes>
        </Router>
    );
};

export default App;