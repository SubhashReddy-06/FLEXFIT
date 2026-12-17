import { useEffect, useState } from 'react';
import { Activity, Award, Flame, Scale } from 'lucide-react';
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
} from 'recharts';
import DashboardLayout from '../../components/DashboardLayout';
import DashboardCard from '../../components/DashboardCard';
import ChartCard from '../../components/ChartCard';
import ProgressRing from '../../components/ProgressRing';
import ProgressBar from '../../components/ProgressBar';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import { useAuth } from '../../context/AuthContext';
import axiosClient from '../../api/axiosClient';

export default function MemberDashboard() {
  const { user } = useAuth();
  const [dash, setDash] = useState(null);
  const [progress, setProgress] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const [dRes, pRes] = await Promise.all([
        axiosClient.get('/dashboard/member'),
        axiosClient.get('/progress/my'),
      ]);
      setDash(dRes.data.data);
      const history = (pRes.data.data?.history || []).slice().reverse();
      setProgress(history);
    } catch (err) {
      setError(err.message || 'Failed to load member dashboard');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  if (loading) {
    return (
      <DashboardLayout title="Member Dashboard">
        <LoadingSpinner size="lg" />
      </DashboardLayout>
    );
  }

  if (error) {
    return (
      <DashboardLayout title="Member Dashboard">
        <ErrorState message={error} onRetry={load} />
      </DashboardLayout>
    );
  }

  const workoutPct =
    dash?.assignedWorkoutsCount > 0
      ? Math.round((dash.completedWorkoutsCount / dash.assignedWorkoutsCount) * 100)
      : 0;

  return (
    <DashboardLayout title="Member Dashboard">
      <div className="bg-primary text-white rounded-2xl p-6 mb-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4 shadow-sm">
        <div>
          <h2 className="text-xl font-bold">Welcome back, {user?.fullName}!</h2>
          <p className="text-slate-300 text-sm mt-1">
            Stay consistent — your fitness journey is tracked in real time.
          </p>
        </div>
        <div className="flex items-center gap-3">
          <span className="text-xs text-slate-300">Membership:</span>
          <StatusBadge status={dash?.membershipStatus || 'NONE'} />
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5 mb-6">
        <DashboardCard
          title="Current Weight"
          value={dash?.currentWeight ? `${dash.currentWeight} kg` : 'Not set'}
          icon={Scale}
          accent="blue"
        />
        <DashboardCard
          title="BMI"
          value={dash?.currentBmi ? `${dash.currentBmi}` : 'N/A'}
          subtitle={dash?.bmiCategory || 'Update profile to calculate'}
          icon={Activity}
          accent="green"
        />
        <DashboardCard
          title="Calories Today"
          value={`${dash?.todayCaloriesConsumed ?? 0} kcal`}
          subtitle={dash?.dailyCalorieTarget ? `Target: ${dash.dailyCalorieTarget} kcal` : 'No target set'}
          icon={Flame}
          accent="navy"
        />
        <DashboardCard
          title="Attendance Days"
          value={dash?.totalAttendanceDays ?? 0}
          subtitle={`Plan: ${dash?.activeMembershipPlan || 'None'}`}
          icon={Award}
          accent="green"
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <ChartCard title="Weight Progression" subtitle="Historical weight (kg)" className="lg:col-span-2">
          <div className="h-64">
            {progress.length === 0 ? (
              <div className="h-full flex items-center justify-center text-sm text-muted">
                No weight records yet. Log your weight in Progress Tracking.
              </div>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={progress}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                  <XAxis dataKey="recordedDate" tick={{ fontSize: 12 }} />
                  <YAxis domain={['auto', 'auto']} tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Line type="monotone" dataKey="weight" stroke="#2563EB" strokeWidth={2.5} dot={{ r: 4 }} />
                </LineChart>
              </ResponsiveContainer>
            )}
          </div>
        </ChartCard>

        <ChartCard title="Goals & Completion" subtitle="Workouts & Daily Calories">
          <div className="flex flex-col items-center justify-center space-y-6 py-4">
            <ProgressRing value={workoutPct} size={110} strokeWidth={10} label="Workouts Completed" />
            <ProgressBar
              value={dash?.todayCaloriesConsumed || 0}
              max={dash?.dailyCalorieTarget || 2200}
              label="Daily Calorie Intake"
            />
          </div>
        </ChartCard>
      </div>
    </DashboardLayout>
  );
}
