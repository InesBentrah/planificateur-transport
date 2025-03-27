import React from 'react'
import { Link } from 'react-router-dom'
import { motion } from 'framer-motion'

const overlayVariants = {
  initial: { y: '-100%', opacity: 0 }, // Status initial, il est caché tout en haut en opacity 0
  animate: { y: 0, opacity: 1 },    // Status animate, il se déplace vers le bas en opacity 1
  exit: { y: '-100%', opacity: 0 },   // Status exit, il se déplace vers le haut en opacity 0
}

interface BurgerMenuOverlayProps {
  onClose: () => void;
}

function BurgerMenuOverlay({ onClose }: BurgerMenuOverlayProps) {
  return (
    <motion.div
      className="fixed inset-0 bg-gray-900 bg-opacity-95 flex items-center justify-center z-50"
      initial="initial"
      animate="animate"
      exit="exit"
      variants={overlayVariants}
      transition={{ duration: 0.3, ease: 'easeInOut' }}
    >
      <nav className="flex flex-col space-y-8" onClick={(e) => e.stopPropagation()}>
        <Link to="/" className="text-3xl text-white" onClick={onClose}>
          Home
        </Link>
        <Link to="/info" className="text-3xl text-white" onClick={onClose}>
          Info
        </Link>
      </nav>
    </motion.div>
  )
}

export default BurgerMenuOverlay