import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function homeRouteForRole(role) {
  if (role === 'SELLER') return '/seller/dashboard';
  if (role === 'ADMIN') return '/admin/categories';
  return '/products';
}

export function ProtectedRoute({ allowedRoles, children }) {
  const { isAuthenticated, role } = useAuth();
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }
  if (allowedRoles && !allowedRoles.includes(role)) {
    return <Navigate to={homeRouteForRole(role)} replace />;
  }
  return children;
}
