import { useEffect, useState } from 'react';
import DashboardLayout from '../../components/DashboardLayout';
import DataTable from '../../components/DataTable';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';

export default function MemberMembershipPage() {
  const [memberships, setMemberships] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/memberships/my');
      setMemberships(res.data.data || []);
    } catch (err) {
      setError(err.message || 'Failed to load memberships');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const columns = [
    { key: 'planName', label: 'Plan Name' },
    { key: 'startDate', label: 'Start Date' },
    { key: 'endDate', label: 'End Date' },
    { key: 'amount', label: 'Amount', render: (r) => `$${Number(r.amount).toFixed(2)}` },
    { key: 'status', label: 'Status', render: (r) => <StatusBadge status={r.status} /> },
  ];

  return (
    <DashboardLayout title="My Membership">
      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <DataTable columns={columns} data={memberships} emptyTitle="No memberships found" />
      )}
    </DashboardLayout>
  );
}
