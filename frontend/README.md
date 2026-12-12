# PayPal Clone - Frontend

A modern, responsive frontend for the PayPal Clone application built with React, Vite, Tailwind CSS, and Framer Motion.

## Features

- 🎨 Beautiful, modern UI with smooth animations
- 🔐 Secure authentication (Login/Signup)
- 💰 Wallet management and balance tracking
- 💸 Send money to other users
- 📊 Transaction history with filtering
- 📱 Fully responsive design
- 🎭 Engaging user experience with micro-interactions
- 🌈 Gradient backgrounds and glass morphism effects

## Tech Stack

- **React 18** - UI library
- **Vite** - Build tool and dev server
- **Tailwind CSS** - Utility-first CSS framework
- **Framer Motion** - Animation library
- **React Router** - Client-side routing
- **Zustand** - State management
- **Axios** - HTTP client
- **React Hot Toast** - Toast notifications
- **Lucide React** - Icon library

## Getting Started

### Prerequisites

- Node.js 16+ (or use nvm)
- npm or yarn

### Installation

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

The app will be available at `http://localhost:3000`

### Building for Production

```bash
npm run build
```

The production build will be in the `dist` directory.

## Project Structure

```
frontend/
├── src/
│   ├── pages/          # Page components
│   │   ├── LandingPage.jsx
│   │   ├── Login.jsx
│   │   ├── Signup.jsx
│   │   ├── Dashboard.jsx
│   │   ├── SendMoney.jsx
│   │   ├── Transactions.jsx
│   │   └── Profile.jsx
│   ├── store/          # Zustand stores
│   │   └── authStore.js
│   ├── utils/          # Utilities
│   │   └── api.js
│   ├── App.jsx         # Main app component
│   ├── main.jsx        # Entry point
│   └── index.css       # Global styles
├── public/             # Static assets
├── index.html
├── vite.config.js
├── tailwind.config.js
└── package.json
```

## Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run preview` - Preview production build
- `npm run lint` - Run ESLint

## API Integration

The frontend connects to the backend API running at `http://localhost:8080`. The proxy is configured in `vite.config.js`.

### API Endpoints Used

- `/auth/signup` - User registration
- `/auth/login` - User authentication
- `/api/users/*` - User management
- `/api/v1/wallets/*` - Wallet operations
- `/api/transactions/*` - Transaction management
- `/api/notifications/*` - Notifications

## Features in Detail

### Landing Page
- Hero section with animated background
- Feature highlights
- Statistics display
- Call-to-action sections

### Authentication
- Login with email/password
- Signup with validation
- Password strength indicator
- JWT token management

### Dashboard
- Balance overview
- Quick actions (Send, Request, Add Money, Pay Bills)
- Recent transactions
- Sidebar navigation

### Send Money
- Multi-step form (Select recipient → Enter amount → Add note)
- User selection with search
- Amount quick selection
- Transaction confirmation

### Transactions
- Transaction history grouped by date
- Search and filter functionality
- Export capability (UI ready)
- Transaction type indicators

### Profile
- Account settings
- Security preferences
- Notification settings
- Danger zone (account management)

## Customization

### Colors
Edit `tailwind.config.js` to customize the color palette.

### Animations
Animations are powered by Framer Motion. Adjust motion components in the page files.

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## License

MIT
