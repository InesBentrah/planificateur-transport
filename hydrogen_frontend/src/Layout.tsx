import React from 'react'
import Header from './components/Header'
import { useLocation } from 'react-router-dom'
import { AnimatePresence } from 'framer-motion'
import { Routes, Route } from 'react-router-dom'
import Home from './pages/Home'
import Info from './pages/Info'
import Online from './pages/Online'

function Layout() {
  const location = useLocation()

  return (
    <div className="min-h-screen flex flex-col">
      <Header />
        <main className="flex-1">
          <AnimatePresence mode="wait" initial={false}>
            <Routes location={location} key={location.pathname}>
              <Route path="/" element={<Home />} />
              <Route path="/info" element={<Info />} />
              <Route path="/online" element={<Online />} />
            </Routes>
          </AnimatePresence>
        </main>
    </div>
  )
}

export default Layout