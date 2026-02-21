import { useState, useEffect } from 'react';
import { Table, Tag, Button, Space, Input, Popconfirm, message } from 'antd';
import { DeleteOutlined, EyeOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { getClients, deleteClient } from '../services/api';

const statusColors = { INTAKE: 'blue', IN_REVIEW: 'orange', COMPLETE: 'green' };

export default function Clients() {
  const [clients, setClients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const navigate = useNavigate();

  const loadClients = async () => {
    setLoading(true);
    try {
      const res = await getClients({ search: search || undefined });
      setClients(res.data);
    } catch {
      message.error('Failed to load clients');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadClients(); }, [search]);

  const handleDelete = async (id) => {
    try {
      await deleteClient(id);
      message.success('Client deleted');
      loadClients();
    } catch {
      message.error('Failed to delete client');
    }
  };

  const columns = [
    { title: 'Name', key: 'name', render: (_, r) => `${r.firstName} ${r.lastName}` },
    { title: 'Email', dataIndex: 'email', key: 'email' },
    { title: 'Tax Year', dataIndex: 'taxYear', key: 'taxYear' },
    {
      title: 'Status', dataIndex: 'status', key: 'status',
      render: (s) => <Tag color={statusColors[s]}>{s}</Tag>,
    },
    {
      title: 'Actions', key: 'actions',
      render: (_, r) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => navigate(`/review/${r.id}`)}>View</Button>
          <Button type="link" icon={<EyeOutlined />} onClick={() => navigate(`/upload/${r.id}`)}>Upload</Button>
          <Popconfirm title="Delete this client?" onConfirm={() => handleDelete(r.id)}>
            <Button danger type="link" icon={<DeleteOutlined />}>Delete</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Space style={{ marginBottom: 16, width: '100%', justifyContent: 'space-between' }}>
        <Input.Search placeholder="Search clients..." allowClear onSearch={setSearch} style={{ width: 300 }} />
        <Button type="primary" onClick={() => navigate('/register')}>Register New Client</Button>
      </Space>
      <Table dataSource={clients} columns={columns} rowKey="id" loading={loading} />
    </div>
  );
}
