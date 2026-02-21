import { useState } from 'react';
import { Form, Input, Select, Button, Card, message } from 'antd';
import { useNavigate } from 'react-router-dom';
import { createClient } from '../services/api';

const currentYear = new Date().getFullYear();
const yearOptions = Array.from({ length: 5 }, (_, i) => currentYear - i);

export default function Register() {
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const onFinish = async (values) => {
    setLoading(true);
    try {
      const res = await createClient(values);
      message.success('Client registered successfully');
      navigate(`/upload/${res.data.id}`);
    } catch (err) {
      const errorMsg = err.response?.data?.error || 'Failed to register client';
      message.error(errorMsg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card title="Register New Client" style={{ maxWidth: 600, margin: '0 auto' }}>
      <Form layout="vertical" onFinish={onFinish}>
        <Form.Item name="firstName" label="First Name" rules={[{ required: true, message: 'Required' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="lastName" label="Last Name" rules={[{ required: true, message: 'Required' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="email" label="Email" rules={[{ required: true, type: 'email', message: 'Valid email required' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="phone" label="Phone">
          <Input />
        </Form.Item>
        <Form.Item name="ssn" label="SSN" extra="Will be stored as masked (XXX-XX-1234)">
          <Input.Password placeholder="XXX-XX-XXXX" maxLength={11} />
        </Form.Item>
        <Form.Item name="taxYear" label="Tax Year" rules={[{ required: true, message: 'Required' }]}>
          <Select placeholder="Select tax year">
            {yearOptions.map((y) => (
              <Select.Option key={y} value={y}>{y}</Select.Option>
            ))}
          </Select>
        </Form.Item>
        <Form.Item>
          <Button type="primary" htmlType="submit" loading={loading} block>
            Register Client
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
}
