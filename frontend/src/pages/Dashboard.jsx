import { useState, useEffect } from 'react';
import { Card, Table, Tag, Input, Select, Row, Col, Statistic, Space, Button, message, Spin } from 'antd';
import { TeamOutlined, FileOutlined, ClockCircleOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { BarChart, Bar, PieChart, Pie, Cell, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend } from 'recharts';
import { useNavigate } from 'react-router-dom';
import { getDashboardStats, getClients } from '../services/api';

const statusColors = { INTAKE: 'blue', IN_REVIEW: 'orange', COMPLETE: 'green' };
const CHART_COLORS = ['#1890ff', '#52c41a', '#faad14', '#f5222d', '#722ed1', '#13c2c2', '#eb2f96'];

const typeLabels = {
  FORM_1040: '1040', W2: 'W-2', '1099_MISC': '1099-MISC',
  '1099_NEC': '1099-NEC', '1099_INT': '1099-INT', '1099_DIV': '1099-DIV', OTHER: 'Other',
};

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [clients, setClients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState(null);
  const [yearFilter, setYearFilter] = useState(null);
  const [search, setSearch] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    loadData();
  }, [statusFilter, yearFilter, search]);

  const loadData = async () => {
    try {
      const [statsRes, clientsRes] = await Promise.all([
        getDashboardStats(),
        getClients({
          status: statusFilter || undefined,
          taxYear: yearFilter || undefined,
          search: search || undefined,
        }),
      ]);
      setStats(statsRes.data);
      setClients(clientsRes.data);
    } catch {
      message.error('Failed to load dashboard data');
    } finally {
      setLoading(false);
    }
  };

  const columns = [
    {
      title: 'Name', key: 'name',
      render: (_, r) => `${r.firstName} ${r.lastName}`,
      sorter: (a, b) => a.lastName.localeCompare(b.lastName),
    },
    { title: 'Email', dataIndex: 'email', key: 'email' },
    { title: 'Tax Year', dataIndex: 'taxYear', key: 'taxYear', sorter: (a, b) => a.taxYear - b.taxYear },
    {
      title: 'Status', dataIndex: 'status', key: 'status',
      render: (s) => <Tag color={statusColors[s]}>{s}</Tag>,
    },
    {
      title: 'Updated', dataIndex: 'updatedAt', key: 'updatedAt',
      render: (d) => d ? new Date(d).toLocaleDateString() : '-',
      sorter: (a, b) => new Date(a.updatedAt) - new Date(b.updatedAt),
    },
    {
      title: 'Actions', key: 'actions',
      render: (_, r) => <Button type="link" onClick={() => navigate(`/review/${r.id}`)}>View</Button>,
    },
  ];

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '100px auto' }} />;

  const docsByType = (stats?.documentsByType || []).map((d) => ({
    name: typeLabels[d.documentType] || d.documentType,
    count: d.count,
  }));

  const clientsByStatus = Object.entries(statusColors).map(([status, color]) => ({
    name: status,
    value: clients.filter((c) => c.status === status).length,
    color,
  })).filter((d) => d.value > 0);

  return (
    <div>
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={12} sm={6}>
          <Card><Statistic title="Total Clients" value={stats?.totalClients || 0} prefix={<TeamOutlined />} /></Card>
        </Col>
        <Col xs={12} sm={6}>
          <Card><Statistic title="Pending Review" value={stats?.pendingReview || 0} prefix={<ClockCircleOutlined />} valueStyle={{ color: '#faad14' }} /></Card>
        </Col>
        <Col xs={12} sm={6}>
          <Card><Statistic title="Completed" value={stats?.completed || 0} prefix={<CheckCircleOutlined />} valueStyle={{ color: '#52c41a' }} /></Card>
        </Col>
        <Col xs={12} sm={6}>
          <Card><Statistic title="Total Documents" value={stats?.totalDocuments || 0} prefix={<FileOutlined />} /></Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={24} md={12}>
          <Card title="Documents by Type">
            <ResponsiveContainer width="100%" height={250}>
              <BarChart data={docsByType}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="count" fill="#1890ff" />
              </BarChart>
            </ResponsiveContainer>
          </Card>
        </Col>
        <Col xs={24} md={12}>
          <Card title="Clients by Status">
            <ResponsiveContainer width="100%" height={250}>
              <PieChart>
                <Pie data={clientsByStatus} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={80} label>
                  {clientsByStatus.map((entry, i) => (
                    <Cell key={i} fill={CHART_COLORS[i % CHART_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>

      <Card title="All Clients">
        <Space style={{ marginBottom: 16 }}>
          <Input.Search placeholder="Search by name or email" allowClear onSearch={setSearch} style={{ width: 250 }} />
          <Select placeholder="Status" allowClear onChange={setStatusFilter} style={{ width: 150 }}>
            <Select.Option value="INTAKE">Intake</Select.Option>
            <Select.Option value="IN_REVIEW">In Review</Select.Option>
            <Select.Option value="COMPLETE">Complete</Select.Option>
          </Select>
          <Select placeholder="Tax Year" allowClear onChange={setYearFilter} style={{ width: 120 }}>
            {[2026, 2025, 2024, 2023, 2022].map((y) => (
              <Select.Option key={y} value={y}>{y}</Select.Option>
            ))}
          </Select>
        </Space>
        <Table dataSource={clients} columns={columns} rowKey="id" />
      </Card>
    </div>
  );
}
