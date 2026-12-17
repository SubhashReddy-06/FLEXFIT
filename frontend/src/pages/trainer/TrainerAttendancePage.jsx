import { useEffect, useState } from 'react';
import { CalendarCheck } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DashboardCard from '../../components/DashboardCard';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';

export default function TrainerAttendancePage() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/attendance/stats');
      setStats(res.data.data);
    } catch (err) {
      setError(err.message || 'Failed to load attendance stats');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  return (
    <DashboardLayout title="Daily Attendance Overview">
      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          <DashboardCard title="Date" value={stats?.date || 'Today'} icon={CalendarCheck} accent="navy" />
          <DashboardCard title="Present" value={stats?.totalPresent ?? 0} icon={CalendarCheck} accent="green" />
          <DashboardCard title="Late" value={stats?.totalLate ?? 0} icon={CalendarCheck} accent="blue" />
          <DashboardCard title="Total Records" value={stats?.totalRecords ?? 0} icon={CalendarCheck} accent="blue" />
        </div>
      )}
    </DashboardLayout>
  );
}
