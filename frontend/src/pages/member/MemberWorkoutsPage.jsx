import { useEffect, useState } from 'react';
import { CheckCircle2 } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DataTable from '../../components/DataTable';
import StatusBadge from '../../components/StatusBadge';
import ProgressBar from '../../components/ProgressBar';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function MemberWorkoutsPage() {
  const [workouts, setWorkouts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/workouts/my');
      setWorkouts(res.data.data || []);
    } catch (err) {
      setError(err.message || 'Failed to load workouts');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const markCompleted = async (id) => {
    try {
      await axiosClient.patch(`/workouts/my/${id}`, { status: 'COMPLETED', completionPercentage: 100 });
      showToast('Workout marked as completed!');
      load();
    } catch (err) {
      showToast(err.message || 'Failed to update workout', 'error');
    }
  };

  const columns = [
    { key: 'workoutPlanTitle', label: 'Workout Plan' },
    { key: 'difficulty', label: 'Difficulty', render: (r) => <StatusBadge status={r.difficulty} /> },
    { key: 'duration', label: 'Duration', render: (r) => `${r.duration} min` },
    { key: 'assignedDate', label: 'Assigned Date' },
    {
      key: 'completionPercentage',
      label: 'Progress',
      render: (r) => (
        <div className="w-32">
          <ProgressBar value={r.completionPercentage} />
        </div>
      ),
    },
    { key: 'status', label: 'Status', render: (r) => <StatusBadge status={r.status} /> },
    {
      key: 'actions',
      label: 'Action',
      render: (r) =>
        r.status !== 'COMPLETED' ? (
          <button
            onClick={() => markCompleted(r.id)}
            className="inline-flex items-center gap-1.5 px-3 py-1 text-xs font-medium bg-accent text-white rounded-lg hover:bg-green-600 transition-colors"
          >
            <CheckCircle2 className="w-3.5 h-3.5" /> Complete
          </button>
        ) : (
          <span className="text-xs text-muted">Done</span>
        ),
    },
  ];

  return (
    <DashboardLayout title="My Workouts">
      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <DataTable columns={columns} data={workouts} emptyTitle="No workouts assigned yet" />
      )}
    </DashboardLayout>
  );
}
