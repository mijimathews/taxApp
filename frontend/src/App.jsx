import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { ConfigProvider } from 'antd';
import AppLayout from './components/AppLayout';
import Dashboard from './pages/Dashboard';
import Register from './pages/Register';
import Upload from './pages/Upload';
import Review from './pages/Review';
import Clients from './pages/Clients';

export default function App() {
  return (
    <ConfigProvider theme={{ token: { colorPrimary: '#1890ff' } }}>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<AppLayout />}>
            <Route index element={<Navigate to="/dashboard" replace />} />
            <Route path="dashboard" element={<Dashboard />} />
            <Route path="register" element={<Register />} />
            <Route path="upload/:clientId" element={<Upload />} />
            <Route path="review/:clientId" element={<Review />} />
            <Route path="clients" element={<Clients />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </ConfigProvider>
  );
}
