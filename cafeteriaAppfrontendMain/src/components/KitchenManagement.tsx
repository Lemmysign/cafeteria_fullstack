import React, { useState, useEffect, useCallback } from 'react';
import { Search, UserPlus, ChefHat, UserX, ChevronLeft, ChevronRight } from 'lucide-react';
import "./KitchenManagement.css";
import ServerRegistrationOverlay from './ServerRegistrationOverlay';

interface Server {
  id: number;
  name: string;
  blocked: boolean;
}

interface KitchenManagementProps {
  resetInactivityTimer: () => void;
  apiInstance?: any;
  showToast?: (message: string) => void;
}

const KitchenManagement: React.FC<KitchenManagementProps> = ({ 
  resetInactivityTimer, 
  apiInstance,
  showToast 
}) => {
  const [activeTab, setActiveTab] = useState<'all' | 'blocked'>('all');
  const [searchQuery, setSearchQuery] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const [serverData, setServerData] = useState<Server[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [isRegistrationOverlayOpen, setIsRegistrationOverlayOpen] = useState(false);
  const itemsPerPage = 10;

  const [searchTimeout, setSearchTimeout] = useState<NodeJS.Timeout | null>(null);

  const fetchServers = useCallback(async (query: string = '', page: number = 0) => {
    setLoading(true);
    setError(null);
    
    try {
      const params = new URLSearchParams({
        page: page.toString(),
        size: itemsPerPage.toString(),
        ...(query && { search: query })
      });

      let response;
      if (apiInstance) {
        response = await apiInstance.get(`/admin/serverSearch?${params}`);
      } else {
        const fetchResponse = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://10.20.20.55:7098/api'}/admin/serverSearch?${params}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
          },
          credentials: 'include',
        });

        if (!fetchResponse.ok) {
          throw new Error('Failed to fetch server data');
        }

        response = { data: await fetchResponse.json() };
      }
      
      setServerData(response.data.content);
      setTotalElements(response.data.totalElements);
      setTotalPages(response.data.totalPages);
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'An error occurred';
      setError(errorMessage);
      setServerData([]);
      setTotalElements(0);
      setTotalPages(0);
      
      if (showToast) {
        showToast(errorMessage);
      }
    } finally {
      setLoading(false);
    }
  }, [itemsPerPage, apiInstance, showToast]);

  useEffect(() => {
    fetchServers('', 0);
  }, [fetchServers]);

  const handleTabChange = (tab: 'all' | 'blocked') => {
    setActiveTab(tab);
    setCurrentPage(1);
    fetchServers(searchQuery, 0);
    resetInactivityTimer();
  };

  const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const query = e.target.value;
    setSearchQuery(query);
    setCurrentPage(1);
    
    if (searchTimeout) {
      clearTimeout(searchTimeout);
    }
    
    const newTimeout = setTimeout(() => {
      fetchServers(query, 0);
    }, 300);
    
    setSearchTimeout(newTimeout);
    resetInactivityTimer();
  };

  const toggleServerStatus = async (serverId: number) => {
    try {
      const server = serverData.find(s => s.id === serverId);
      if (!server) return;

      let response;
      if (apiInstance) {
        response = await apiInstance.put(`/admin/${serverId}/toggle-block-server`);
      } else {
        const fetchResponse = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://10.20.20.55:7098/api'}/admin/${serverId}/toggle-block-server`, {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
          },
          credentials: 'include',
        });

        if (!fetchResponse.ok) {
          throw new Error('Failed to update server status');
        }

        response = { data: await fetchResponse.json() };
      }

      if (response.data && typeof response.data.isBlocked === 'boolean') {
        setServerData(prevData =>
          prevData.map(s =>
            s.id === serverId
              ? { ...s, blocked: response.data.isBlocked }
              : s
          )
        );

        if (showToast) {
          showToast(response.data.message || `Server ${response.data.isBlocked ? 'blocked' : 'unblocked'} successfully`);
        }
      } else {
        setServerData(prevData =>
          prevData.map(s =>
            s.id === serverId
              ? { ...s, blocked: !s.blocked }
              : s
          )
        );

        if (showToast) {
          showToast(`Server ${server.blocked ? 'unblocked' : 'blocked'} successfully`);
        }
      }
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to update server status';
      setError(errorMessage);
      
      if (showToast) {
        showToast(errorMessage);
      }
      
      console.error('Toggle server status error:', err);
    }
    
    resetInactivityTimer();
  };

  const handleRegisterServer = () => {
    setIsRegistrationOverlayOpen(true);
    resetInactivityTimer();
  };

  const handleRegistrationSuccess = () => {
    fetchServers(searchQuery, currentPage - 1);
    setIsRegistrationOverlayOpen(false);
    if (showToast) {
      showToast("Server registered successfully!");
    }
  };

  const handlePageChange = (page: number) => {
    setCurrentPage(page);
    fetchServers(searchQuery, page - 1);
    resetInactivityTimer();
  };

  const handlePreviousPage = () => {
    if (currentPage > 1) {
      const newPage = currentPage - 1;
      setCurrentPage(newPage);
      fetchServers(searchQuery, newPage - 1);
      resetInactivityTimer();
    }
  };

  const handleNextPage = () => {
    if (currentPage < totalPages) {
      const newPage = currentPage + 1;
      setCurrentPage(newPage);
      fetchServers(searchQuery, newPage - 1);
      resetInactivityTimer();
    }
  };

  const filteredServers = serverData.filter(server => {
    if (activeTab === 'blocked') {
      return server.blocked;
    }
    return true;
  });

  const allServersCount = totalElements;
  const blockedServersCount = serverData.filter(server => server.blocked).length;

  const getPageNumbers = () => {
    const pageNumbers = [];
    const maxVisiblePages = 5;
    
    if (totalPages <= maxVisiblePages) {
      for (let i = 1; i <= totalPages; i++) {
        pageNumbers.push(i);
      }
    } else {
      const startPage = Math.max(1, currentPage - Math.floor(maxVisiblePages / 2));
      const endPage = Math.min(totalPages, startPage + maxVisiblePages - 1);
      
      if (startPage > 1) {
        pageNumbers.push(1);
        if (startPage > 2) {
          pageNumbers.push('...');
        }
      }
      
      for (let i = startPage; i <= endPage; i++) {
        pageNumbers.push(i);
      }
      
      if (endPage < totalPages) {
        if (endPage < totalPages - 1) {
          pageNumbers.push('...');
        }
        pageNumbers.push(totalPages);
      }
    }
    
    return pageNumbers;
  };

  useEffect(() => {
    return () => {
      if (searchTimeout) {
        clearTimeout(searchTimeout);
      }
    };
  }, [searchTimeout]);

  return (
    <div className="km-container">
      <div className="km-header">
        <h2>Manage Kitchen Servers.</h2>
        <button className="km-register-btn" onClick={handleRegisterServer}>
          <UserPlus size={18} />
          Register Server
        </button>
      </div>

      <div className="km-tabs">
        <button
          className={`km-tab ${activeTab === 'all' ? 'active' : ''}`}
          onClick={() => handleTabChange('all')}
        >
          <ChefHat size={18} />
          All Servers ({allServersCount})
        </button>
        <button
          className={`km-tab ${activeTab === 'blocked' ? 'active' : ''}`}
          onClick={() => handleTabChange('blocked')}
        >
          <UserX size={18} />
          Blocked Servers ({blockedServersCount})
        </button>
      </div>

      <div className="km-search-container">
        <div className="km-search-wrapper">
          <Search size={20} className="km-search-icon" />
          <input
            type="text"
            placeholder="Search by name or ID..."
            value={searchQuery}
            onChange={handleSearchChange}
            className="km-search-input"
          />
        </div>
      </div>

      {error && (
        <div className="km-error-message">
          <p>Error: {error}</p>
        </div>
      )}

      <div className="km-results-info">
        <p>
          {loading ? 'Loading...' : (
            <>
              Showing {filteredServers.length > 0 ? ((currentPage - 1) * itemsPerPage) + 1 : 0}-{Math.min(currentPage * itemsPerPage, filteredServers.length)} of {totalElements} servers
              {searchQuery && ` matching "${searchQuery}"`}
            </>
          )}
        </p>
      </div>

      <div className="km-table-container">
        <table className="km-table">
          <thead>
            <tr>
              <th>No.</th>
              <th>Server ID</th>
              <th>Name</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan={5} className="km-loading">Loading server data...</td>
              </tr>
            ) : filteredServers.length > 0 ? (
              filteredServers.map((server, index) => (
                <tr key={server.id}>
                  <td>{((currentPage - 1) * itemsPerPage) + index + 1}</td>
                  <td className="km-id">{server.id}</td>
                  <td className="km-name">{server.name}</td>
                  <td>
                    <span className={`km-status-badge ${server.blocked ? 'blocked' : 'active'}`}>
                      {server.blocked ? 'Blocked' : 'Active'}
                    </span>
                  </td>
                  <td>
                    <label className="km-toggle-switch">
                      <input
                        type="checkbox"
                        checked={!server.blocked}
                        onChange={() => toggleServerStatus(server.id)}
                      />
                      <span className="km-toggle-slider"></span>
                    </label>
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan={5} className="km-no-data">
                  {searchQuery ? 'No servers found matching your search.' : 'No servers available.'}
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {totalPages > 1 && !loading && (
        <div className="km-pagination-container">
          <div className="km-pagination-info">
            <span>Page {currentPage} of {totalPages}</span>
          </div>
          
          <div className="km-pagination-controls">
            <button
              className="km-pagination-btn km-pagination-prev"
              onClick={handlePreviousPage}
              disabled={currentPage === 1}
            >
              <ChevronLeft size={16} />
              Previous
            </button>
            
            <div className="km-pagination-numbers">
              {getPageNumbers().map((pageNumber, index) => (
                <button
                  key={index}
                  className={`km-pagination-number ${
                    pageNumber === currentPage ? 'active' : ''
                  } ${pageNumber === '...' ? 'ellipsis' : ''}`}
                  onClick={() => typeof pageNumber === 'number' && handlePageChange(pageNumber)}
                  disabled={pageNumber === '...'}
                >
                  {pageNumber}
                </button>
              ))}
            </div>
            
            <button
              className="km-pagination-btn km-pagination-next"
              onClick={handleNextPage}
              disabled={currentPage === totalPages}
            >
              Next
              <ChevronRight size={16} />
            </button>
          </div>
        </div>
      )}

      <ServerRegistrationOverlay
        isOpen={isRegistrationOverlayOpen}
        onClose={() => setIsRegistrationOverlayOpen(false)}
        onRegisterSuccess={handleRegistrationSuccess}
        apiInstance={apiInstance}
        showToast={showToast}
      />
    </div>
  );
};

export default KitchenManagement;