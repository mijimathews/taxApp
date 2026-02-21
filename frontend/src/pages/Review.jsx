import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { Card, Collapse, Tag, Table, Input, Button, Space, message, Spin, Typography, Descriptions } from 'antd';
import { CheckCircleOutlined } from '@ant-design/icons';
import { getClient, getClientDocuments, reviewDocument, updateClient } from '../services/api';

const { Title, Text } = Typography;
const { TextArea } = Input;

const statusColors = { INTAKE: 'blue', IN_REVIEW: 'orange', COMPLETE: 'green' };
const extractionColors = { PENDING: 'processing', EXTRACTED: 'success', FAILED: 'error', REVIEWED: 'cyan' };
const typeLabels = {
  FORM_1040: '1040', W2: 'W-2', '1099_MISC': '1099-MISC',
  '1099_NEC': '1099-NEC', '1099_INT': '1099-INT', '1099_DIV': '1099-DIV', OTHER: 'Other',
};

export default function Review() {
  const { clientId } = useParams();
  const [client, setClient] = useState(null);
  const [documents, setDocuments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [reviewNotes, setReviewNotes] = useState({});

  const loadData = async () => {
    try {
      const [clientRes, docsRes] = await Promise.all([
        getClient(clientId),
        getClientDocuments(clientId),
      ]);
      setClient(clientRes.data.client);
      setDocuments(docsRes.data);
      const notes = {};
      docsRes.data.forEach((d) => { notes[d.id] = d.reviewNotes || ''; });
      setReviewNotes(notes);
    } catch {
      message.error('Failed to load client data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadData(); }, [clientId]);

  const handleReview = async (docId) => {
    try {
      await reviewDocument(docId, { reviewNotes: reviewNotes[docId] || '', reviewedBy: 'Preparer' });
      message.success('Document marked as reviewed');
      loadData();
    } catch {
      message.error('Failed to review document');
    }
  };

  const handleMarkComplete = async () => {
    try {
      await updateClient(clientId, { status: 'COMPLETE' });
      message.success('Client marked as complete');
      loadData();
    } catch {
      message.error('Failed to update client status');
    }
  };

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '100px auto' }} />;

  const collapseItems = documents.map((doc) => ({
    key: doc.id,
    label: (
      <Space>
        <Tag color="blue">{typeLabels[doc.documentType] || doc.documentType}</Tag>
        <Text>{doc.fileName}</Text>
        <Tag color={extractionColors[doc.extractionStatus]}>{doc.extractionStatus}</Tag>
      </Space>
    ),
    children: (
      <div>
        <Title level={5}>Extracted Fields</Title>
        {doc.extractedFields && Object.keys(doc.extractedFields).length > 0 ? (
          <Table
            dataSource={Object.entries(doc.extractedFields).map(([key, value]) => ({ key, field: key, value }))}
            columns={[
              { title: 'Field', dataIndex: 'field', key: 'field' },
              { title: 'Value', dataIndex: 'value', key: 'value' },
            ]}
            pagination={false}
            size="small"
            style={{ marginBottom: 16 }}
          />
        ) : (
          <Text type="secondary">No fields extracted</Text>
        )}

        <div style={{ marginTop: 16 }}>
          <Title level={5}>Review Notes</Title>
          <TextArea
            rows={3}
            value={reviewNotes[doc.id] || ''}
            onChange={(e) => setReviewNotes({ ...reviewNotes, [doc.id]: e.target.value })}
            placeholder="Add review notes..."
          />
          <Button
            type="primary"
            icon={<CheckCircleOutlined />}
            style={{ marginTop: 8 }}
            onClick={() => handleReview(doc.id)}
            disabled={doc.extractionStatus === 'REVIEWED'}
          >
            {doc.extractionStatus === 'REVIEWED' ? 'Reviewed' : 'Mark as Reviewed'}
          </Button>
        </div>
      </div>
    ),
  }));

  return (
    <div>
      <Card style={{ marginBottom: 24 }}>
        <Descriptions title="Client Information" bordered column={{ xs: 1, sm: 2 }}>
          <Descriptions.Item label="Name">{client?.firstName} {client?.lastName}</Descriptions.Item>
          <Descriptions.Item label="Email">{client?.email}</Descriptions.Item>
          <Descriptions.Item label="Phone">{client?.phone || '-'}</Descriptions.Item>
          <Descriptions.Item label="SSN">{client?.ssn || '-'}</Descriptions.Item>
          <Descriptions.Item label="Tax Year">{client?.taxYear}</Descriptions.Item>
          <Descriptions.Item label="Status">
            <Tag color={statusColors[client?.status]}>{client?.status}</Tag>
          </Descriptions.Item>
        </Descriptions>
        {client?.status === 'IN_REVIEW' && (
          <Button
            type="primary"
            size="large"
            icon={<CheckCircleOutlined />}
            style={{ marginTop: 16 }}
            onClick={handleMarkComplete}
          >
            Mark Client Complete
          </Button>
        )}
      </Card>

      <Card title={`Documents (${documents.length})`}>
        {documents.length > 0 ? (
          <Collapse items={collapseItems} />
        ) : (
          <Text type="secondary">No documents uploaded yet</Text>
        )}
      </Card>
    </div>
  );
}
