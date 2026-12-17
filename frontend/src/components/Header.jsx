import { Bell, LogOut, Menu } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

export default function Header({ title, onMenuClick }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="h-16 bg-surface border-b border-slate-200/80 px-4 sm:px-6 flex items-center justify-between sticky top-0 z-20">
      <div className="flex items-center gap-3">
        <button
          onClick={onMenuClick}
          className="lg:hidden p-2 rounded-xl text-muted hover:text-ink hover:bg-slate-100"
        >
          <Menu className="w-5 h-5" />
        </button>
        <div>
          <h1 className="text-lg font-semibold text-ink">{title}</h1>
        </div>
      </div>

      <div className="flex items-center gap-3">
        <button className="p-2 rounded-xl text-muted hover:text-ink hover:bg-slate-100 relative">
          <Bell className="w-5 h-5" />
          <span className="w-2 h-2 bg-accent rounded-full absolute top-2 right-2" />
        </button>

        <div className="hidden sm:flex flex-col items-end">
          <span className="text-sm font-semibold text-ink">{user?.fullName}</span>
          <span className="text-xs text-muted">{user?.role}</span>
        </div>

        <button
          onClick={handleLogout}
          title="Logout"
          className="flex items-center gap-1.5 px-3 py-2 rounded-xl text-sm font-medium text-red-600 hover:bg-red-50 transition-colors"
        >
          <LogOut className="w-4 h-4" />
          <span className="hidden sm:inline">Logout</span>
        </button>
      </div>
    </header>
  );
}
