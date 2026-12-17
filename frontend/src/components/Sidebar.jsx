import { NavLink } from 'react-router-dom';
import {
  Activity,
  Award,
  BarChart3,
  CalendarCheck,
  CreditCard,
  Dumbbell,
  LayoutDashboard,
  MessageSquare,
  Shield,
  UserCheck,
  Users,
  Utensils,
  User,
  ChevronLeft,
  ChevronRight,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const NAV_BY_ROLE = {
  ADMIN: [
    { to: '/admin', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/admin/members', label: 'Manage Members', icon: Users },
    { to: '/admin/trainers', label: 'Manage Trainers', icon: UserCheck },
    { to: '/admin/workouts', label: 'Workout Plans', icon: Dumbbell },
    { to: '/admin/memberships', label: 'Memberships', icon: CreditCard },
    { to: '/admin/attendance', label: 'Attendance', icon: CalendarCheck },
    { to: '/admin/reports', label: 'Reports', icon: BarChart3 },
  ],
  TRAINER: [
    { to: '/trainer', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/trainer/members', label: 'My Members', icon: Users },
    { to: '/trainer/workouts', label: 'Workout Plans', icon: Dumbbell },
    { to: '/trainer/nutrition', label: 'Nutrition Plans', icon: Utensils },
    { to: '/trainer/attendance', label: 'Attendance', icon: CalendarCheck },
    { to: '/trainer/feedback', label: 'Feedback', icon: MessageSquare },
    { to: '/trainer/profile', label: 'Profile', icon: User },
  ],
  MEMBER: [
    { to: '/member', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/member/workouts', label: 'My Workouts', icon: Dumbbell },
    { to: '/member/nutrition', label: 'Nutrition', icon: Utensils },
    { to: '/member/progress', label: 'Progress Tracking', icon: Activity },
    { to: '/member/attendance', label: 'Attendance', icon: CalendarCheck },
    { to: '/member/membership', label: 'Membership', icon: Award },
    { to: '/member/feedback', label: 'Trainer Feedback', icon: MessageSquare },
    { to: '/member/profile', label: 'My Profile', icon: User },
  ],
};

export default function Sidebar({ collapsed, setCollapsed, mobileOpen, setMobileOpen }) {
  const { user } = useAuth();
  const items = NAV_BY_ROLE[user?.role] || [];

  return (
    <>
      {mobileOpen && (
        <div
          className="fixed inset-0 z-30 bg-slate-900/50 lg:hidden"
          onClick={() => setMobileOpen(false)}
        />
      )}

      <aside
        className={`fixed lg:static inset-y-0 left-0 z-40 flex flex-col bg-primary text-white transition-all duration-300 ${
          collapsed ? 'w-20' : 'w-64'
        } ${mobileOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'}`}
      >
        <div className="flex items-center justify-between h-16 px-4 border-b border-white/10">
          <div className="flex items-center gap-2.5 overflow-hidden">
            <div className="p-2 rounded-xl bg-accent/20 text-accent shrink-0">
              <Shield className="w-5 h-5" />
            </div>
            {!collapsed && (
              <span className="text-lg font-bold tracking-tight whitespace-nowrap">
                Flex<span className="text-accent">Fit</span>
              </span>
            )}
          </div>
          <button
            onClick={() => setCollapsed(!collapsed)}
            className="hidden lg:flex p-1.5 rounded-lg text-slate-300 hover:text-white hover:bg-white/10 transition-colors"
          >
            {collapsed ? <ChevronRight className="w-4 h-4" /> : <ChevronLeft className="w-4 h-4" />}
          </button>
        </div>

        <nav className="flex-1 overflow-y-auto py-4 px-3 space-y-1">
          {items.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                onClick={() => setMobileOpen(false)}
                className={({ isActive }) =>
                  `flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-all ${
                    isActive
                      ? 'bg-secondary text-white shadow-sm'
                      : 'text-slate-300 hover:text-white hover:bg-white/10'
                  }`
                }
              >
                <Icon className="w-5 h-5 shrink-0" />
                {!collapsed && <span className="truncate">{item.label}</span>}
              </NavLink>
            );
          })}
        </nav>

        {!collapsed && (
          <div className="p-4 border-t border-white/10 text-xs text-slate-400">
            FlexFit SaaS v1.0
          </div>
        )}
      </aside>
    </>
  );
}
