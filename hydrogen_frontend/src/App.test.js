import React from "react";
import { render, screen } from '@testing-library/react';

import Home from "./pages/Home";

test('Home Test', () => {
  render(<Home />);
  const homeElement = screen.getByText(/Hydrogen Project/i);
  expect(homeElement).toBeInTheDocument();
});
