import { useEffect, useState } from 'react';
import { CreditCard, DollarSign, CheckCircle2, XCircle } from 'lucide-react';
import DashboardLayout from '../../components/DashboardLayout';
import DashboardCard from '../../components/DashboardCard';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorState from '../../components/ErrorState';
import axiosClient from '../../api/axiosClient';

export default function AdminReportsPage() {
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await axiosClient.get('/memberships/report');
      setReport(res.data.data);
    } catch (err) {
      setError(err.message || 'Failed to load reports');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  return (
    <DashboardLayout title="Platform Reports">
      {loading ? <LoadingSpinner size="lg" /> : error ? <ErrorState message={error} onRetry={load} /> : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          <DashboardCard title="Total Memberships" value={report?.totalMemberships ?? 0} icon={CreditCard} accent="blue" />
          <DashboardCard title="Active Memberships" value={report?.activeMemberships ?? 0} icon={CheckCircle2} accent="green" />
          <DashboardCard title="Expired Memberships" value={report?.expiredMemberships ?? 0} icon={XCircle} accent="navy" />
          <DashboardCard
            title="Recorded Revenue"
            value={`$${Number(report?.totalRecordedRevenue || 0).toFixed(2)}`}
            icon={DollarSign}
            accent="green"
          />
        </div>
      )}
    </DashboardLayout>
  );
}
