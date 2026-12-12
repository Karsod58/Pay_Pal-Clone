import { useState, useEffect } from 'react'
import { motion } from 'framer-motion'
import { useNavigate } from 'react-router-dom'
import { ArrowLeft, Send, User, DollarSign, MessageCircle, Loader, CheckCircle } from 'lucide-react'
import { userAPI, transactionAPI, walletAPI } from '../utils/api'
import { useAuthStore } from '../store/authStore'
import toast from 'react-hot-toast'

const SendMoney = () => {
  const navigate = useNavigate()
  const { user } = useAuthStore()
  const [loading, setLoading] = useState(false)
  const [users, setUsers] = useState([])
  const [step, setStep] = useState(1)
  const [formData, setFormData] = useState({
    recipientId: '',
    amount: '',
    description: ''
  })

  useEffect(() => {
    loadUsers()
  }, [])

  const loadUsers = async () => {
    try {
      const response = await userAPI.getAllUsers()
      // Filter out current user
      setUsers(response.data.filter(u => u.id !== user.id))
    } catch (error) {
      toast.error('Failed to load users')
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    
    if (step === 1) {
      if (!formData.recipientId) {
        toast.error('Please select a recipient')
        return
      }
      setStep(2)
      return
    }

    if (step === 2) {
      if (!formData.amount || parseFloat(formData.amount) <= 0) {
        toast.error('Please enter a valid amount')
        return
      }
      setStep(3)
      return
    }

    setLoading(true)

    try {
      // Create transaction
      await transactionAPI.create({
        senderId: user.id,
        receiverId: parseInt(formData.recipientId),
        amount: parseFloat(formData.amount),
        description: formData.description || 'Payment',
        type: 'DEBIT'
      })

      toast.success('Money sent successfully! 🎉')
      setTimeout(() => navigate('/dashboard'), 1500)
    } catch (error) {
      const message = error.response?.data?.message || 'Transaction failed'
      toast.error(message)
    } finally {
      setLoading(false)
    }
  }

  const selectedUser = users.find(u => u.id === parseInt(formData.recipientId))

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-600 via-purple-600 to-pink-600 p-4">
      <div className="max-w-2xl mx-auto">
        {/* Header */}
        <div className="flex items-center justify-between mb-8 text-white">
          <motion.button
            whileHover={{ scale: 1.05 }}
            whileTap={{ scale: 0.95 }}
            onClick={() => navigate('/dashboard')}
            className="flex items-center space-x-2"
          >
            <ArrowLeft className="w-6 h-6" />
            <span className="font-semibold">Back</span>
          </motion.button>
          <h1 className="text-2xl font-bold">Send Money</h1>
          <div className="w-20"></div>
        </div>

        {/* Progress Steps */}
        <div className="flex items-center justify-center mb-8 space-x-4">
          {[1, 2, 3].map((s) => (
            <div key={s} className="flex items-center">
              <motion.div
                animate={{
                  scale: step === s ? 1.2 : 1,
                  backgroundColor: step >= s ? '#fff' : 'rgba(255,255,255,0.3)'
                }}
                className="w-10 h-10 rounded-full flex items-center justify-center text-purple-600 font-bold"
              >
                {step > s ? <CheckCircle className="w-6 h-6" /> : s}
              </motion.div>
              {s < 3 && (
                <div className={`w-16 h-1 mx-2 ${step > s ? 'bg-white' : 'bg-white/30'}`} />
              )}
            </div>
          ))}
        </div>

        {/* Form Card */}
        <motion.div
          key={step}
          initial={{ opacity: 0, x: 20 }}
          animate={{ opacity: 1, x: 0 }}
          exit={{ opacity: 0, x: -20 }}
          className="bg-white rounded-3xl shadow-2xl p-8"
        >
          <form onSubmit={handleSubmit}>
            {step === 1 && (
              <div>
                <h2 className="text-2xl font-bold text-gray-800 mb-2">Select Recipient</h2>
                <p className="text-gray-600 mb-6">Choose who you want to send money to</p>

                <div className="space-y-3 max-h-96 overflow-y-auto">
                  {users.map((u) => (
                    <motion.label
                      key={u.id}
                      whileHover={{ scale: 1.02 }}
                      className={`flex items-center space-x-4 p-4 border-2 rounded-xl cursor-pointer transition-all ${
                        formData.recipientId === u.id.toString()
                          ? 'border-purple-600 bg-purple-50'
                          : 'border-gray-200 hover:border-purple-300'
                      }`}
                    >
                      <input
                        type="radio"
                        name="recipient"
                        value={u.id}
                        checked={formData.recipientId === u.id.toString()}
                        onChange={(e) => setFormData({ ...formData, recipientId: e.target.value })}
                        className="sr-only"
                      />
                      <div className="w-12 h-12 bg-gradient-to-br from-blue-500 to-purple-500 rounded-full flex items-center justify-center text-white font-bold text-lg">
                        {u.name?.[0] || u.email[0].toUpperCase()}
                      </div>
                      <div className="flex-1">
                        <p className="font-semibold text-gray-800">{u.name || 'User'}</p>
                        <p className="text-sm text-gray-500">{u.email}</p>
                      </div>
                      {formData.recipientId === u.id.toString() && (
                        <CheckCircle className="w-6 h-6 text-purple-600" />
                      )}
                    </motion.label>
                  ))}
                </div>
              </div>
            )}

            {step === 2 && (
              <div>
                <h2 className="text-2xl font-bold text-gray-800 mb-2">Enter Amount</h2>
                <p className="text-gray-600 mb-6">How much do you want to send?</p>

                {selectedUser && (
                  <div className="bg-purple-50 rounded-xl p-4 mb-6 flex items-center space-x-3">
                    <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-purple-500 rounded-full flex items-center justify-center text-white font-bold">
                      {selectedUser.name?.[0] || selectedUser.email[0].toUpperCase()}
                    </div>
                    <div>
                      <p className="font-semibold text-gray-800">{selectedUser.name || 'User'}</p>
                      <p className="text-sm text-gray-500">{selectedUser.email}</p>
                    </div>
                  </div>
                )}

                <div className="mb-6">
                  <label className="block text-sm font-semibold text-gray-700 mb-2">
                    Amount
                  </label>
                  <div className="relative">
                    <div className="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none">
                      <DollarSign className="w-6 h-6 text-gray-400" />
                    </div>
                    <input
                      type="number"
                      step="0.01"
                      value={formData.amount}
                      onChange={(e) => setFormData({ ...formData, amount: e.target.value })}
                      className="w-full pl-12 pr-4 py-4 text-3xl font-bold border-2 border-gray-200 rounded-xl focus:border-purple-500 focus:ring-4 focus:ring-purple-100 outline-none transition-all"
                      placeholder="0.00"
                      required
                    />
                  </div>
                </div>

                <div className="grid grid-cols-4 gap-3">
                  {[10, 25, 50, 100].map((amount) => (
                    <motion.button
                      key={amount}
                      type="button"
                      whileHover={{ scale: 1.05 }}
                      whileTap={{ scale: 0.95 }}
                      onClick={() => setFormData({ ...formData, amount: amount.toString() })}
                      className="py-3 border-2 border-gray-200 rounded-xl hover:border-purple-500 hover:bg-purple-50 font-semibold text-gray-700 transition-all"
                    >
                      ${amount}
                    </motion.button>
                  ))}
                </div>
              </div>
            )}

            {step === 3 && (
              <div>
                <h2 className="text-2xl font-bold text-gray-800 mb-2">Add Note (Optional)</h2>
                <p className="text-gray-600 mb-6">Include a message with your payment</p>

                {selectedUser && (
                  <div className="bg-gradient-to-br from-purple-600 to-pink-600 rounded-xl p-6 mb-6 text-white">
                    <div className="flex items-center justify-between mb-4">
                      <div className="flex items-center space-x-3">
                        <div className="w-10 h-10 bg-white/20 rounded-full flex items-center justify-center font-bold">
                          {selectedUser.name?.[0] || selectedUser.email[0].toUpperCase()}
                        </div>
                        <div>
                          <p className="font-semibold">{selectedUser.name || 'User'}</p>
                          <p className="text-sm text-white/80">{selectedUser.email}</p>
                        </div>
                      </div>
                      <div className="text-right">
                        <p className="text-3xl font-bold">${formData.amount}</p>
                      </div>
                    </div>
                  </div>
                )}

                <div>
                  <label className="block text-sm font-semibold text-gray-700 mb-2">
                    Message
                  </label>
                  <div className="relative">
                    <MessageCircle className="absolute top-3 left-3 w-5 h-5 text-gray-400" />
                    <textarea
                      value={formData.description}
                      onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                      className="w-full pl-12 pr-4 py-3 border-2 border-gray-200 rounded-xl focus:border-purple-500 focus:ring-4 focus:ring-purple-100 outline-none transition-all resize-none"
                      rows="4"
                      placeholder="What's this for?"
                    />
                  </div>
                </div>
              </div>
            )}

            {/* Buttons */}
            <div className="flex gap-4 mt-8">
              {step > 1 && (
                <motion.button
                  type="button"
                  whileHover={{ scale: 1.02 }}
                  whileTap={{ scale: 0.98 }}
                  onClick={() => setStep(step - 1)}
                  className="flex-1 py-3 border-2 border-gray-300 text-gray-700 font-bold rounded-xl hover:bg-gray-50 transition-all"
                >
                  Back
                </motion.button>
              )}
              <motion.button
                type="submit"
                whileHover={{ scale: 1.02 }}
                whileTap={{ scale: 0.98 }}
                disabled={loading}
                className="flex-1 py-3 bg-gradient-to-r from-purple-600 to-pink-600 text-white font-bold rounded-xl shadow-lg hover:shadow-xl transition-all disabled:opacity-50 flex items-center justify-center gap-2"
              >
                {loading ? (
                  <>
                    <Loader className="w-5 h-5 animate-spin" />
                    Processing...
                  </>
                ) : step === 3 ? (
                  <>
                    <Send className="w-5 h-5" />
                    Send Money
                  </>
                ) : (
                  'Continue'
                )}
              </motion.button>
            </div>
          </form>
        </motion.div>
      </div>
    </div>
  )
}

export default SendMoney
