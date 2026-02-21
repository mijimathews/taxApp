import { useState, useEffect, useCallback } from 'react';
import { useParams } from 'react-router-dom';
import { Card, Table, Tag, Button, Space, message, Spin, Typography } from 'antd';
import { UploadOutlined, DeleteOutlined, CheckCircleOutlined, CloseCircleOutlined, LoadingOutlined } from '@ant-design/icons';
import { useDropzone } from 'react-dropzone';
import { getClient, uploadDocument, getClientDocuments, deleteDocument, updateClient } from '../services/api';

const { Title, Text } = Typography;

const statusColors = { PENDING: 'processing', EXTRACTED: 'success', FAILED: 'error', REVIEWED: 'cyan' };
const typeLabels = {
  FORM_1040: '1040', W2: 'W-2', '1099_MISC': '1099-MISC',
  '1099_NEC': '1099-NEC', '1099_INT': '1099-INT', '1099_DIV': '1099-DIV', OTHER: 'Other',
};

export default function Upload() {
  const { clientId } = useParams();
  const [client, setClient] = useState(null);
  const [documents, setDocuments] = useState([]);
  const [uploading, setUploading] = useState(false);
  const [loading, setLoading] = useState(true);

  const loadData = useCallback(async () => {
    try {
      const [clientRes, docsRes] = await Promise.all([
        getClient(clientId),
        getClientDocuments(clientId),
      ]);
      setClient(clientRes.data.client);
      setDocuments(docsRes.data);
    } catch {
      message.error('Failed to load client data');
    } finally {
      setLoading(false);
    }
  }, [clientId]);

  useEffect(() => { loadData(); }, [loadData]);

  const onDrop = useCallback(async (acceptedFiles) => {
    setUploading(true);
    for (const file of acceptedFiles) {
      try {
        await uploadDocument(clientId, file);
        message.success(`${file.name} uploaded and processed`);
      } catch {
        message.error(`Failed to upload ${file.name}`);
      }
    }
    setUploading(false);
    loadData();
  }, [clientId, loadData]);

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept: { 'application/pdf': ['.pdf'] },
    maxSize: 10 * 1024 * 1024,
  });

  const handleDelete = async (id) => {
    try {
      await deleteDocument(id);
      message.success('Document deleted');
      loadData();
    } catch {
      message.error('Failed to delete document');
    }
  };

  const handleSubmitForReview = async () => {
    try {
      await updateClient(clientId, { status: 'IN_REVIEW' });
      message.success('Submitted for review');
      loadData();
    } catch {
      message.error('Failed to submit for review');
    }
  };

  const columns = [
    { title: 'File Name', dataIndex: 'fileName', key: 'fileName' },
    {
      title: 'Document Type', dataIndex: 'documentType', key: 'documentType',
      render: (t) => <Tag color="blue">{typeLabels[t] || t}</Tag>,
    },
    {
      title: 'Extraction Status', dataIndex: 'extractionStatus', key: 'extractionStatus',
      render: (s) => <Tag color={statusColors[s]}>{s}</Tag>,
    },
    {
      title: 'Uploaded', dataIndex: 'uploadedAt', key: 'uploadedAt',
      render: (d) => d ? new Date(d).toLocaleDateString() : '-',
    },
    {
      title: 'Actions', key: 'actions',
      render: (_, record) => (
        <Button danger icon={<DeleteOutlined />} size="small" onClick={() => handleDelete(record.id)}>Delete</Button>
      ),
    },
  ];

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '100px auto' }} />;

  return (
    <div>
      <Card style={{ marginBottom: 24 }}>
        <Title level={4}>{client?.firstName} {client?.lastName}</Title>
        <Space>
          <Text>Email: {client?.email}</Text>
          <Text>Tax Year: {client?.taxYear}</Text>
          <Tag color={client?.status === 'INTAKE' ? 'blue' : client?.status === 'IN_REVIEW' ? 'orange' : 'green'}>
            {client?.status}
          </Tag>
        </Space>
      </Card>

      <Card style={{ marginBottom: 24 }}>
        <div
          {...getRootProps()}
          style={{
            border: '2px dashed #d9d9d9',
            borderRadius: 8,
            padding: 40,
            textAlign: 'center',
            cursor: 'pointer',
            background: isDragActive ? '#e6f7ff' : '#fafafa',
          }}
        >
          <input {...getInputProps()} />
          {uploading ? (
            <Space direction="vertical">
              <LoadingOutlined style={{ fontSize: 32 }} />
              <Text>Processing uploads...</Text>
            </Space>
          ) : (
            <Space direction="vertical">
              <UploadOutlined style={{ fontSize: 32, color: '#1890ff' }} />
              <Text>{isDragActive ? 'Drop PDF files here' : 'Drag & drop PDF files here, or click to select'}</Text>
              <Text type="secondary">Max file size: 10MB. PDF files only.</Text>
            </Space>
          )}
        </div>
      </Card>

      <Card
        title={`Uploaded Documents (${documents.length})`}
        extra={
          client?.status === 'INTAKE' && documents.length > 0 && (
            <Button type="primary" icon={<CheckCircleOutlined />} onClick={handleSubmitForReview}>
              Submit for Review
            </Button>
          )
        }
      >
        <Table dataSource={documents} columns={columns} rowKey="id" pagination={false} />
      </Card>
    </div>
  );
}
