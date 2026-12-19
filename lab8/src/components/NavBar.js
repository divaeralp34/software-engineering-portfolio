import React from 'react';
import { NavLink } from 'react-router-dom';

export default function NavBar() {
  const linkClass = ({ isActive }) => (isActive ? 'nav-link active' : 'nav-link');
  return (
    <nav className="navbar" aria-label="Main">
      <span className="brand">
        <span className="brand-dot" aria-hidden="true" /> QuizLab
      </span>
      <div className="nav-links">
        <NavLink to="/" end className={linkClass}>Home</NavLink>
        <NavLink to="/quiz" className={linkClass}>Quiz</NavLink>
        <NavLink to="/results" className={linkClass}>Results</NavLink>
      </div>
    </nav>
  );
}
