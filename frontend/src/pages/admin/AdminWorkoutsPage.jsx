import { useEffect, useState } from 'react';
import DashboardLayout from '../../components/DashboardLayout';
import DataTable from '../../components/DataTable';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';

export default function AdminWorkoutsPage() {
  const [plans, setPlans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/admin/workouts?page=0&size=50');
      setPlans(res.data.data?.content || []);
    } catch (err) {
      setError(err.message || 'Failed to load workout plans');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const columns = [
    { key: 'title', label: 'Title' },
    { key: 'trainerName', label: 'Trainer' },
    { key: 'difficulty', label: 'Difficulty', render: (r) => <StatusBadge status={r.difficulty} /> },
    { key: 'duration', label: 'Duration', render: (r) => `${r.duration} min` },
  ];

  return (
    <DashboardLayout title="All Workout Plans">
      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <DataTable columns={columns} data={plans} emptyTitle="No workout plans found" />
      )}
    </DashboardLayout>
  );
}
