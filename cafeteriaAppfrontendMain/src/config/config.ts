const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://10.20.20.55:7098/api';

export const config = {
  apiUrl: API_BASE_URL,

  // Customer Auth
  loginUrl: `${API_BASE_URL}/customers/login`,
  registerUrl: `${API_BASE_URL}/customers/register`,
  forgotPasswordUrl: `${API_BASE_URL}/customers/forgot-password`,
  resetPasswordUrl: `${API_BASE_URL}/customers/reset-password`,
  verifyCustomerUrl: (token: string) => `${API_BASE_URL}/customers/verify?token=${token}`,
  logOutUrl: `${API_BASE_URL}/customers/logout`,
  getUserDetailsUrl: `${API_BASE_URL}/customers/me`,
  transferUrl: `${API_BASE_URL}/customers/transfer`,
  validateReceiverUrl: (cafeteriaId: string | number) => `${API_BASE_URL}/customers/validate-receiver/${cafeteriaId}`,
  toggleLockUrl: (id: string | number) => `${API_BASE_URL}/customers/${id}/toggle-lock`,

  // Payments
  paymentsUrl: `${API_BASE_URL}/payments`,
  paymentConfigUrl: `${API_BASE_URL}/payments/config`,
  initializePaymentUrl: `${API_BASE_URL}/payments/initialize`,
  verifyPaymentUrl: `${API_BASE_URL}/payments/verify`,
  getPaymentHistoryUrl: `${API_BASE_URL}/payments/history`,

  // Orders
  orderUrl: `${API_BASE_URL}/orders`,
  createOrderUrl: `${API_BASE_URL}/orders/create`,
  getOrdersUrl: `${API_BASE_URL}/orders/my-orders`,
  getOrderHistoryUrl: `${API_BASE_URL}/orders/history`,
  cancelOrderUrl: (orderId: number | string) => `${API_BASE_URL}/orders/${orderId}/cancel`,
  getTotalOrdersTodayUrl: `${API_BASE_URL}/orders/total-today`,
  getTotalServedOrdersTodayUrl: `${API_BASE_URL}/orders/served-total-today`,

  // Menu Items (from StaffMenuListController)
  menuUrl: `${API_BASE_URL}/menu`,
  getAllFoodsUrl: `${API_BASE_URL}/menu/all`,
  getAvailableFoodsUrl: `${API_BASE_URL}/menu/available`,
  getFoodByIdUrl: (id: number | string) => `${API_BASE_URL}/menu/${id}`,
  getFoodsByCategoryUrl: (categoryId: number | string) => `${API_BASE_URL}/menu/category/${categoryId}`,
  toggleFoodAvailabilityUrl: (id: number | string) => `${API_BASE_URL}/menu/${id}/toggle-availability`,
  updateFoodAvailabilityUrl: (id: number | string) => `${API_BASE_URL}/menu/${id}/availability`,
  batchUpdateAvailabilityUrl: `${API_BASE_URL}/menu/batch-availability`,

  // Staff A La Carte
  getMenuUrl: `${API_BASE_URL}/menu/items`,
  getMenuCategoriesUrl: `${API_BASE_URL}/menu/categories`,
  getMenuItemUrl: `${API_BASE_URL}/menu/items/`,
  categoriesUrl: `${API_BASE_URL}/menu/categories/staff-alacarte`,

  // Server Authentication
  serverLoginUrl: `${API_BASE_URL}/servers/serverLogin`,
  serverLogoutUrl: `${API_BASE_URL}/servers/serverLogout`,
  serverDetailsUrl: `${API_BASE_URL}/servers/serverDetails`,

  // Customer Orders Management
  getCustomerOrdersUrl: (customerId: string | number) => `${API_BASE_URL}/servers/customer/${customerId}/orders`,
  serveCustomerOrderUrl: (customerId: string | number, orderId: string | number) =>
      `${API_BASE_URL}/servers/customer/${customerId}/orders/${orderId}/serve`,

  // Admin Authentication
  adminLoginUrl: `${API_BASE_URL}/admin/adminLogin`,
  adminLogoutUrl: `${API_BASE_URL}/admin/logout`,
  adminDetailsUrl: `${API_BASE_URL}/admin/adminDetails`,

  // Admin Customer and Server Management
  totalCustomerCountUrl: `${API_BASE_URL}/admin/totalCustomerCount`,
  registerServerUrl: `${API_BASE_URL}/admin/registerServer`,
  toggleStaffBlockUrl: (id: string | number) => `${API_BASE_URL}/admin/${id}/toggle-block-staff`,
  toggleServerBlockUrl: (id: string | number) => `${API_BASE_URL}/admin/${id}/toggle-block-server`,
  staffSearchUrl: `${API_BASE_URL}/admin/staffSearch`,
  findBlockedStaffUrl: `${API_BASE_URL}/admin/findBlockedStaff`,
  serverSearchUrl: `${API_BASE_URL}/admin/serverSearch`,
  findBlockedServersUrl: `${API_BASE_URL}/admin/findBlockedServers`,

  // Admin Transaction Reporting
  transactionDailyCountUrl: `${API_BASE_URL}/admin/transaction-daily-count`,
  dailyTransactionsUrl: `${API_BASE_URL}/admin/daily`,
  dailyTransactionsByDateUrl: (date: string) => `${API_BASE_URL}/admin/daily/${date}`,
  weeklyTransactionsUrl: `${API_BASE_URL}/admin/weekly`,
  weeklyTransactionsByDateUrl: (date: string) => `${API_BASE_URL}/admin/weekly/${date}`,
  monthlyTransactionsUrl: `${API_BASE_URL}/admin/monthly`,
  monthlyTransactionsByYearMonthUrl: (year: number, month: number) => `${API_BASE_URL}/admin/monthly/${year}/${month}`,
  yearlyTransactionsUrl: `${API_BASE_URL}/admin/yearly`,
  yearlyTransactionsByYearUrl: (year: number) => `${API_BASE_URL}/admin/yearly/${year}`,
  transactionRangeUrl: `${API_BASE_URL}/admin/range`,

  // Admin Transaction CSV Downloads
  downloadDailyTransactionsUrl: `${API_BASE_URL}/admin/download/daily`,
  downloadDailyTransactionsByDateUrl: (date: string) => `${API_BASE_URL}/admin/download/daily/${date}`,
  downloadWeeklyTransactionsUrl: `${API_BASE_URL}/admin/download/weekly`,
  downloadWeeklyTransactionsByDateUrl: (date: string) => `${API_BASE_URL}/admin/download/weekly/${date}`,
  downloadMonthlyTransactionsUrl: `${API_BASE_URL}/admin/download/monthly`,
  downloadMonthlyTransactionsByYearMonthUrl: (year: number, month: number) => `${API_BASE_URL}/admin/download/monthly/${year}/${month}`,
  downloadYearlyTransactionsUrl: `${API_BASE_URL}/admin/download/yearly`,
  downloadYearlyTransactionsByYearUrl: (year: number) => `${API_BASE_URL}/admin/download/yearly/${year}`,
  downloadTransactionRangeUrl: `${API_BASE_URL}/admin/download/range`,
};