import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { authService } from '../services/api';

export default function AuthPage() {
  const navigate = useNavigate();
  const currentUser = authService.getCurrentUser();

  useEffect(() => {
    if (currentUser) {
      navigate('/');
    }
  }, [currentUser, navigate]);

  return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '80vh', backgroundColor: '#f4f6f9' }}>
      <div style={{ width: '100%', maxWidth: '400px', padding: '30px', backgroundColor: 'white', borderRadius: '10px', boxShadow: '0 4px 12px rgba(0,0,0,0.1)', textAlign: 'center' }}>
        <h2 style={{ marginBottom: '12px', color: '#333' }}>Đăng Nhập Hệ Thống</h2>
        <p style={{ marginBottom: '24px', color: '#666', fontSize: '14px' }}>
          Xác thực an toàn qua Keycloak (OIDC + PKCE)
        </p>

        <button
          type="button"
          onClick={() => authService.login()}
          style={{ width: '100%', padding: '12px', backgroundColor: '#007bff', color: 'white', border: 'none', borderRadius: '5px', fontWeight: 'bold', cursor: 'pointer', marginBottom: '12px' }}
        >
          Đăng nhập với Keycloak
        </button>

        <button
          type="button"
          onClick={() => authService.register()}
          style={{ width: '100%', padding: '12px', backgroundColor: 'white', color: '#007bff', border: '1px solid #007bff', borderRadius: '5px', fontWeight: 'bold', cursor: 'pointer' }}
        >
          Tạo tài khoản mới
        </button>
      </div>
    </div>
  );
}
