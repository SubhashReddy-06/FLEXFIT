import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import ProtectedRoute from './components/ProtectedRoute';

import LoginPage from './pages/LoginPage';

import AdminDashboard from './pages/admin/AdminDashboard';
import AdminUsersPage from './pages/admin/AdminUsersPage';
import AdminWorkoutsPage from './pages/admin/AdminWorkoutsPage';
import AdminMembershipsPage from './pages/admin/AdminMembershipsPage';
import AdminAttendancePage from './pages/admin/AdminAttendancePage';
import AdminReportsPage from './pages/admin/AdminReportsPage';

import TrainerDashboard from './pages/trainer/TrainerDashboard';
import TrainerWorkoutsPage from './pages/trainer/TrainerWorkoutsPage';
import TrainerNutritionPage from './pages/trainer/TrainerNutritionPage';
import TrainerProfilePage from './pages/trainer/TrainerProfilePage';
import TrainerAttendancePage from './pages/trainer/TrainerAttendancePage';

import MemberDashboard from './pages/member/MemberDashboard';
import MemberWorkoutsPage from './pages/member/MemberWorkoutsPage';
import MemberNutritionPage from './pages/member/MemberNutritionPage';
import MemberProgressPage from './pages/member/MemberProgressPage';
import MemberAttendancePage from './pages/member/MemberAttendancePage';
import MemberMembershipPage from './pages/member/MemberMembershipPage';
import FeedbackPage from './pages/member/FeedbackPage';
import MemberProfilePage from './pages/member/MemberProfilePage';

export default function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />

            {/* Admin Routes */}
            <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
              <Route path="/admin" element={<AdminDashboard />} />
              <Route path="/admin/members" element={<AdminUsersPage mode="members" />} />
              <Route path="/admin/trainers" element={<AdminUsersPage mode="trainers" />} />
              <Route path="/admin/workouts" element={<AdminWorkoutsPage />} />
              <Route path="/admin/memberships" element={<AdminMembershipsPage />} />
              <Route path="/admin/attendance" element={<AdminAttendancePage />} />
              <Route path="/admin/reports" element={<AdminReportsPage />} />
            </Route>

            {/* Trainer Routes */}
            <Route element={<ProtectedRoute allowedRoles={['TRAINER']} />}>
              <Route path="/trainer" element={<TrainerDashboard />} />
              <Route path="/trainer/members" element={<TrainerDashboard />} />
              <Route path="/trainer/workouts" element={<TrainerWorkoutsPage />} />
              <Route path="/trainer/nutrition" element={<TrainerNutritionPage />} />
              <Route path="/trainer/attendance" element={<TrainerAttendancePage />} />
              <Route path="/trainer/feedback" element={<FeedbackPage />} />
              <Route path="/trainer/profile" element={<TrainerProfilePage />} />
            </Route>

            {/* Member Routes */}
            <Route element={<ProtectedRoute allowedRoles={['MEMBER']} />}>
              <Route path="/member" element={<MemberDashboard />} />
              <Route path="/member/workouts" element={<MemberWorkoutsPage />} />
              <Route path="/member/nutrition" element={<MemberNutritionPage />} />
              <Route path="/member/progress" element={<MemberProgressPage />} />
              <Route path="/member/attendance" element={<MemberAttendancePage />} />
              <Route path="/member/membership" element={<MemberMembershipPage />} />
              <Route path="/member/feedback" element={<FeedbackPage />} />
              <Route path="/member/profile" element={<MemberProfilePage />} />
            </Route>

            <Route path="*" element={<Navigate to="/login" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ToastProvider>
  );
}
