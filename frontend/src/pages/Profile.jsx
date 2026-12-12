import { motion } from 'framer-motion'
import { useNavigate } from 'react-router-dom'
import { 
  ArrowLeft, 
  User, 
  Mail, 
  Shield, 
  Bell, 
  CreditCard,
  Lock,
  Globe,
  Moon,
  ChevronRight
} from 'lucide-react'
import { useAuthStore } from '../store/authStore'

const Profile = () => {
  const navigate = useNavigate()
  const { user } = useAuthStore()

  const settingsSections = [
    {
      title: 'Account',
      items: [
        { icon: <User />, label: 'Personal Information', value: 'Edit profile' },
        { icon: <Mail />, label: 'Email', value: user?.email },
        { icon: <Lock />, label: 'Change Password', value: 'Update' },
      ]
    },
    {
      title: 'Security',
      items: [
        { icon: <Shield />, label: 'Two-Factor Authentication', value: 'Disabled' },
        { icon: <CreditCard />, label: 'Payment Methods', value: '2 cards' },
        { icon: <Lock />, label: 'Login History', value: 'View' },
      ]
    },
    {
      title: 'Preferences',
      items: [
        { icon: <Bell />, label: 'Notifications', value: 'Enabled' },
        { icon: <Globe />, label: 'Language', value: 'English' },
        { icon: <Moon />, label: 'Dark Mode', value: 'Off' },
      ]
    }
  ]

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100">
      <div className="max-w-4xl mx-auto p-4 md:p-6">
        {/* Header */}
        <div className="mb-8">
          <motion.button
            whileHover={{ scale: 1.05 }}
            whileTap={{ scale: 0.95 }}
            onClick={() => navigate('/dashboard')}
            className="flex items-center space-x-2 text-gray-700 hover:text-gray-900 mb-6"
          >
            <ArrowLeft className="w-6 h-6" />
            <span className="font-semibold">Back</span>
          </motion.button>

          <h1 className="text-3xl font-bold text-gray-800 mb-2">Settings</h1>
          <p className="text-gray-600">Manage your account settings and preferences</p>
        </div>

        {/* Profile Card */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          className="bg-gradient-to-br from-purple-600 to-pink-600 rounded-3xl p-8 text-white mb-6 shadow-2xl"
        >
          <div className="flex items-center space-x-6">
            <div className="w-24 h-24 bg-white/20 backdrop-blur-lg rounded-full flex items-center justify-center text-4xl font-bold border-4 border-white/30">
              {user?.email?.[0].toUpperCase()}
            </div>
            <div className="flex-1">
              <h2 className="text-2xl font-bold mb-1">{user?.email?.split('@')[0]}</h2>
              <p className="text-white/80 mb-3">{user?.email}</p>
              <div className="flex gap-2">
                <span className="px-3 py-1 bg-white/20 backdrop-blur-lg rounded-full text-sm font-semibold">
                  Premium Member
                </span>
                <span className="px-3 py-1 bg-white/20 backdrop-blur-lg rounded-full text-sm font-semibold">
                  Verified
                </span>
              </div>
            </div>
          </div>
        </motion.div>

        {/* Settings Sections */}
        <div className="space-y-6">
          {settingsSections.map((section, sectionIndex) => (
            <motion.div
              key={section.title}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: sectionIndex * 0.1 }}
            >
              <h3 className="text-sm font-semibold text-gray-500 uppercase mb-3 px-2">
                {section.title}
              </h3>
              
              <div className="bg-white rounded-2xl shadow-lg divide-y divide-gray-100">
                {section.items.map((item, itemIndex) => (
                  <motion.button
                    key={itemIndex}
                    whileHover={{ backgroundColor: '#f9fafb' }}
                    className="w-full p-4 flex items-center justify-between transition-colors"
                  >
                    <div className="flex items-center space-x-4">
                      <div className="w-10 h-10 bg-purple-100 text-purple-600 rounded-xl flex items-center justify-center">
                        {item.icon}
                      </div>
                      <div className="text-left">
                        <p className="font-semibold text-gray-800">{item.label}</p>
                        <p className="text-sm text-gray-500">{item.value}</p>
                      </div>
                    </div>
                    <ChevronRight className="w-5 h-5 text-gray-400" />
                  </motion.button>
                ))}
              </div>
            </motion.div>
          ))}
        </div>

        {/* Danger Zone */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.4 }}
          className="mt-8 bg-red-50 rounded-2xl p-6 border-2 border-red-200"
        >
          <h3 className="text-lg font-bold text-red-800 mb-2">Danger Zone</h3>
          <p className="text-sm text-red-600 mb-4">
            These actions are permanent and cannot be undone
          </p>
          <div className="flex gap-4">
            <motion.button
              whileHover={{ scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
              className="px-6 py-3 bg-red-600 text-white font-semibold rounded-xl hover:bg-red-700 transition-colors"
            >
              Deactivate Account
            </motion.button>
            <motion.button
              whileHover={{ scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
              className="px-6 py-3 border-2 border-red-600 text-red-600 font-semibold rounded-xl hover:bg-red-50 transition-colors"
            >
              Delete Account
            </motion.button>
          </div>
        </motion.div>
      </div>
    </div>
  )
}

export default Profile
