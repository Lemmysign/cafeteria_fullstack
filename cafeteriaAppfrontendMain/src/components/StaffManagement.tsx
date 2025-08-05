import React, { useState, useEffect, useCallback, useRef } from 'react';
import { Search, UserPlus, Users, UserX, ChevronLeft, ChevronRight } from 'lucide-react';
import "./StaffManagement.css";
import StaffRegistrationOverlay from './StaffRegistrationOverlay';

interface Staff {
  id: number;
  name: string;
  balance: number;
  blocked: boolean;
}

interface StaffManagementProps {
  resetInactivityTimer: () => void;
  apiInstance?: any;
  showToast?: (message: string) => void;
}

const StaffManagement: React.FC<StaffManagementProps> = ({ 
  resetInactivityTimer, 
  apiInstance,
  showToast 
}) => {
  const [activeTab, setActiveTab] = useState<'all' | 'blocked'>('all');
  const [searchQuery, setSearchQuery] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const [staffData, setStaffData] = useState<Staff[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalBlockedCount, setTotalBlockedCount] = useState(0);
  const [isRegistrationOverlayOpen, setIsRegistrationOverlayOpen] = useState(false);
  const itemsPerPage = 10;

  // Use useRef for search timeout and request tracking
  const searchTimeoutRef = useRef<NodeJS.Timeout | null>(null);
  const currentRequestRef = useRef<AbortController | null>(null);

  // Stable fetchStaff function with better error handling
  const fetchStaff = useCallback(async (query: string = '', page: number = 0) => {
    // Cancel any ongoing request
    if (currentRequestRef.current) {
      currentRequestRef.current.abort();
    }

    // Create new abort controller for this request
    const abortController = new AbortController();
    currentRequestRef.current = abortController;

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
        response = await apiInstance.get(`/admin/staffSearch?${params}`, {
          signal: abortController.signal,
          timeout: 15000, // 15 second timeout
        });
      } else {
        const fetchResponse = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://10.20.20.55:7098/api'}/admin/staffSearch?${params}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
          },
          credentials: 'include',
          signal: abortController.signal,
        });

        if (!fetchResponse.ok) {
          if (fetchResponse.status === 401 || fetchResponse.status === 403) {
            throw new Error('Session expired');
          }
          throw new Error(`Failed to fetch staff data: ${fetchResponse.status}`);
        }

        response = { data: await fetchResponse.json() };
      }
      
      // Only update state if this request wasn't aborted
      if (!abortController.signal.aborted) {
        setStaffData(response.data.content || []);
        setTotalElements(response.data.totalElements || 0);
        setTotalPages(response.data.totalPages || 0);
        
        // Calculate blocked count from all data (not just current page)
        const blockedCount = response.data.totalBlockedCount || 
          response.data.content?.filter((staff: Staff) => staff.blocked).length || 0;
        setTotalBlockedCount(blockedCount);
      }
      
    } catch (err) {
      // Don't show errors for aborted requests
      if (err instanceof Error && err.name === 'AbortError') {
        return;
      }

      const errorMessage = err instanceof Error ? err.message : 'An error occurred';
      console.error('Fetch staff error:', err);
      
      // Only update state if request wasn't aborted
      if (!abortController.signal.aborted) {
        setError(errorMessage);
        setStaffData([]);
        setTotalElements(0);
        setTotalPages(0);
        setTotalBlockedCount(0);
        
        if (showToast && !errorMessage.includes('Session expired')) {
          showToast(errorMessage);
        }
      }
    } finally {
      // Only update loading state if request wasn't aborted
      if (!abortController.signal.aborted) {
        setLoading(false);
      }
      
      // Clear the current request reference
      if (currentRequestRef.current === abortController) {
        currentRequestRef.current = null;
      }
    }
  }, [itemsPerPage, apiInstance, showToast]);

  // Initial fetch
  useEffect(() => {
    fetchStaff('', 0);
    
    // Cleanup function
    return () => {
      if (currentRequestRef.current) {
        currentRequestRef.current.abort();
      }
    };
  }, [fetchStaff]);

  const handleTabChange = (tab: 'all' | 'blocked') => {
    setActiveTab(tab);
    setCurrentPage(1);
    // User interaction - reset inactivity timer once
    resetInactivityTimer();
  };

  const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const query = e.target.value;
    setSearchQuery(query);
    setCurrentPage(1);
    
    // Clear existing timeout
    if (searchTimeoutRef.current) {
      clearTimeout(searchTimeoutRef.current);
    }
    
    // Set new timeout with longer delay to reduce API calls
    searchTimeoutRef.current = setTimeout(() => {
      fetchStaff(query, 0);
    }, 500); // Increased from 300ms to 500ms
    
    // Reset inactivity timer only once per search session
    resetInactivityTimer();
  };

  const toggleStaffStatus = async (staffId: number) => {
    try {
      const staff = staffData.find(s => s.id === staffId);
      if (!staff) return;

      let response;
      if (apiInstance) {
        response = await apiInstance.put(`/admin/${staffId}/toggle-block-staff`, {}, {
          timeout: 10000, // 10 second timeout
        });
      } else {
        const fetchResponse = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://10.20.20.55:7098/api'}/admin/${staffId}/toggle-block-staff`, {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
          },
          credentials: 'include',
        });

        if (!fetchResponse.ok) {
          if (fetchResponse.status === 401 || fetchResponse.status === 403) {
            throw new Error('Session expired');
          }
          throw new Error('Failed to update staff status');
        }

        response = { data: await fetchResponse.json() };
      }

      const newBlockedStatus = response.data?.isBlocked ?? !staff.blocked;
      
      // Update staff data optimistically
      setStaffData(prevData =>
        prevData.map(s =>
          s.id === staffId
            ? { ...s, blocked: newBlockedStatus }
            : s
        )
      );

      // Update blocked count
      setTotalBlockedCount(prev => {
        if (staff.blocked && !newBlockedStatus) {
          return Math.max(0, prev - 1);
        } else if (!staff.blocked && newBlockedStatus) {
          return prev + 1;
        }
        return prev;
      });

      if (showToast) {
        const message = response.data?.message || `Staff ${newBlockedStatus ? 'blocked' : 'unblocked'} successfully`;
        showToast(message);
      }
      
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Failed to update staff status';
      setError(errorMessage);
      
      if (showToast && !errorMessage.includes('Session expired')) {
        showToast(errorMessage);
      }
      
      console.error('Toggle staff status error:', err);
    }
    
    // User interaction - reset inactivity timer
    resetInactivityTimer();
  };

  const handleRegisterStaff = () => {
    setIsRegistrationOverlayOpen(true);
    resetInactivityTimer();
  };

  const handleRegistrationSuccess = () => {
    fetchStaff(searchQuery, currentPage - 1);
    setIsRegistrationOverlayOpen(false);
    if (showToast) {
      showToast("Staff registered successfully!");
    }
  };

  const handlePageChange = (page: number) => {
    setCurrentPage(page);
    fetchStaff(searchQuery, page - 1);
    resetInactivityTimer();
  };

  const handlePreviousPage = () => {
    if (currentPage > 1) {
      const newPage = currentPage - 1;
      setCurrentPage(newPage);
      fetchStaff(searchQuery, newPage - 1);
      resetInactivityTimer();
    }
  };

  const handleNextPage = () => {
    if (currentPage < totalPages) {
      const newPage = currentPage + 1;
      setCurrentPage(newPage);
      fetchStaff(searchQuery, newPage - 1);
      resetInactivityTimer();
    }
  };

  // Filter staff based on active tab
  const filteredStaff = staffData.filter(staff => {
    if (activeTab === 'blocked') {
      return staff.blocked;
    }
    return true;
  });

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

  // Cleanup timeouts and requests on unmount
  useEffect(() => {
    return () => {
      if (searchTimeoutRef.current) {
        clearTimeout(searchTimeoutRef.current);
      }
      if (currentRequestRef.current) {
        currentRequestRef.current.abort();
      }
    };
  }, []);

  return (
    <div className="sm-container">
      <div className="sm-header">
        <h2>Manage Staff Account.</h2>
        <button className="sm-register-btn" onClick={handleRegisterStaff}>
          <UserPlus size={18} />
          Register Staff
        </button>
      </div>

      <div className="sm-tabs">
        <button
          className={`sm-tab ${activeTab === 'all' ? 'active' : ''}`}
          onClick={() => handleTabChange('all')}
        >
          <Users size={18} />
          All Staff ({totalElements})
        </button>
        <button
          className={`sm-tab ${activeTab === 'blocked' ? 'active' : ''}`}
          onClick={() => handleTabChange('blocked')}
        >
          <UserX size={18} />
          Blocked Staff ({totalBlockedCount})
        </button>
      </div>

      <div className="sm-search-container">
        <div className="sm-search-wrapper">
          <Search size={20} className="sm-search-icon" />
          <input
            type="text"
            placeholder="Search by name or ID..."
            value={searchQuery}
            onChange={handleSearchChange}
            className="sm-search-input"
          />
        </div>
      </div>

      {error && (
        <div className="sm-error-message">
          <p>Error: {error}</p>
        </div>
      )}

      <div className="sm-results-info">
        <p>
          {loading ? 'Loading...' : (
            <>
              Showing {filteredStaff.length > 0 ? ((currentPage - 1) * itemsPerPage) + 1 : 0}-{Math.min(currentPage * itemsPerPage, totalElements)} of {totalElements} staff
              {searchQuery && ` matching "${searchQuery}"`}
            </>
          )}
        </p>
      </div>

      <div className="sm-table-container">
        <table className="sm-table">
          <thead>
            <tr>
              <th>No.</th>
              <th>Staff ID</th>
              <th>Name</th>
              <th>Balance</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan={6} className="sm-loading">Loading staff data...</td>
              </tr>
            ) : filteredStaff.length > 0 ? (
              filteredStaff.map((staff, index) => (
                <tr key={staff.id}>
                  <td>{((currentPage - 1) * itemsPerPage) + index + 1}</td>
                  <td className="sm-id">{staff.id}</td>
                  <td className="sm-name">{staff.name}</td>
                  <td className="sm-balance">₦{staff.balance.toLocaleString('en-US', { minimumFractionDigits: 2 })}</td>
                  <td>
                    <span className={`sm-status-badge ${staff.blocked ? 'blocked' : 'active'}`}>
                      {staff.blocked ? 'Blocked' : 'Active'}
                    </span>
                  </td>
                  <td>
                    <label className="sm-toggle-switch">
                      <input
                        type="checkbox"
                        checked={!staff.blocked}
                        onChange={() => toggleStaffStatus(staff.id)}
                      />
                      <span className="sm-toggle-slider"></span>
                    </label>
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan={6} className="sm-no-data">
                  {searchQuery ? 'No staff found matching your search.' : 'No staff available.'}
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {totalPages > 1 && !loading && (
        <div className="sm-pagination-container">
          <div className="sm-pagination-info">
            <span>Page {currentPage} of {totalPages}</span>
          </div>
          
          <div className="sm-pagination-controls">
            <button
              className="sm-pagination-btn sm-pagination-prev"
              onClick={handlePreviousPage}
              disabled={currentPage === 1}
            >
              <ChevronLeft size={16} />
              Previous
            </button>
            
            <div className="sm-pagination-numbers">
              {getPageNumbers().map((pageNumber, index) => (
                <button
                  key={index}
                  className={`sm-pagination-number ${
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
              className="sm-pagination-btn sm-pagination-next"
              onClick={handleNextPage}
              disabled={currentPage === totalPages}
            >
              Next
              <ChevronRight size={16} />
            </button>
          </div>
        </div>
      )}

      <StaffRegistrationOverlay
        isOpen={isRegistrationOverlayOpen}
        onClose={() => setIsRegistrationOverlayOpen(false)}
        onRegisterSuccess={handleRegistrationSuccess}
        apiInstance={apiInstance}
        showToast={showToast}
      />
    </div>
  );
};

export default StaffManagement;