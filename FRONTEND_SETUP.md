# Frontend Setup Instructions

## Quick Start

### Option 1: Batch Script (Recommended for Windows)
1. Double-click `run-frontend.bat`
2. The script will automatically:
   - Check if Node.js is installed
   - Navigate to the frontend directory
   - Install dependencies (if needed)
   - Start the development server

### Option 2: PowerShell Script
1. Right-click on `run-frontend.ps1` and select "Run with PowerShell"
2. If you get an execution policy error, run this command first:
   ```powershell
   Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
   ```

### Option 3: Manual Commands
If you prefer to run commands manually:

```bash
# Navigate to the frontend directory
cd backend\my-react-app

# Install dependencies (first time only)
npm install

# Start the development server
npm run dev
```

## What the Scripts Do

- **Node.js Check**: Verifies Node.js is installed
- **Dependency Installation**: Automatically installs npm packages if `node_modules` doesn't exist
- **Development Server**: Starts the Vite development server
- **Error Handling**: Provides clear error messages if something goes wrong

## Accessing the App

Once the development server starts, you can access your React app at:
- **URL**: http://localhost:5173
- **Stop Server**: Press `Ctrl+C` in the terminal

## Troubleshooting

### Node.js Not Found
- Download and install Node.js from https://nodejs.org/
- Make sure to check "Add to PATH" during installation
- Restart your terminal/command prompt after installation

### Permission Errors (PowerShell)
- Run PowerShell as Administrator
- Or use the batch script instead

### Port Already in Use
- The default port is 5173
- If it's busy, Vite will automatically use the next available port
- Check the terminal output for the actual URL

## Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run preview` - Preview production build
- `npm run lint` - Run ESLint
