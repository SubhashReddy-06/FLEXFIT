import { useEffect, useState } from 'react';
import { CalendarCheck } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DataTable from '../../components/DataTable';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

export default function MemberAttendancePage() {
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { showToast } = useToast();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/attendance/my');
      setRecords(res.data.data || []);
    } catch (err) {
      setError(err.message || 'Failed to load attendance');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleCheckIn = async () => {
    try {
      await axiosClient.post('/attendance/check-in', {});
      showToast('Checked in for today!');
      load();
    } catch (err) {
      showToast(err.message || 'Check-in failed', 'error');
    }
  };

  const columns = [
    { key: 'attendanceDate', label: 'Date' },
    { key: 'checkInTime', label: 'Check-In Time' },
    { key: 'status', label: 'Status', render: (r) => <StatusBadge status={r.status} /> },
  ];

  return (
    <DashboardLayout title="My Attendance">
      <div className="flex justify-end mb-5">
        <button
          onClick={handleCheckIn}
          className="inline-flex items-center gap-2 px-4 py-2 bg-accent text-white text-sm font-medium rounded-xl hover:bg-green-600"
        >
          <CalendarCheck className="w-4 h-4" /> Check In Today
        </button>
      </div>
      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <DataTable columns={columns} data={records} emptyTitle="No attendance history yet" />
      )}
    </DashboardLayout>
  );
}
