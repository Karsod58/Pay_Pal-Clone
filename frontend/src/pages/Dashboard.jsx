import { useState, useEffect } from 'react'
import { motion } from 'framer-motion'
import { useNavigate } from 'react-router-dom'
import { 
  Wallet, 
  Send, 
  Download, 
  TrendingUp, 
  ArrowUpRight, 
  ArrowDownRight,
  CreditCard,
  Gift,
  Bell,
  Settings,
  LogOut,
  Menu,
  X,
  Plus
} from 'lucide-react'
import { useAuthStore } from '../store/authStore'
import { walletAPI, transactionAPI } from '../utils/api'
import toast from 'react-hot-toast'

const Dashboard = () => {
  const navigate = useNavigate()
  const { user, logout } = useAuthStore()
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [wallet, setWallet] = useState(null)
  const [transactions, setTransactions] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    try {
      const [walletRes, transactionsRes] = await Promise.all([
        walletAPI.getWallet(user.id),
        transactionAPI.getAll()
      ])
      
      setWallet(walletRes.data)
      setTransactions(transactionsRes.data.slice(0, 5)) // Show last 5
    } catch (error) {
      console.error('Error loading data:', error)
      // If wallet doesn't exist, create one
      if (error.response?.status === 404) {
        try {
          const newWallet = await walletAPI.createWallet({ userId: user.id })
          setWallet(newWallet.data)
        } catch (createError) {
          toast.error('Failed to initialize wallet')
        }
      }
    } finally {
      setLoading(false)
    }
  }

  const handleLogout = () => {
    logout()
    toast.success('Logged out successfully')
    navigate('/login')
  }

  const menuItems = [
    { icon: <Wallet />, label: 'Dashboard', path: '/dashboard' },
    { icon: <Send />, label: 'Send Money', path: '/send' },
    { icon: <Download />, label: 'Transactions', path: '/transactions' },
    { icon: <CreditCard />, label: 'Cards', path: '/cards' },
    { icon: <Gift />, label: 'Rewards', path: '/rewards' },
    { icon: <Settings />, label: 'Settings', path: '/profile' },
  ]

  const quickActions = [
    { icon: <Send />, label: 'Send Money', color: 'from-blue-500 to-cyan-500', path: '/send' },
    { icon: <Download />, label: 'Request', color: 'from-green-500 to-emerald-500', path: '/request' },
    { icon: <Plus />, label: 'Add Money', color: 'from-purple-500 to-pink-500', path: '/add' },
    { icon: <CreditCard />, label: 'Pay Bills', color: 'from-orange-500 to-red-500', path: '/bills' },
  ]

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100">
      {/* Sidebar */}
      <motion.div
        initial={false}
        animate={{ x: sidebarOpen ? 0 : -280 }}
        className="fixed left-0 top-0 h-full w-70 bg-gradient-to-b from-purple-600 to-indigo-700 text-white z-50 shadow-2xl"
      >
        <div className="p-6">
          <div className="flex items-center justify-between mb-8">
            <div className="flex items-center space-x-2">
              <Wallet className="w-8 h-8" />
              <span className="text-2xl font-bold">PayClone</span>
            </div>
            <button onClick={() => setSidebarOpen(false)} className="lg:hidden">
              <X className="w-6 h-6" />
            </button>
          </div>

          {/* User Info */}
          <div className="bg-white/10 rounded-2xl p-4 mb-8">
            <div className="flex items-center space-x-3">
              <div className="w-12 h-12 bg-gradient-to-br from-yellow-400 to-orange-500 rounded-full flex items-center justify-center font-bold text-lg">
                {user?.email?.[0].toUpperCase()}
              </div>
              <div>
                <p className="font-semibold">{user?.email}</p>
                <p className="text-sm text-white/70">Premium Account</p>
              </div>
            </div>
          </div>

          {/* Menu Items */}
          <nav className="space-y-2">
            {menuItems.map((item, index) => (
              <motion.button
                key={index}
                whileHover={{ x: 5 }}
                onClick={() => navigate(item.path)}
                className={`w-full flex items-center space-x-3 px-4 py-3 rounded-xl transition-all ${
                  item.path === '/dashboard' 
                    ? 'bg-white/20' 
                    : 'hover:bg-white/10'
                }`}
              >
                <span className="w-5 h-5">{item.icon}</span>
                <span className="font-medium">{item.label}</span>
              </motion.button>
            ))}
          </nav>

          {/* Logout */}
          <motion.button
            whileHover={{ x: 5 }}
            onClick={handleLogout}
            className="w-full flex items-center space-x-3 px-4 py-3 rounded-xl hover:bg-red-500/20 transition-all mt-8"
          >
            <LogOut className="w-5 h-5" />
            <span className="font-medium">Logout</span>
          </motion.button>
        </div>
      </motion.div>

      {/* Overlay */}
      {sidebarOpen && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          onClick={() => setSidebarOpen(false)}
          className="fixed inset-0 bg-black/50 z-40 lg:hidden"
        />
      )}

      {/* Main Content */}
      <div className="lg:pl-70">
        {/* Header */}
        <header className="bg-white shadow-sm sticky top-0 z-30">
          <div className="px-6 py-4 flex items-center justify-between">
            <div className="flex items-center space-x-4">
              <button
                onClick={() => setSidebarOpen(true)}
                className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
              >
                <Menu className="w-6 h-6" />
              </button>
              <h1 className="text-2xl font-bold text-gray-800">Dashboard</h1>
            </div>

            <div className="flex items-center space-x-4">
              <motion.button
                whileHover={{ scale: 1.05 }}
                whileTap={{ scale: 0.95 }}
                className="relative p-2 hover:bg-gray-100 rounded-lg transition-colors"
              >
                <Bell className="w-6 h-6 text-gray-600" />
                <span className="absolute top-1 right-1 w-2 h-2 bg-red-500 rounded-full"></span>
              </motion.button>
            </div>
          </div>
        </header>

        {/* Content */}
        <main className="p-6">
          {loading ? (
            <div className="flex items-center justify-center h-64">
              <div className="spinner border-4 border-purple-600 border-t-transparent w-12 h-12 rounded-full"></div>
            </div>
          ) : (
            <>
              {/* Balance Card */}
              <motion.div
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
                className="bg-gradient-to-br from-purple-600 via-pink-600 to-red-600 rounded-3xl p-8 text-white mb-8 shadow-2xl relative overflow-hidden"
              >
                <div className="absolute inset-0 opacity-10">
                  <div className="absolute inset-0" style={{
                    backgroundImage: 'radial-gradient(circle, white 1px, transparent 1px)',
                    backgroundSize: '20px 20px'
                  }} />
                </div>
                
                <div className="relative">
                  <p className="text-white/80 mb-2">Available Balance</p>
                  <motion.h2
                    initial={{ scale: 0.9 }}
                    animate={{ scale: 1 }}
                    className="text-5xl font-bold mb-6"
                  >
                    ${wallet?.balance?.toFixed(2) || '0.00'}
                  </motion.h2>

                  <div className="grid grid-cols-2 gap-4">
                    <div className="bg-white/10 rounded-xl p-3">
                      <p className="text-sm text-white/70">On Hold</p>
                      <p className="text-xl font-bold">${wallet?.onHold?.toFixed(2) || '0.00'}</p>
                    </div>
                    <div className="bg-white/10 rounded-xl p-3">
                      <p className="text-sm text-white/70">This Month</p>
                      <p className="text-xl font-bold flex items-center gap-1">
                        <TrendingUp className="w-4 h-4" />
                        +24%
                      </p>
                    </div>
                  </div>
                </div>
              </motion.div>

              {/* Quick Actions */}
              <div className="mb-8">
                <h3 className="text-xl font-bold text-gray-800 mb-4">Quick Actions</h3>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                  {quickActions.map((action, index) => (
                    <motion.button
                      key={index}
                      initial={{ opacity: 0, y: 20 }}
                      animate={{ opacity: 1, y: 0 }}
                      transition={{ delay: index * 0.1 }}
                      whileHover={{ y: -5, scale: 1.02 }}
                      whileTap={{ scale: 0.98 }}
                      onClick={() => navigate(action.path)}
                      className="bg-white rounded-2xl p-6 shadow-lg hover:shadow-xl transition-all"
                    >
                      <div className={`w-12 h-12 rounded-xl bg-gradient-to-br ${action.color} flex items-center justify-center text-white mb-3`}>
                        {action.icon}
                      </div>
                      <p className="font-semibold text-gray-800">{action.label}</p>
                    </motion.button>
                  ))}
                </div>
              </div>

              {/* Recent Transactions */}
              <div className="bg-white rounded-3xl shadow-lg p-6">
                <div className="flex items-center justify-between mb-6">
                  <h3 className="text-xl font-bold text-gray-800">Recent Transactions</h3>
                  <button
                    onClick={() => navigate('/transactions')}
                    className="text-purple-600 hover:text-purple-700 font-semibold text-sm"
                  >
                    View All
                  </button>
                </div>

                {transactions.length === 0 ? (
                  <div className="text-center py-12 text-gray-500">
                    <Wallet className="w-16 h-16 mx-auto mb-4 opacity-50" />
                    <p>No transactions yet</p>
                    <button
                      onClick={() => navigate('/send')}
                      className="mt-4 text-purple-600 hover:text-purple-700 font-semibold"
                    >
                      Make your first transaction →
                    </button>
                  </div>
                ) : (
                  <div className="space-y-4">
                    {transactions.map((transaction, index) => (
                      <motion.div
                        key={transaction.id || index}
                        initial={{ opacity: 0, x: -20 }}
                        animate={{ opacity: 1, x: 0 }}
                        transition={{ delay: index * 0.1 }}
                        className="flex items-center justify-between p-4 hover:bg-gray-50 rounded-xl transition-colors"
                      >
                        <div className="flex items-center space-x-4">
                          <div className={`w-12 h-12 rounded-full flex items-center justify-center ${
                            transaction.type === 'CREDIT' 
                              ? 'bg-green-100 text-green-600' 
                              : 'bg-red-100 text-red-600'
                          }`}>
                            {transaction.type === 'CREDIT' ? (
                              <ArrowDownRight className="w-6 h-6" />
                            ) : (
                              <ArrowUpRight className="w-6 h-6" />
                            )}
                          </div>
                          <div>
                            <p className="font-semibold text-gray-800">
                              {transaction.description || transaction.type}
                            </p>
                            <p className="text-sm text-gray-500">
                              {new Date(transaction.timestamp).toLocaleDateString()}
                            </p>
                          </div>
                        </div>
                        <p className={`font-bold text-lg ${
                          transaction.type === 'CREDIT' 
                            ? 'text-green-600' 
                            : 'text-red-600'
                        }`}>
                          {transaction.type === 'CREDIT' ? '+' : '-'}${transaction.amount?.toFixed(2)}
                        </p>
                      </motion.div>
                    ))}
                  </div>
                )}
              </div>
            </>
          )}
        </main>
      </div>
    </div>
  )
}

export default Dashboard
