import { useEffect, useRef, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function getInitials(name, email) {
  const source = (name || '').trim();
  if (source) {
    const parts = source.split(/\s+/).filter(Boolean);
    if (parts.length >= 2) {
      return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
    }
    return parts[0].slice(0, 2).toUpperCase();
  }
  const mail = (email || '').trim();
  return mail ? mail[0].toUpperCase() : 'U';
}

export function UserProfileDropdown() {
  const { user, role, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [open, setOpen] = useState(false);
  const containerRef = useRef(null);

  const displayName = user?.fullName || user?.email || 'Account';
  const initials = getInitials(user?.fullName, user?.email);

  useEffect(() => {
    setOpen(false);
  }, [location.pathname]);

  useEffect(() => {
    if (!open) return;

    const handleOutsideClick = (e) => {
      if (containerRef.current && !containerRef.current.contains(e.target)) {
        setOpen(false);
      }
    };

    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        setOpen(false);
      }
    };

    document.addEventListener('mousedown', handleOutsideClick);
    document.addEventListener('keydown', handleKeyDown);
    return () => {
      document.removeEventListener('mousedown', handleOutsideClick);
      document.removeEventListener('keydown', handleKeyDown);
    };
  }, [open]);

  const handleSignOut = () => {
    setOpen(false);
    logout();
    navigate('/', { replace: true });
  };

  return (
    <div className="profile-dropdown" ref={containerRef}>
      <button
        type="button"
        className="profile-trigger"
        onClick={() => setOpen((prev) => !prev)}
        aria-haspopup="menu"
        aria-expanded={open}
        aria-controls="user-profile-menu"
        aria-label={`User menu for ${displayName}`}
      >
        {user?.avatarUrl ? (
          <img src={user.avatarUrl} alt={displayName} className="profile-avatar-img" />
        ) : (
          <span className="profile-avatar" aria-hidden="true">
            {initials}
          </span>
        )}
        <span className="profile-name">{displayName}</span>
        <svg
          className={`profile-chevron${open ? ' is-open' : ''}`}
          width="14"
          height="14"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2.4"
          strokeLinecap="round"
          strokeLinejoin="round"
          aria-hidden="true"
        >
          <polyline points="6 9 12 15 18 9" />
        </svg>
      </button>

      <div
        id="user-profile-menu"
        role="menu"
        aria-hidden={!open}
        className={`profile-menu${open ? ' is-open' : ''}`}
      >
        <div className="profile-menu-header">
          <div className="profile-menu-name">{displayName}</div>
          {user?.email ? <div className="profile-menu-email">{user.email}</div> : null}
          {role ? <span className="profile-menu-role">{role}</span> : null}
        </div>
        <hr className="profile-menu-divider" />
        <button
          type="button"
          role="menuitem"
          className="profile-menu-item profile-signout-btn"
          onClick={handleSignOut}
          tabIndex={open ? 0 : -1}
        >
          <svg
            width="16"
            height="16"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2.2"
            strokeLinecap="round"
            strokeLinejoin="round"
            aria-hidden="true"
          >
            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
            <polyline points="16 17 21 12 16 7" />
            <line x1="21" y1="12" x2="9" y2="12" />
          </svg>
          <span>Sign Out</span>
        </button>
      </div>
    </div>
  );
}
