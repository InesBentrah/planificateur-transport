import React from 'react'
import { Link } from "react-router-dom"

export default function Nav() {
  return (
    <nav className="text-white p-4">
      <div className="container mx-auto flex justify-between items-center">
        <div className="text-xl font-bold">Hydrogen</div>
        <div className="flex space-x-6">
          <Link to="/" className="hover:text-blue-200 transition duration-300">Accueil</Link>
          <Link to="/info" className="hover:text-blue-200 transition duration-300">Info</Link>
        </div>
      </div>
  </nav>
  )
}
