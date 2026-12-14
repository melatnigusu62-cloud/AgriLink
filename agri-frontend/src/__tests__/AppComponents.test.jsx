import { describe, it, expect, vi, afterEach } from 'vitest';
import { render, screen, fireEvent, waitFor, act } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { AsyncButton } from '../components/AsyncButton';
import { DataStateWrapper } from '../components/DataStateWrapper';
import { FormField } from '../components/FormField';
import { LayoutShell } from '../components/LayoutShell';
import { AuthProvider } from '../context/AuthContext';
import { BasketProvider } from '../context/BasketContext';
import { LoginPage } from '../pages/auth/LoginPage';
import { AppRoutes } from '../routes/AppRoutes';
import { ProtectedRoute } from '../routes/ProtectedRoute';

function mockMatchMedia(isMobile) {
  window.matchMedia = vi.fn().mockImplementation((query) => ({
    matches: isMobile && query.includes('max-width: 820px'),
    media: query,
    addEventListener: vi.fn(),
    removeEventListener: vi.fn(),
  }));
}

function renderShell(isMobile = false) {
  mockMatchMedia(isMobile);
    sessionStorage.setItem(
    'agrilink_session_v1',
    JSON.stringify({
      token: 'test-token',
      expiresAt: '2099-01-01T00:00:00Z',
      user: { id: 'u1', fullName: 'Tigist Alemu', email: 'tigist@agrilink.local', role: 'BUYER' },
    })
  );
  global.fetch = vi.fn().mockResolvedValue({
    ok: true,
    status: 200,
    json: async () => ({ unreadCount: 0 }),
  });

  return render(
    <MemoryRouter initialEntries={['/products']}>
      <AuthProvider>
        <BasketProvider>
          <Routes>
            <Route path="/" element={<div>Public Landing Page</div>} />
            <Route path="/login" element={<div>Login Screen</div>} />
            <Route element={<ProtectedRoute><LayoutShell /></ProtectedRoute>}>
              <Route path="/products" element={<div>Products Content</div>} />
              <Route path="/orders" element={<div>Orders Content</div>} />
            </Route>
          </Routes>
        </BasketProvider>
      </AuthProvider>
    </MemoryRouter>
  );
}

describe('AgriLink React UI Components', () => {
  afterEach(() => {
    sessionStorage.clear();
    vi.restoreAllMocks();
  });

  it('AsyncButton disables while loading to prevent duplicate submission', () => {
    const onClick = vi.fn();
    render(<AsyncButton loading={true} loadingText="Submitting..." onClick={onClick}>Submit</AsyncButton>);
    const btn = screen.getByRole('button', { name: 'Submitting...' });
    expect(btn).toBeDisabled();
    fireEvent.click(btn);
    expect(onClick).not.toHaveBeenCalled();
  });

  it('DataStateWrapper renders loading, empty, error with retry, and success states', () => {
    const retry = vi.fn();
    const { rerender } = render(<DataStateWrapper loading={true}>ok</DataStateWrapper>);
    expect(screen.getByText('Loading data...')).toBeInTheDocument();

    rerender(<DataStateWrapper loading={false} error="Server offline" onRetry={retry}>ok</DataStateWrapper>);
    expect(screen.getByRole('alert')).toHaveTextContent('Server offline');
    fireEvent.click(screen.getByRole('button', { name: 'Retry' }));
    expect(retry).toHaveBeenCalledTimes(1);

    rerender(<DataStateWrapper loading={false} empty={true} emptyMessage="Nothing found">ok</DataStateWrapper>);
    expect(screen.getByText('Nothing found')).toBeInTheDocument();

    rerender(<DataStateWrapper loading={false} empty={false}><span>Loaded items</span></DataStateWrapper>);
    expect(screen.getByText('Loaded items')).toBeInTheDocument();
  });

  it('FormField displays accessible validation error message', () => {
    render(
      <FormField id="price" label="Price" error="Price must be positive">
        <input id="price" />
      </FormField>
    );
    expect(screen.getByLabelText('Price')).toBeInTheDocument();
    expect(screen.getByRole('alert')).toHaveTextContent('Price must be positive');
  });

  it('LoginPage validates email and password client-side before calling backend', () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <LoginPage />
        </AuthProvider>
      </MemoryRouter>
    );
    fireEvent.click(screen.getByRole('button', { name: 'Sign In' }));
    expect(screen.getByText('Please enter a valid email address.')).toBeInTheDocument();
    expect(screen.getByText('Password is required.')).toBeInTheDocument();
  });

  it('LayoutShell starts collapsed on desktop, auto-expands on hover, and auto-collapses on mouse leave', async () => {
    renderShell(false);
    await waitFor(() => expect(global.fetch).toHaveBeenCalled());
    const toggleBtn = screen.getByRole('button', { name: 'Toggle navigation sidebar' });
    const sidebar = screen.getByRole('navigation', { name: 'Role Navigation' });
    const browseLink = screen.getByRole('link', { name: 'Browse Products' });

    // 1. Page loads -> collapsed by default with icon tooltips
    expect(toggleBtn).toHaveAttribute('aria-expanded', 'false');
    expect(sidebar).toHaveClass('sidebar--collapsed');
    expect(browseLink).toHaveAttribute('title', 'Browse Products');

    // 2. Cursor enters sidebar -> automatically expands
    fireEvent.mouseEnter(sidebar);
    expect(toggleBtn).toHaveAttribute('aria-expanded', 'true');
    expect(sidebar).toHaveClass('sidebar--expanded');
    expect(browseLink).not.toHaveAttribute('title');

    // 3. Moving over child links keeps sidebar expanded
    fireEvent.mouseOver(screen.getByRole('link', { name: 'My Orders' }));
    expect(sidebar).toHaveClass('sidebar--expanded');

    // 4. Brief leave + re-enter inside delay does not collapse
    vi.useFakeTimers();
    fireEvent.mouseLeave(sidebar);
    act(() => {
      vi.advanceTimersByTime(60);
    });
    fireEvent.mouseEnter(sidebar);
    act(() => {
      vi.advanceTimersByTime(150);
    });
    expect(sidebar).toHaveClass('sidebar--expanded');

    // 5. Cursor leaves sidebar -> automatically collapses after delay
    fireEvent.mouseLeave(sidebar);
    act(() => {
      vi.advanceTimersByTime(160);
    });
    vi.useRealTimers();

    expect(toggleBtn).toHaveAttribute('aria-expanded', 'false');
    expect(sidebar).toHaveClass('sidebar--collapsed');
    expect(browseLink).toHaveAttribute('title', 'Browse Products');
  });

  it('LayoutShell behaves as off-canvas drawer on mobile without hover expansion', async () => {
    renderShell(true);
    await waitFor(() => expect(global.fetch).toHaveBeenCalled());
    const toggleBtn = screen.getByRole('button', { name: 'Toggle navigation sidebar' });
    const sidebar = document.getElementById('role-sidebar');
    const backdrop = screen.getByTestId('sidebar-backdrop');

    expect(toggleBtn).toHaveAttribute('aria-expanded', 'false');
    expect(sidebar).toHaveClass('sidebar--drawer-closed');
    expect(backdrop).not.toHaveClass('is-visible');

    // Hover does not open mobile drawer
    fireEvent.mouseEnter(sidebar);
    expect(sidebar).toHaveClass('sidebar--drawer-closed');

    // Open drawer via hamburger click
    fireEvent.click(toggleBtn);
    expect(toggleBtn).toHaveAttribute('aria-expanded', 'true');
    expect(sidebar).toHaveClass('sidebar--drawer-open');
    expect(backdrop).toHaveClass('is-visible');

    // Close via backdrop
    fireEvent.click(backdrop);
    expect(sidebar).toHaveClass('sidebar--drawer-closed');

    // Re-open and close via Escape
    fireEvent.click(toggleBtn);
    expect(sidebar).toHaveClass('sidebar--drawer-open');
    fireEvent.keyDown(window, { key: 'Escape' });
    expect(sidebar).toHaveClass('sidebar--drawer-closed');

    // Re-open and close on navigation link click
    fireEvent.click(toggleBtn);
    expect(sidebar).toHaveClass('sidebar--drawer-open');
    fireEvent.click(screen.getByRole('link', { name: 'My Orders' }));
    expect(sidebar).toHaveClass('sidebar--drawer-closed');
    expect(screen.getByText('Orders Content')).toBeInTheDocument();
  });

  it('UserProfileDropdown displays user name/initials, opens/closes on outside click and Escape, and Sign Out terminates session', async () => {
    renderShell(false);
    await waitFor(() => expect(global.fetch).toHaveBeenCalled());

    const trigger = screen.getByRole('button', { name: 'User menu for Tigist Alemu' });
    const menu = document.getElementById('user-profile-menu');

    // Shows dynamic user name and initials
    expect(trigger).toHaveTextContent('Tigist Alemu');
    expect(trigger).toHaveTextContent('TA');
    expect(trigger).toHaveAttribute('aria-expanded', 'false');
    expect(menu).not.toHaveClass('is-open');

    // Opens dropdown and shows user full name & email
    fireEvent.click(trigger);
    expect(trigger).toHaveAttribute('aria-expanded', 'true');
    expect(menu).toHaveClass('is-open');
    expect(menu).toHaveTextContent('Tigist Alemu');
    expect(menu).toHaveTextContent('tigist@agrilink.local');

    // Clicking outside closes dropdown
    fireEvent.mouseDown(document.body);
    expect(menu).not.toHaveClass('is-open');
    expect(trigger).toHaveAttribute('aria-expanded', 'false');

    // Re-open and press Escape closes dropdown
    fireEvent.click(trigger);
    expect(menu).toHaveClass('is-open');
    fireEvent.keyDown(document, { key: 'Escape' });
    expect(menu).not.toHaveClass('is-open');

    // Re-open and click Sign Out terminates session and redirects to public landing page (/)
    fireEvent.click(trigger);
    fireEvent.click(screen.getByRole('menuitem', { name: 'Sign Out' }));
    expect(sessionStorage.getItem('agrilink_session_v1')).toBeNull();
    expect(screen.getByText('Public Landing Page')).toBeInTheDocument();
    expect(screen.queryByText('Products Content')).not.toBeInTheDocument();
  });

  it('LandingPage renders publicly at / without sidebar/profile dropdown and links to login/register', () => {
    mockMatchMedia(false);
    render(
      <MemoryRouter initialEntries={['/']}>
        <AuthProvider>
          <BasketProvider>
            <AppRoutes />
          </BasketProvider>
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByRole('heading', { name: 'Connecting Farmers and Buyers, One Order at a Time.' })).toBeInTheDocument();
    expect(screen.queryByRole('navigation', { name: 'Role Navigation' })).not.toBeInTheDocument();
    expect(screen.queryByText('Sign Out')).not.toBeInTheDocument();

    // Categories, How It Works, About, Benefits, Contact
    expect(screen.getByRole('heading', { level: 3, name: 'Cereals and Grains' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 3, name: 'Pulses and Legumes' })).toBeInTheDocument();
    expect(screen.getByText('Create an Account')).toBeInTheDocument();
    expect(screen.getByText('Convenient Product Ordering')).toBeInTheDocument();

    // Unauthenticated Explore Products prompts to sign in
    fireEvent.click(screen.getByRole('button', { name: 'Explore Products' }));
    expect(screen.getByText('Sign in required to browse live seller listings')).toBeInTheDocument();

    // Contact form validation & submission
    fireEvent.click(screen.getByRole('button', { name: 'Send Message' }));
    expect(screen.getByText('Please enter your name.')).toBeInTheDocument();
    fireEvent.change(screen.getByLabelText('Name'), { target: { value: 'Abebe' } });
    fireEvent.change(screen.getByLabelText('Email'), { target: { value: 'abebe@example.com' } });
    fireEvent.change(screen.getByLabelText('Subject'), { target: { value: 'Wholesale inquiry' } });
    fireEvent.change(screen.getByLabelText('Message'), { target: { value: 'Interested in ordering white teff.' } });
    fireEvent.click(screen.getByRole('button', { name: 'Send Message' }));
    expect(screen.getByRole('status')).toHaveTextContent('Thank you, Abebe.');

    // Sign In link navigates to existing login page
    fireEvent.click(screen.getAllByRole('link', { name: 'Sign In' })[0]);
    expect(screen.getByRole('heading', { name: 'AgriLink Sign In' })).toBeInTheDocument();
  });

  it('Protected routes remain inaccessible without authentication', () => {
    mockMatchMedia(false);
    render(
      <MemoryRouter initialEntries={['/products']}>
        <AuthProvider>
          <BasketProvider>
            <AppRoutes />
          </BasketProvider>
        </AuthProvider>
      </MemoryRouter>
    );
    expect(screen.getByRole('heading', { name: 'AgriLink Sign In' })).toBeInTheDocument();
  });
});
